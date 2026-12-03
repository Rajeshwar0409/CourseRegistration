import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Student {
    private final String id;
    private final String name;
    private final Set<String> completedCourses = new HashSet<>();
    private final List<Course> enrolledCourses = new ArrayList<>();

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public Student addCompleted(String courseCode) {
        completedCourses.add(courseCode.toUpperCase());
        return this;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Set<String> getCompletedCourses() { return completedCourses; }
    public List<Course> getEnrolledCourses() { return enrolledCourses; }

    public int totalCredits() {
        int sum = 0;
        for (Course c : enrolledCourses) sum += c.getCredits();
        return sum;
    }

    public boolean isEnrolledIn(String code) {
        for (Course c : enrolledCourses) {
            if (c.getCode().equalsIgnoreCase(code)) return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return id + " - " + name + "  (completed: "
                + (completedCourses.isEmpty() ? "none" : String.join(", ", completedCourses))
                + ")";
    }
}
