package noorlearn.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entity class: the link between a student and a course the
 * student has enrolled in, with the enrollment date and the
 * student's progress percentage in that course.
 */
public class Enrollment {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private final String studentEmail;
    private final int courseId;
    private final LocalDateTime enrolledAt;
    private int progressPercent;

    public Enrollment(int id, String studentEmail, int courseId,
                      LocalDateTime enrolledAt, int progressPercent) {
        this.id = id;
        this.studentEmail = studentEmail;
        this.courseId = courseId;
        this.enrolledAt = enrolledAt;
        this.progressPercent = progressPercent;
    }

    public int getId()                 { return id; }
    public String getStudentEmail()    { return studentEmail; }
    public int getCourseId()           { return courseId; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
    public int getProgressPercent()    { return progressPercent; }

    public void setProgressPercent(int progressPercent) {
        if (progressPercent < 0 || progressPercent > 100) {
            throw new IllegalArgumentException("progress must be 0..100");
        }
        this.progressPercent = progressPercent;
    }

    public String toRecord() {
        return id + "|" + studentEmail + "|" + courseId + "|"
                + enrolledAt.format(FMT) + "|" + progressPercent;
    }

    public static Enrollment fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        return new Enrollment(Integer.parseInt(p[0]), p[1],
                Integer.parseInt(p[2]), LocalDateTime.parse(p[3], FMT),
                Integer.parseInt(p[4]));
    }
}
