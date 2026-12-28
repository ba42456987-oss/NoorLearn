package noorlearn.model;

/**
 * Entity class: a course offered on the NoorLearn platform.
 */
public class Course {

    private final int id;
    private final String title;
    private final String category;
    private final String instructorName;
    private final String level;
    private final int lessonsCount;
    private final String description;

    public Course(int id, String title, String category, String instructorName,
                  String level, int lessonsCount, String description) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.instructorName = instructorName;
        this.level = level;
        this.lessonsCount = lessonsCount;
        this.description = description;
    }

    public int getId()              { return id; }
    public String getTitle()        { return title; }
    public String getCategory()     { return category; }
    public String getInstructorName() { return instructorName; }
    public String getLevel()        { return level; }
    public int getLessonsCount()    { return lessonsCount; }
    public String getDescription()  { return description; }

    /** One line of the courses data file. */
    public String toRecord() {
        return id + "|" + title + "|" + category + "|" + instructorName
                + "|" + level + "|" + lessonsCount + "|" + description;
    }

    public static Course fromRecord(String line) {
        String[] p = line.split("\\|", -1);
        return new Course(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4],
                Integer.parseInt(p[5]), p[6]);
    }
}
