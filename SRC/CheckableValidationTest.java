
import java.util.List;

public class CheckableValidationTest {

    public static void main(String[] args) {

        Checkable[] items = {

            // Actual CMD job from customer_export.xml
            // Defect: missing command
            new CommandJob(
                "KL_FIN_BACKUP_10",
                "KL_FINANCE_CLOSE",
                "batchsvc",
                "klx-app02",
                "Backup step 10 for KL_FINANCE_CLOSE",
                List.of("KL_FIN_CLEANUP_09"),
                ""
            ),

            // Actual FT job from customer_export.xml
            // Defect: missing target
            new FileTransferJob(
                "KL_CUS_TRANSFER_07",
                "KL_CUSTOMER_FEEDS",
                "batchsvc",
                "klx-app01",
                "Transfer step 7 for KL_CUSTOMER_FEEDS",
                List.of("KL_CUS_NOTIFY_06!"),
                "/data/cus/out/transfer_07.csv",
                ""
            ),

            // Actual standalone schedule
            // Defect: incorrect day
            new Schedule(
                "KL_CERT_CHECK",
                "mon-fry",
                "07:00"
            ),

            // Actual standalone schedule
            // Defect: invalid 24-hour time
            new Schedule(
                "KL_LOG_ROTATE",
                "daily",
                "25:30"
            ),

            // Actual valid CMD job from customer_export.xml
            new CommandJob(
                "KL_CUS_REPORT_08",
                "KL_CUSTOMER_FEEDS",
                "batchsvc",
                "klx-app02",
                "Report step 8 for KL_CUSTOMER_FEEDS",
                List.of("KL_CUS_TRANSFER_07"),
                "/opt/kl/cus/report_08.sh"
            ),

            // Actual valid standalone schedule
            new Schedule(
                "KL_TEMP_CLEANUP",
                "daily",
                "12:00"
            )
        };

        System.out.println("===== MIXED VALIDATION RESULTS =====");

        for (Checkable item : items) {

            if (!item.isValid()) {

                System.out.println(
                    item.getName() + ": INVALID - " +
                    item.getValidationProblem()
                );

            } else {

                System.out.println(
                    item.getName() + ": VALID"
                );
            }
        }
    }
}
