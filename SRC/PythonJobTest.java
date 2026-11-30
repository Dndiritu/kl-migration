public class PythonJobTest {
    public static void main(String[] args) {
        try {
            JsonLoader.load(
                "outputs/2026-11-30/python_job_test.json"
            );
            System.out.println("TEST FAILED: PYTHON job was accepted.");
        } catch (XMLLoaderException e) {
            System.out.println("TEST PASSED: PYTHON job rejected.");
            System.out.println(e.getMessage());
        }
    }
}
