
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Validator {

    private static final List<String[]> issues = new ArrayList<>();

    public static void main(String[] args) {

        String inputFile = args.length > 0
            ? args[0]
            : "customer_export_fixed.xml";

        String reportFile = args.length > 1
            ? args[1]
            : "validation_report.csv";

        try {

            // Load the original XML export.
            XMLData data = XMLLoader.load(inputFile);

            issues.clear();

            validate(data);

            writeReport(reportFile);

            System.out.println("\n========== VALIDATION REPORT ==========");
            System.out.println("Input file: " + inputFile);
            System.out.println("Total jobs checked: " + data.getJobs().size());
            System.out.println("Total issues found: " + issues.size());

            System.out.println("\n========== ISSUE BREAKDOWN ==========");

            Map<String, Integer> issueCounts = new HashMap<>();

            for (String[] issue : issues) {
                issueCounts.merge(issue[0], 1, Integer::sum);
            }

            for (Map.Entry<String, Integer> entry :
                    issueCounts.entrySet()) {

                System.out.println(
                    entry.getKey() + ": " + entry.getValue()
                );
            }

            System.out.println("\nReport saved as: " + reportFile);

        } catch (XMLLoaderException | IOException e) {

            System.out.println("Validation failed: " + e.getMessage());
        }
    }

    // Validate job names using loops and conditions only.
    public static boolean isValidName(String name) {

        if (name == null || name.length() == 0) {
            return false;
        }

        // The first character must be an uppercase letter.
        char firstCharacter = name.charAt(0);

        if (firstCharacter < 'A' || firstCharacter > 'Z') {
            return false;
        }

        // Remaining characters must be uppercase letters,
        // digits, or underscores.
        for (int i = 1; i < name.length(); i++) {

            char character = name.charAt(i);

            boolean uppercase =
                character >= 'A' && character <= 'Z';

            boolean digit =
                character >= '0' && character <= '9';

            boolean underscore = character == '_';

            if (!uppercase && !digit && !underscore) {
                return false;
            }
        }

        return true;
    }

    public static void validate(XMLData data) {

        // Clear previous findings.
        issues.clear();

        List<Job> jobs = data.getJobs();

        // Build registered chain names.
        Set<String> validChains = new HashSet<>();

        for (Chain chain : data.getChains()) {
            validChains.add(chain.getName());
        }

        // Build registered machine names.
        Set<String> validMachines = new HashSet<>();

        for (Machine machine : data.getMachines()) {
            validMachines.add(machine.getName());
        }

        // Identify independently scheduled jobs.
        Set<String> standaloneScheduledJobs = new HashSet<>();

        for (Schedule schedule : data.getSchedules()) {
            standaloneScheduledJobs.add(schedule.getName());
        }

        // Build job-name registry and count occurrences.
        Set<String> validJobNames = new HashSet<>();
        Map<String, Integer> nameCounts = new HashMap<>();

        for (Job job : jobs) {

            if (job.getName() != null) {

                validJobNames.add(job.getName());

                nameCounts.merge(
                    job.getName(),
                    1,
                    Integer::sum
                );
            }
        }

        // 1. Validate individual jobs.
        for (Job job : jobs) {

            String name = job.getName();

            // Check job name format.
            if (!isValidName(name)) {

                addIssue(
                    "BADLY_FORMATTED_NAME",
                    name,
                    "Job name must contain uppercase letters, digits " +
                    "and underscores, starting with a letter"
                );
            }

            // Check owner.
            if (job.getOwner() == null || job.getOwner().isBlank()) {

                addIssue(
                    "MISSING_OWNER",
                    name,
                    "Job has no owner"
                );
            }

            // Check chain assignment.
            String chain = job.getChain();

            if (chain == null || chain.isBlank()) {

                // Standalone jobs are allowed when independently scheduled.
                if (!standaloneScheduledJobs.contains(name)) {

                    addIssue(
                        "MISSING_CHAIN",
                        name,
                        "Job has no chain assignment or standalone schedule"
                    );
                }

            } else if (!validChains.contains(chain)) {

                addIssue(
                    "UNDEFINED_CHAIN",
                    name,
                    "Chain is not declared: " + chain
                );
            }

            // Check machine.
            if (job.getMachine() == null ||
                job.getMachine().isBlank() ||
                !validMachines.contains(job.getMachine())) {

                addIssue(
                    "UNDEFINED_MACHINE",
                    name,
                    "Machine is missing or not declared: " +
                    job.getMachine()
                );
            }

            // Check dependencies.
            for (String dependency : job.getDependencies()) {

                if (!validJobNames.contains(dependency)) {

                    addIssue(
                        "MISSING_DEPENDENCY",
                        name,
                        "References nonexistent job: " + dependency
                    );
                }
            }

            // Check type-specific requirements.
            String typeProblem = job.getTypeSpecificProblem();

            if (typeProblem != null) {

                addIssue(
                    "TYPE_SPECIFIC_PROBLEM",
                    name,
                    typeProblem
                );
            }
        }

        // 2. Detect duplicate job names.
        // Report each duplicated name only once.
        for (Map.Entry<String, Integer> entry :
                nameCounts.entrySet()) {

            String name = entry.getKey();
            int count = entry.getValue();

            if (count > 1) {

                addIssue(
                    "DUPLICATE_NAME",
                    name,
                    "Job name occurs " + count + " times"
                );
            }
        }

        // 3. Validate schedules.
        for (Schedule schedule : data.getSchedules()) {

            String problem = schedule.getValidationProblem();

            if (problem != null) {

                addIssue(
                    "INVALID_SCHEDULE",
                    schedule.getName(),
                    problem
                );
            }
        }

        // 4. Detect dependency cycles.
        detectDependencyCycles(jobs);
    }

    // Detect circular dependencies between jobs.
    private static void detectDependencyCycles(List<Job> jobs) {

        Map<String, Job> uniqueJobs = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();

        // Count job-name occurrences.
        for (Job job : jobs) {

            if (job.getName() != null) {

                counts.merge(
                    job.getName(),
                    1,
                    Integer::sum
                );
            }
        }

        // Exclude ambiguous duplicate names.
        for (Job job : jobs) {

            String name = job.getName();

            if (name != null && counts.get(name) == 1) {
                uniqueJobs.put(name, job);
            }
        }

        // Build dependency graph.
        Map<String, List<String>> graph = new HashMap<>();

        for (Job job : uniqueJobs.values()) {

            List<String> dependencies = new ArrayList<>();

            for (String dependency : job.getDependencies()) {

                if (uniqueJobs.containsKey(dependency)) {
                    dependencies.add(dependency);
                }
            }

            graph.put(job.getName(), dependencies);
        }

        Map<String, Integer> state = new HashMap<>();
        List<String> path = new ArrayList<>();
        Set<String> reportedCycles = new HashSet<>();

        for (String name : graph.keySet()) {

            if (state.getOrDefault(name, 0) == 0) {

                visitDependency(
                    name,
                    graph,
                    state,
                    path,
                    reportedCycles
                );
            }
        }
    }

    // Depth-first search to identify dependency cycles.
    private static void visitDependency(
            String name,
            Map<String, List<String>> graph,
            Map<String, Integer> state,
            List<String> path,
            Set<String> reportedCycles) {

        // 0 = unvisited, 1 = visiting, 2 = visited.
        state.put(name, 1);
        path.add(name);

        for (String dependency : graph.get(name)) {

            int dependencyState =
                state.getOrDefault(dependency, 0);

            if (dependencyState == 0) {

                visitDependency(
                    dependency,
                    graph,
                    state,
                    path,
                    reportedCycles
                );

            } else if (dependencyState == 1) {

                int cycleStart = path.indexOf(dependency);

                List<String> cycle = new ArrayList<>(
                    path.subList(cycleStart, path.size())
                );

                cycle.add(dependency);

                // Create a canonical key to avoid duplicate reports.
                List<String> sortedNames = new ArrayList<>(
                    cycle.subList(0, cycle.size() - 1)
                );

                Collections.sort(sortedNames);

                String cycleKey = String.join("|", sortedNames);

                if (reportedCycles.add(cycleKey)) {

                    addIssue(
                        "DEPENDENCY_CYCLE",
                        name,
                        "Circular dependency detected: " +
                        String.join(" -> ", cycle)
                    );
                }
            }
        }

        path.remove(path.size() - 1);
        state.put(name, 2);
    }

    // Add an issue to the report.
    private static void addIssue(
            String issueType,
            String jobName,
            String detail) {

        issues.add(new String[] {
            issueType,
            jobName == null ? "" : jobName,
            detail == null ? "" : detail
        });
    }

    // Write findings to CSV.
    private static void writeReport(String fileName)
            throws IOException {

        try (BufferedWriter writer =
                Files.newBufferedWriter(
                    Path.of(fileName),
                    StandardCharsets.UTF_8
                )) {

            writer.write("issue_type,job_name,detail");
            writer.newLine();

            for (String[] issue : issues) {

                writer.write(
                    csvEscape(issue[0]) + "," +
                    csvEscape(issue[1]) + "," +
                    csvEscape(issue[2])
                );

                writer.newLine();
            }
        }
    }

    // Escape values correctly for CSV.
    private static String csvEscape(String value) {

        if (value.contains(",") ||
            value.contains("\"") ||
            value.contains("\n") ||
            value.contains("\r")) {

            return "\"" + value.replace("\"", "\"\"") + "\"";
        }

        return value;
    }
}
