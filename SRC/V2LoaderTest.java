public class V2LoaderTest {

    public static void main(String[] args) {

        try {
            XMLData xmlData =
                XMLLoader.load("data/input/customer_export_v2.xml");

            System.out.println("===== V2 XML LOADER =====");
            System.out.println("Jobs: " + xmlData.getJobs().size());
            System.out.println("Chains: " + xmlData.getChains().size());
            System.out.println("Machines: " + xmlData.getMachines().size());
            System.out.println("Schedules: " + xmlData.getSchedules().size());

            XMLData convertedData =
                ConvertedLoader.load("converted_export.json");

            System.out.println("\n===== CONVERTED JSON LOADER =====");
            System.out.println("Jobs: " + convertedData.getJobs().size());
            System.out.println("Chains: " + convertedData.getChains().size());
            System.out.println("Machines: " + convertedData.getMachines().size());
            System.out.println("Schedules: " + convertedData.getSchedules().size());

            XMLData jsonData =
                JsonLoader.load("customer_export.json");

            System.out.println("\n===== JSON LOADER =====");
            System.out.println("Jobs: " + jsonData.getJobs().size());
            System.out.println("Chains: " + jsonData.getChains().size());
            System.out.println("Machines: " + jsonData.getMachines().size());
            System.out.println("Schedules: " + jsonData.getSchedules().size());

        } catch (XMLLoaderException e) {
            System.out.println("LOADER ERROR: " + e.getMessage());
        }
    }
}
