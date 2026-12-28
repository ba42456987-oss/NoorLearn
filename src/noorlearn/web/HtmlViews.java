package noorlearn.web;

import noorlearn.model.Course;
import noorlearn.model.Enrollment;
import noorlearn.model.User;

import java.util.List;

/**
 * Boundary (interface) classes of the web layer, grouped in one
 * file for a course project: each method renders one page of
 * the platform as HTML. All user text is escaped before it is
 * printed, which prevents HTML/script injection through forms.
 */
public final class HtmlViews {

    private HtmlViews() { }

    private static String layout(String title, User user, String body) {
        String account = user == null
                ? "<a href=\"/login\">Login</a> <a class=\"btn\" href=\"/register\">Register</a>"
                : "<span class=\"who\">" + esc(user.getFullName()) + " (" + user.getRole() + ")</span>"
                + " <a href=\"/mycourses\">My Courses</a> <a href=\"/logout\">Logout</a>";
        return "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<title>" + esc(title) + " - NoorLearn</title><style>"
                + "body{font-family:Arial,Helvetica,sans-serif;margin:0;background:#f4f7f5;color:#1d2a22}"
                + "header{background:#17603a;color:#fff;padding:14px 22px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px}"
                + "header .logo{font-size:22px;font-weight:bold}header a{color:#dff3e6;text-decoration:none;margin:0 7px}header .who{margin:0 7px;font-weight:bold}"
                + ".btn{background:#f2b705;color:#1d2a22!important;padding:7px 14px;border-radius:6px;font-weight:bold}"
                + "main{max-width:900px;margin:26px auto;padding:0 16px}"
                + ".card{background:#fff;border:1px solid #d9e6dd;border-radius:10px;padding:18px;margin-bottom:14px}"
                + "label{display:block;margin:12px 0 4px;font-weight:bold}"
                + "input,select{width:100%;padding:10px;border:1px solid #b9cabd;border-radius:6px;box-sizing:border-box}"
                + "button{background:#17603a;color:#fff;border:0;padding:11px 22px;border-radius:6px;font-size:15px;cursor:pointer;margin-top:16px}"
                + ".msg{padding:12px;border-radius:8px;margin-bottom:14px}.ok{background:#e2f4e7;border:1px solid #8fd0a4}"
                + ".err{background:#fdeaea;border:1px solid #f0a3a3}.meta{color:#55705f;font-size:13px}"
                + ".tag{background:#e6f0e8;border-radius:20px;padding:2px 10px;font-size:12px;margin-right:6px}"
                + ".bar{background:#e6f0e8;border-radius:6px;height:10px;overflow:hidden}.bar i{display:block;height:100%;background:#17603a}"
                + "footer{text-align:center;color:#6b7f71;padding:20px;font-size:13px}"
                + "</style></head><body><header><div class=\"logo\">NoorLearn</div><nav>"
                + "<a href=\"/\">Home</a> <a href=\"/courses\">Courses</a>" + account
                + "</nav></header><main>" + body
                + "</main><footer>NoorLearn Educational Platform - SE/WE Course Project</footer></body></html>";
    }

    private static String message(String text, boolean ok) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return "<div class=\"msg " + (ok ? "ok" : "err") + "\">" + esc(text) + "</div>";
    }

    public static String home(User user, List<Course> featured) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><h1>Learn anytime, from anywhere</h1>")
          .append("<p>NoorLearn is an educational platform that connects students ")
          .append("with structured online courses, lessons and quizzes in one place.</p>")
          .append("<p><a class=\"btn\" href=\"/courses\">Browse Courses</a></p></div>");
        sb.append("<h2>Featured Courses</h2>");
        for (Course c : featured) {
            sb.append(courseCard(c, user, false));
        }
        return layout("Home", user, sb.toString());
    }

    public static String registerPage(String msg, boolean ok) {
        String body = "<div class=\"card\"><h1>Create Account</h1>" + message(msg, ok)
                + "<form method=\"post\" action=\"/register\">"
                + "<label>Full Name</label><input name=\"fullName\" required>"
                + "<label>Email</label><input name=\"email\" type=\"email\" required>"
                + "<label>Password</label><input name=\"password\" type=\"password\" required>"
                + "<label>Confirm Password</label><input name=\"confirm\" type=\"password\" required>"
                + "<label>Account Type</label><select name=\"role\">"
                + "<option value=\"STUDENT\">Student</option>"
                + "<option value=\"INSTRUCTOR\">Instructor</option></select>"
                + "<button type=\"submit\">Register</button></form>"
                + "<p class=\"meta\">Already have an account? <a href=\"/login\">Login</a></p></div>";
        return layout("Register", null, body);
    }

    public static String loginPage(String msg, boolean ok) {
        String body = "<div class=\"card\"><h1>Login</h1>" + message(msg, ok)
                + "<form method=\"post\" action=\"/login\">"
                + "<label>Email</label><input name=\"email\" type=\"email\" required>"
                + "<label>Password</label><input name=\"password\" type=\"password\" required>"
                + "<button type=\"submit\">Login</button></form>"
                + "<p class=\"meta\">New to NoorLearn? <a href=\"/register\">Create an account</a></p></div>";
        return layout("Login", null, body);
    }

    public static String coursesPage(User user, List<Course> courses, String keyword,
                                     String msg, boolean ok) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h1>Course Catalog</h1>").append(message(msg, ok));
        sb.append("<div class=\"card\"><form method=\"get\" action=\"/courses\">")
          .append("<label>Search by title, category or instructor</label>")
          .append("<input name=\"q\" value=\"").append(esc(keyword)).append("\">")
          .append("<button type=\"submit\">Search</button></form></div>");
        if (courses.isEmpty()) {
            sb.append("<div class=\"card\">No courses match your search.</div>");
        }
        for (Course c : courses) {
            sb.append(courseCard(c, user, true));
        }
        return layout("Courses", user, sb.toString());
    }

    private static String courseCard(Course c, User user, boolean withEnroll) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><h3>").append(esc(c.getTitle())).append("</h3>")
          .append("<p><span class=\"tag\">").append(esc(c.getCategory())).append("</span>")
          .append("<span class=\"tag\">").append(esc(c.getLevel())).append("</span>")
          .append("<span class=\"tag\">").append(c.getLessonsCount()).append(" lessons</span></p>")
          .append("<p>").append(esc(c.getDescription())).append("</p>")
          .append("<p class=\"meta\">Instructor: ").append(esc(c.getInstructorName())).append("</p>");
        if (withEnroll) {
            if (user == null) {
                sb.append("<p><a class=\"btn\" href=\"/login\">Login to Enroll</a></p>");
            } else {
                sb.append("<form method=\"post\" action=\"/enroll\">")
                  .append("<input type=\"hidden\" name=\"courseId\" value=\"").append(c.getId()).append("\">")
                  .append("<button type=\"submit\">Enroll in this Course</button></form>");
            }
        }
        sb.append("</div>");
        return sb.toString();
    }

    public static String myCoursesPage(User user, List<Enrollment> enrollments,
                                       java.util.function.Function<Enrollment, Course> courseOf,
                                       String msg, boolean ok) {
        StringBuilder sb = new StringBuilder();
        sb.append("<h1>My Courses</h1>").append(message(msg, ok));
        if (enrollments.isEmpty()) {
            sb.append("<div class=\"card\">You are not enrolled in any course yet. ")
              .append("<a href=\"/courses\">Browse the catalog</a> to start learning.</div>");
        }
        for (Enrollment e : enrollments) {
            Course c = courseOf.apply(e);
            if (c == null) {
                continue;
            }
            sb.append("<div class=\"card\"><h3>").append(esc(c.getTitle())).append("</h3>")
              .append("<p class=\"meta\">Instructor: ").append(esc(c.getInstructorName()))
              .append(" | Enrolled on ").append(e.getEnrolledAt().toLocalDate()).append("</p>")
              .append("<p>Progress: ").append(e.getProgressPercent()).append("%</p>")
              .append("<div class=\"bar\"><i style=\"width:").append(e.getProgressPercent()).append("%\"></i></div>")
              .append("</div>");
        }
        return layout("My Courses", user, sb.toString());
    }

    /** Escapes HTML special characters in user-supplied text. */
    static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
