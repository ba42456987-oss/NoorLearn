package noorlearn.control;

import noorlearn.data.DataStore;
import noorlearn.model.Course;

import java.util.List;
import java.util.Optional;

/**
 * Control (manager) class for the Browse and Search Courses
 * use case (UC-03). It hides the DataStore from the web layer
 * and applies the catalog rules (empty keyword = full catalog).
 */
public class CourseController {

    private final DataStore store;

    public CourseController(DataStore store) {
        this.store = store;
    }

    /** UC-03: full catalog, or the courses matching a keyword. */
    public List<Course> browse(String keyword) {
        return store.searchCourses(keyword == null ? "" : keyword);
    }

    /** Featured courses shown on the home page. */
    public List<Course> featured(int max) {
        return store.listCourses().stream().limit(max).toList();
    }

    public Optional<Course> details(int courseId) {
        return store.findCourseById(courseId);
    }
}
