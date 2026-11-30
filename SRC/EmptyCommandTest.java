public class EmptyCommandTest {

    public static void main(String[] args) {

        try {
            XMLData data =
                XMLLoader.load("data/input/customer_export_v2.xml");

            boolean found = false;

            for (Job job : data.getJobs()) {

                if ("KL_EDI_VALIDATE_04".equals(job.getName())) {

                    found = true;

                    System.out.println("===== EMPTY COMMAND TEST =====");
                    System.out.println("Job: " + job.getName());
                    System.out.println("Type: " + job.getType());
                    System.out.println("Status: " +
                        (job.isValid() ? "VALID" : "INVALID"));
                    System.out.println("Problem: " +
                        job.getValidationProblem());

                    break;
                }
            }

            if (!found) {
                System.out.println(
                    "TEST FAILED: KL_EDI_VALIDATE_04 was not found."
                );
            }

        } catch (XMLLoaderException e) {
            System.out.println("TEST ERROR: " + e.getMessage());
        }
    }
}
