import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DuplicateJobTest {

    public static void main(String[] args) {

        List<Job> jobs = new ArrayList<>();

        jobs.add(new CommandJob(
            "KL_SHP_BACKUP_10",
            "KL_SHIPMENTS_DAILY",
            "batchsvc",
            "klx-app01",
            "Shipment backup test",
            Arrays.asList(),
            "/opt/kl/backup.sh"
        ));

        jobs.add(new CommandJob(
            "KL_SHP_BACKUP_10",
            "KL_SHIPMENTS_DAILY",
            "batchsvc",
            "klx-app01",
            "Shipment backup duplicate",
            Arrays.asList(),
            "/opt/kl/backup.sh"
        ));

        XMLData data = new XMLData(
            new ArrayList<>(),
            new ArrayList<>(),
            jobs,
            new ArrayList<>()
        );

        System.out.println("===== DUPLICATE JOB TEST =====");

        try {
            Validator.validate(data);

            Field field =
                Validator.class.getDeclaredField("issues");

            field.setAccessible(true);

            List<String[]> issues =
                (List<String[]>) field.get(null);

            boolean duplicateFound = false;

            for (String[] issue : issues) {

                if ("DUPLICATE_NAME".equals(issue[0])) {

                    System.out.println(
                        "Duplicate: " + issue[1] +
                        " - " + issue[2]
                    );

                    duplicateFound = true;
                }
            }

            if (!duplicateFound) {
                System.out.println(
                    "TEST FAILED: No duplicate was reported."
                );
            }

        } catch (Exception e) {
            System.out.println("TEST ERROR: " + e.getMessage());
        }
    }
}
