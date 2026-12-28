package noorlearn.data;

import noorlearn.model.Course;
import noorlearn.model.Enrollment;
import noorlearn.model.User;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Data-access class: keeps the platform data in plain text files
 * (one record per line, fields separated by '|') inside a data
 * directory. The whole store is loaded into memory at start-up
 * and re-saved after every change, which is more than fast
 * enough for a course project and keeps the code framework-free.
 * All public methods are synchronized so concurrent HTTP
 * requests cannot corrupt the files.
 */
public class DataStore {

    private final Path usersFile;
    private final Path coursesFile;
    private final Path enrollmentsFile;

    private final List<User> users = new ArrayList<>();
    private final List<Course> courses = new ArrayList<>();
    private final List<Enrollment> enrollments = new ArrayList<>();

    public DataStore(Path dataDir) {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot create data directory", e);
        }
        this.usersFile = dataDir.resolve("users.txt");
        this.coursesFile = dataDir.resolve("courses.txt");
        this.enrollmentsFile = dataDir.resolve("enrollments.txt");
        load();
        if (courses.isEmpty()) {
            seedCourses();
            saveCourses();
        }
    }

    // ---------- users ----------

    public synchronized Optional<User> findUserByEmail(String email) {
        String key = email.trim().toLowerCase(Locale.ROOT);
        return users.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(key))
                .findFirst();
    }

    public synchronized User addUser(String fullName, String email,
                                     String passwordHash, String salt,
                                     User.Role role) {
        int nextId = users.stream().mapToInt(User::getId).max().orElse(0) + 1;
        User user = new User(nextId, fullName, email.trim().toLowerCase(Locale.ROOT),
                passwordHash, salt, role);
        users.add(user);
        saveUsers();
        return user;
    }

    // ---------- courses ----------

    public synchronized List<Course> listCourses() {
        return List.copyOf(courses);
    }

    public synchronized Optional<Course> findCourseById(int id) {
        return courses.stream().filter(c -> c.getId() == id).findFirst();
    }

    /** Case-insensitive search over title, category and instructor. */
    public synchronized List<Course> searchCourses(String keyword) {
        String key = keyword.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) {
            return listCourses();
        }
        List<Course> result = new ArrayList<>();
        for (Course c : courses) {
            if (c.getTitle().toLowerCase(Locale.ROOT).contains(key)
                    || c.getCategory().toLowerCase(Locale.ROOT).contains(key)
                    || c.getInstructorName().toLowerCase(Locale.ROOT).contains(key)) {
                result.add(c);
            }
        }
        return result;
    }

    // ---------- enrollments ----------

    public synchronized boolean isEnrolled(String studentEmail, int courseId) {
        return enrollments.stream().anyMatch(e ->
                e.getStudentEmail().equalsIgnoreCase(studentEmail)
                        && e.getCourseId() == courseId);
    }

    public synchronized Enrollment addEnrollment(String studentEmail, int courseId) {
        int nextId = enrollments.stream().mapToInt(Enrollment::getId).max().orElse(0) + 1;
        Enrollment e = new Enrollment(nextId,
                studentEmail.trim().toLowerCase(Locale.ROOT), courseId,
                LocalDateTime.now(), 0);
        enrollments.add(e);
        saveEnrollments();
        return e;
    }

    public synchronized List<Enrollment> enrollmentsOf(String studentEmail) {
        List<Enrollment> result = new ArrayList<>();
        for (Enrollment e : enrollments) {
            if (e.getStudentEmail().equalsIgnoreCase(studentEmail)) {
                result.add(e);
            }
        }
        return result;
    }

    // ---------- persistence ----------

    private void load() {
        readLines(usersFile).forEach(l -> users.add(User.fromRecord(l)));
        readLines(coursesFile).forEach(l -> courses.add(Course.fromRecord(l)));
        readLines(enrollmentsFile).forEach(l -> enrollments.add(Enrollment.fromRecord(l)));
    }

    private List<String> readLines(Path file) {
        try {
            if (!Files.exists(file)) {
                return List.of();
            }
            List<String> lines = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    lines.add(line.trim());
                }
            }
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read " + file, e);
        }
    }

    private void saveUsers() {
        writeLines(usersFile, users.stream().map(User::toRecord).toList());
    }

    private void saveCourses() {
        writeLines(coursesFile, courses.stream().map(Course::toRecord).toList());
    }

    private void saveEnrollments() {
        writeLines(enrollmentsFile, enrollments.stream().map(Enrollment::toRecord).toList());
    }

    private void writeLines(Path file, List<String> lines) {
        try {
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write " + file, e);
        }
    }

    /** Starter catalog so the platform is usable from the first run. */
    private void seedCourses() {
        courses.add(new Course(1, "Java Programming Fundamentals", "Programming",
                "Dr. Sara Haddad", "Beginner", 24,
                "Variables, control flow, classes, objects, inheritance and file handling in Java."));
        courses.add(new Course(2, "Software Engineering", "Software Engineering",
                "Dr. Abdelkareem Alashqar", "Intermediate", 18,
                "Process models, requirements, UML analysis and design, testing and project planning."));
        courses.add(new Course(3, "Web Development with HTML, CSS and JavaScript", "Web",
                "Eng. Omar Nasser", "Beginner", 30,
                "Building responsive web pages, forms, DOM scripting and publishing a first website."));
        courses.add(new Course(4, "Database Systems", "Databases",
                "Dr. Lina Khoury", "Intermediate", 20,
                "Relational model, SQL, normalisation, transactions and database design with ERD."));
        courses.add(new Course(5, "Data Structures and Algorithms", "Programming",
                "Dr. Karim Azam", "Advanced", 26,
                "Lists, stacks, queues, trees, graphs, searching and sorting with complexity analysis."));
        courses.add(new Course(6, "User Interface and Experience Design", "Design",
                "Eng. Maya Saleh", "Beginner", 14,
                "Design principles, wireframes, prototypes and usability evaluation for web interfaces."));
    }
}
