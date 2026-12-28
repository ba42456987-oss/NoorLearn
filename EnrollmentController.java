package noorlearn.control;

import noorlearn.data.DataStore;
import noorlearn.model.Course;
import noorlearn.model.Enrollment;
import noorlearn.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Control (manager) class for the Enroll in Course use case
 * (UC-04) and for listing the courses of a student.
 */
public class EnrollmentController {

    public record Result(boolean success, String message) { }

    private final DataStore store;

    public EnrollmentController(DataStore store) {
        this.store = store;
    }

    /** UC-04 Enroll in Course. */
    public Result enroll(User student, int courseId) {
        if (student == null) {
            return new Result(false, "Please log in first to enroll in a course.");
        }
        Optional<Course> course = store.findCourseById(courseId);
        if (course.isEmpty()) {
            return new Result(false, "The selected course does not exist.");
        }
        if (store.isEnrolled(student.getEmail(), courseId)) {
            return new Result(false, "You are already enrolled in \""
                    + course.get().getTitle() + "\".");
        }
        Enrollment e = store.addEnrollment(student.getEmail(), courseId);
        return new Result(true, "Enrollment completed: you are now enrolled in \""
                + course.get().getTitle() + "\" (enrollment #"
                + e.getId() + ").");
    }

    /** Courses of a student together with their enrollments. */
    public List<Enrollment> myEnrollments(User student) {
        return store.enrollmentsOf(student.getEmail());
    }

    public Optional<Course> courseOf(Enrollment enrollment) {
        return store.findCourseById(enrollment.getCourseId());
    }
}
