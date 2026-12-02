import java.util.List;

/** What the step reports at the end – Spring Batch stores the same counts in BATCH_STEP_EXECUTION. */
public record StepResult(int readCount, int filterCount, int writeCount, int skipCount, int commitCount,
                         List<String> skippedLines) {}
