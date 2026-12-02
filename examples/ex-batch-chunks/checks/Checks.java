import java.math.BigDecimal;
import java.util.List;

final class Checks {
    static String active(int n) {
        return "KFZ-" + (1000 + n) + ";ACTIVE;100.00";
    }

    static StepResult run(int commitInterval, int skipLimit, PolicyWriter writer, List<String> lines) {
        return new ChunkStep(commitInterval, skipLimit, new PremiumProcessor(), writer).execute(lines);
    }

    static void define(CheckKit t) {
        t.check("chunks-by-interval", () -> {
            var writer = new PolicyWriter();
            var lines = List.of(active(1), active(2), active(3), active(4), active(5), active(6), active(7));
            StepResult r = run(3, 0, writer, lines);
            t.expectEquals(List.of(3, 3, 1), writer.chunkSizes(),
                    "Chunk sizes for 7 valid lines with commitInterval 3 (call writer.write(...) once per chunk)");
            t.expectEquals(3, r.commitCount(), "commitCount for 7 lines with commitInterval 3");
            t.expectEquals(7, r.readCount(), "readCount");
            t.expectEquals(7, r.writeCount(), "writeCount");
            t.expectEquals(new BigDecimal("102.00"), writer.written().getFirst().newPremium(),
                    "New premium of the first policy (write what the processor returned)");
        });
        t.check("filters-cancelled", () -> {
            var writer = new PolicyWriter();
            var lines = List.of(active(1), "KFZ-2001;CANCELLED;390.00", active(2), "KFZ-2002;CANCELLED;80.00");
            StepResult r = run(10, 0, writer, lines);
            t.expectEquals(2, r.filterCount(), "filterCount (count every null returned by the processor)");
            t.expectEquals(2, r.writeCount(), "writeCount (filtered lines are not written)");
            t.expectEquals(4, r.readCount(), "readCount (filtered lines were still read)");
            t.expect(writer.written().stream().noneMatch(p -> p.policyNumber().startsWith("KFZ-2")),
                    "A cancelled policy was written. When the processor returns null, leave the line out of the chunk.");
        });
        t.check("skips-invalid", () -> {
            var writer = new PolicyWriter();
            var lines = List.of(active(1), "KFZ-3001;ACTIVE;10,20", active(2), "KFZ-3002;SUSPENDED;50.00", active(3));
            StepResult r;
            try {
                r = run(10, 5, writer, lines);
            } catch (InvalidRecordException e) {
                t.fail("An InvalidRecordException escaped from execute(...): \"" + e.getMessage()
                        + "\". Catch it around processor.process(line), count the skip and continue with the next line.");
                return;
            }
            t.expectEquals(2, r.skipCount(), "skipCount");
            t.expectEquals(List.of("KFZ-3001;ACTIVE;10,20", "KFZ-3002;SUSPENDED;50.00"), r.skippedLines(),
                    "skippedLines (the invalid lines, in input order – they go to the error file)");
            t.expectEquals(3, r.writeCount(), "writeCount (the valid lines are still written)");
            t.expectEquals(5, r.readCount(), "readCount (skipped lines were still read)");
        });
        t.check("interval-counts-read-lines", () -> {
            var writer = new PolicyWriter();
            var lines = List.of(active(1), "KFZ-2001;CANCELLED;390.00", active(2), active(3), "broken line", active(4));
            StepResult r = run(2, 5, writer, lines);
            t.expectEquals(List.of(1, 2, 1), writer.chunkSizes(),
                    "Chunk sizes with commitInterval 2 for [valid, cancelled, valid, valid, invalid, valid] – the "
                            + "interval counts lines READ, including filtered and skipped ones");
            t.expectEquals(3, r.commitCount(), "commitCount for 6 lines with commitInterval 2");
        });
        t.check("skip-limit", () -> {
            var writer = new PolicyWriter();
            var lines = List.of(active(1), active(2), active(3), "bad 1", active(4), "bad 2", active(5));
            try {
                run(3, 1, writer, lines);
                t.fail("Two invalid lines with skipLimit 1 must fail the step: throw a SkipLimitExceededException "
                        + "as soon as there are more skips than skipLimit.");
            } catch (SkipLimitExceededException expected) {
                // the job fails – as it should
            } catch (InvalidRecordException e) {
                t.fail("The InvalidRecordException escaped. Catch it, count the skip, and throw a "
                        + "SkipLimitExceededException only when the skip limit is exceeded.");
            }
            t.expectEquals(List.of(3), writer.chunkSizes(),
                    "Chunks written before the failure (the first chunk was committed; the chunk with the "
                            + "second bad line must not be written – it's rolled back)");
        });
    }
}
