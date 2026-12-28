package noorlearn.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import noorlearn.control.AuthController;
import noorlearn.control.CourseController;
import noorlearn.control.EnrollmentController;
import noorlearn.data.DataStore;
import noorlearn.model.User;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Entry point of the NoorLearn application.
 *
 * The server is built only on the JDK built-in HTTP server
 * (com.sun.net.httpserver); no web framework is used, as
 * required by the assignment. It implements the use cases:
 *   UC-01 Register Account, UC-02 Login,
 *   UC-03 Browse and Search Courses, UC-04 Enroll in Course.
 *
 * Run:  java -cp out noorlearn.web.MainServer [port]
 * Then open http://localhost:8080 in a browser.
 */
public class MainServer {

    private final DataStore store;
    private final AuthController auth;
    private final CourseController courseController;
    private final EnrollmentController enrollments;
    /** session token -> user email */
    private final Map<String, String> sessions = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public MainServer(Path dataDir) {
        this.store = new DataStore(dataDir);
        this.auth = new AuthController(store);
        this.courseController = new CourseController(store);
        this.enrollments = new EnrollmentController(store);
    }

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        Path dataDir = Path.of(System.getProperty("noorlearn.data", "data"));
        MainServer app = new MainServer(dataDir);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", app::home);
        server.createContext("/register", app::register);
        server.createContext("/login", app::login);
        server.createContext("/logout", app::logout);
        server.createContext("/courses", app::courses);
        server.createContext("/enroll", app::enroll);
        server.createContext("/mycourses", app::myCourses);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("NoorLearn is running at http://localhost:" + port);
        System.out.println("Press Ctrl+C to stop.");
    }

    // ---------- handlers (boundary classes) ----------

    private void home(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            send(ex, 404, "<h1>404 - Page not found</h1>");
            return;
        }
        User user = currentUser(ex);
        var featured = courseController.featured(3);
        send(ex, 200, HtmlViews.home(user, featured));
    }

    private void register(HttpExchange ex) throws IOException {
        if ("GET".equals(ex.getRequestMethod())) {
            send(ex, 200, HtmlViews.registerPage(null, true));
            return;
        }
        Map<String, String> form = readForm(ex);
        AuthController.Result r = auth.register(form.get("fullName"), form.get("email"),
                form.get("password"), form.get("confirm"), form.get("role"));
        if (r.success()) {
            startSession(ex, r.user());
            redirect(ex, "/courses");
        } else {
            send(ex, 200, HtmlViews.registerPage(r.message(), false));
        }
    }

    private void login(HttpExchange ex) throws IOException {
        if ("GET".equals(ex.getRequestMethod())) {
            send(ex, 200, HtmlViews.loginPage(null, true));
            return;
        }
        Map<String, String> form = readForm(ex);
        AuthController.Result r = auth.login(form.get("email"), form.get("password"));
        if (r.success()) {
            startSession(ex, r.user());
            redirect(ex, "/mycourses");
        } else {
            send(ex, 200, HtmlViews.loginPage(r.message(), false));
        }
    }

    private void logout(HttpExchange ex) throws IOException {
        String token = sessionToken(ex);
        if (token != null) {
            sessions.remove(token);
        }
        ex.getResponseHeaders().add("Set-Cookie", "NLSESSION=; Path=/; Max-Age=0");
        redirect(ex, "/");
    }

    private void courses(HttpExchange ex) throws IOException {
        User user = currentUser(ex);
        Map<String, String> query = parsePairs(ex.getRequestURI().getRawQuery());
        String keyword = query.getOrDefault("q", "");
        var list = courseController.browse(keyword);
        send(ex, 200, HtmlViews.coursesPage(user, list, keyword, null, true));
    }

    private void enroll(HttpExchange ex) throws IOException {
        User user = currentUser(ex);
        if (user == null) {
            redirect(ex, "/login");
            return;
        }
        Map<String, String> form = readForm(ex);
        int courseId;
        try {
            courseId = Integer.parseInt(form.getOrDefault("courseId", "-1"));
        } catch (NumberFormatException e) {
            courseId = -1;
        }
        EnrollmentController.Result r = enrollments.enroll(user, courseId);
        var mine = enrollments.myEnrollments(user);
        send(ex, 200, HtmlViews.myCoursesPage(user, mine,
                e -> enrollments.courseOf(e).orElse(null), r.message(), r.success()));
    }

    private void myCourses(HttpExchange ex) throws IOException {
        User user = currentUser(ex);
        if (user == null) {
            redirect(ex, "/login");
            return;
        }
        var mine = enrollments.myEnrollments(user);
        send(ex, 200, HtmlViews.myCoursesPage(user, mine,
                e -> enrollments.courseOf(e).orElse(null), null, true));
    }

    // ---------- sessions and HTTP helpers ----------

    private void startSession(HttpExchange ex, User user) {
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        StringBuilder token = new StringBuilder();
        for (byte b : bytes) {
            token.append(String.format("%02x", b));
        }
        sessions.put(token.toString(), user.getEmail());
        ex.getResponseHeaders().add("Set-Cookie",
                "NLSESSION=" + token + "; Path=/; HttpOnly");
    }

    private String sessionToken(HttpExchange ex) {
        String cookie = ex.getRequestHeaders().getFirst("Cookie");
        if (cookie == null) {
            return null;
        }
        for (String part : cookie.split(";")) {
            String[] kv = part.trim().split("=", 2);
            if (kv.length == 2 && kv[0].equals("NLSESSION")) {
                return kv[1];
            }
        }
        return null;
    }

    private User currentUser(HttpExchange ex) {
        String token = sessionToken(ex);
        if (token == null) {
            return null;
        }
        String email = sessions.get(token);
        return email == null ? null : store.findUserByEmail(email).orElse(null);
    }

    private Map<String, String> readForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parsePairs(body);
    }

    private Map<String, String> parsePairs(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isBlank()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length == 2
                    ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, value);
        }
        return map;
    }

    private void send(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }
}
