// Spring Batch's domain language, simulated in plain Java.
// A JobInstance = job name + identifying parameters. Every attempt to run it is a JobExecution.
// The "job repository" remembers instances, executions and step results – that's what makes restarts work.

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

enum Status { COMPLETED, FAILED }

record JobInstance(long id, String jobName, String parameters) {}

record StepExecution(String stepName, Status status) {}

record JobExecution(long id, JobInstance instance, Status status, List<StepExecution> steps) {}

class JobRepository {
    private final Map<String, JobInstance> instances = new LinkedHashMap<>();
    private final List<JobExecution> executions = new ArrayList<>();

    JobInstance instanceFor(String jobName, String parameters) {
        return instances.computeIfAbsent(jobName + "|" + parameters,
                key -> new JobInstance(instances.size() + 1, jobName, parameters));
    }

    List<JobExecution> executionsOf(JobInstance instance) {
        return executions.stream().filter(e -> e.instance().equals(instance)).toList();
    }

    void save(JobExecution execution) {
        executions.add(execution);
    }

    int executionCount() {
        return executions.size();
    }
}

class Main {
    static final List<String> STEPS = List.of("calculateInterest", "writeReport");
    static final JobRepository repository = new JobRepository();

    /** Runs the job; failInStep simulates a crash in that step (or null for none). */
    static void run(String parameters, String failInStep) {
        JobInstance instance = repository.instanceFor("interestRun", parameters);
        List<JobExecution> previous = repository.executionsOf(instance);
        IO.println("run interestRun " + parameters + "  ->  JobInstance #" + instance.id()
                + " (" + previous.size() + " earlier executions)");

        if (previous.stream().anyMatch(e -> e.status() == Status.COMPLETED)) {
            IO.println("  refused: this JobInstance already COMPLETED – use new parameters for a new run\n");
            return;
        }

        List<StepExecution> steps = new ArrayList<>();
        Status jobStatus = Status.COMPLETED;
        for (String step : STEPS) {
            boolean doneBefore = previous.stream()
                    .flatMap(e -> e.steps().stream())
                    .anyMatch(s -> s.stepName().equals(step) && s.status() == Status.COMPLETED);
            if (doneBefore) {
                IO.println("  step " + step + ": already COMPLETED in an earlier execution – skipped");
                continue;
            }
            Status status = step.equals(failInStep) ? Status.FAILED : Status.COMPLETED;
            steps.add(new StepExecution(step, status));
            IO.println("  step " + step + ": " + status);
            if (status == Status.FAILED) {
                jobStatus = Status.FAILED;
                break;
            }
        }
        var execution = new JobExecution(repository.executionCount() + 1, instance, jobStatus, steps);
        repository.save(execution);
        IO.println("  JobExecution #" + execution.id() + " -> " + jobStatus + "\n");
    }

    public static void main(String[] args) {
        run("runDate=2026-11-30", "writeReport");   // night 1: the report share is not reachable
        run("runDate=2026-11-30", null);            // operator restarts: same instance, new execution
        run("runDate=2026-11-30", null);            // someone starts it again by mistake
        run("runDate=2026-12-31", null);            // next month: new parameters, new instance
    }
}
