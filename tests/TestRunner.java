import noorlearn.control.AuthController;
import noorlearn.control.EnrollmentController;
import noorlearn.data.DataStore;
import noorlearn.security.PasswordHasher;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Simple unit/integration tests for NoorLearn, written from
 * scratch (no test framework). Run:
 *   java -cp out:tests-out TestRunner
 * Exit code 0 means every test passed.
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        // ---- unit tests: PasswordHasher ----
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("Student123", salt);
        check("Hasher: correct password verifies",
                PasswordHasher.verify("Student123", salt, hash));
        check("Hasher: wrong password is rejected",
                !PasswordHasher.verify("WrongPass1", salt, hash));
        check("Hasher: different salts give different hashes",
                !PasswordHasher.hash("Student123", PasswordHasher.generateSalt()).equals(hash));
        check("Hasher: hash is not the plain password", !hash.contains("Student123"));

        // ---- integration tests: controllers + data store ----
        Path dir = Files.createTempDirectory("noorlearn-test");
        DataStore store = new DataStore(dir);
        AuthController auth = new AuthController(store);
        EnrollmentController enroll = new EnrollmentController(store);

        check("Catalog: seed courses are loaded", store.listCourses().size() == 6);
        check("Search: finds Java course by keyword",
                store.searchCourses("java programming").size() == 1);
        check("Search: keyword matches titles containing it (Java + JavaScript)",
                store.searchCourses("java").size() == 2);
        check("Search: empty keyword returns all courses",
                store.searchCourses("").size() == 6);

        var badEmail = auth.register("Bilal Test", "not-an-email", "Student123", "Student123", "STUDENT");
        check("Register: invalid email is rejected", !badEmail.success());

        var shortPw = auth.register("Bilal Test", "bilal@example.com", "short", "short", "STUDENT");
        check("Register: short password is rejected", !shortPw.success());

        var mismatch = auth.register("Bilal Test", "bilal@example.com", "Student123", "Student124", "STUDENT");
        check("Register: mismatched confirmation is rejected", !mismatch.success());

        var ok = auth.register("Bilal Test", "bilal@example.com", "Student123", "Student123", "STUDENT");
        check("Register: valid student account is created", ok.success());

        var duplicate = auth.register("Bilal Test", "bilal@example.com", "Student123", "Student123", "STUDENT");
        check("Register: duplicate email is rejected", !duplicate.success());

        var wrongLogin = auth.login("bilal@example.com", "WrongPass1");
        check("Login: wrong password is rejected", !wrongLogin.success());

        var goodLogin = auth.login("bilal@example.com", "Student123");
        check("Login: correct credentials succeed", goodLogin.success());

        var enrollOk = enroll.enroll(goodLogin.user(), 1);
        check("Enroll: first enrollment succeeds", enrollOk.success());

        var enrollDup = enroll.enroll(goodLogin.user(), 1);
        check("Enroll: duplicate enrollment is rejected", !enrollDup.success());

        var enrollMissing = enroll.enroll(goodLogin.user(), 999);
        check("Enroll: unknown course is rejected", !enrollMissing.success());

        check("My courses: one enrollment is listed",
                enroll.myEnrollments(goodLogin.user()).size() == 1);

        // ---- persistence: a new store on the same folder sees the data ----
        DataStore reopened = new DataStore(dir);
        check("Persistence: user survives restart",
                reopened.findUserByEmail("bilal@example.com").isPresent());
        check("Persistence: enrollment survives restart",
                reopened.enrollmentsOf("bilal@example.com").size() == 1);

        System.out.println("----------------------------------------");
        System.out.println("Tests passed: " + passed + "   Tests failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
