import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Core logic: enrollment rules and clash detection. */
public class RegistrationService {
    public static final int MAX_CREDITS = 12;

    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final Map<String, Student> students = new LinkedHashMap<>();

    public void addCourse(Course c) { courses.put(c.getCode().toUpperCase(), c); }
    public void addStudent(Student s) { students.put(s.getId().toUpperCase(), s); }

    public Collection<Course> getCourses() { return courses.values(); }
    public Collection<Student> getStudents() { return students.values(); }
    public Course findCourse(String code) { return courses.get(code.trim().toUpperCase()); }
    public Student findStudent(String id) { return students.get(id.trim().toUpperCase()); }

    /**
     * Enrolls a student in a course.
     * Checks, in order: already enrolled, prerequisites, schedule clash, seats, credit limit.
     */
    public void enroll(String studentId, String courseCode)
            throws ScheduleConflictException, PrerequisiteMissingException, EnrollmentException {
        Student s = findStudent(studentId);
        if (s == null) throw new EnrollmentException("No student with id " + studentId);
        Course c = findCourse(courseCode);
        if (c == null) throw new EnrollmentException("No course with code " + courseCode);

        if (s.isEnrolledIn(c.getCode())) {
            throw new EnrollmentException(s.getName() + " is already enrolled in " + c.getCode());
        }

        List<String> missing = new ArrayList<>();
        for (String pre : c.getPrerequisites()) {
            if (!s.getCompletedCourses().contains(pre.toUpperCase())) missing.add(pre);
        }
        if (!missing.isEmpty()) {
            throw new PrerequisiteMissingException(
                    "Cannot enroll in " + c.getCode() + ": missing prerequisite(s) " + missing, missing);
        }

        for (Course existing : s.getEnrolledCourses()) {
            String clash = c.clashWith(existing);
            if (clash != null) {
                throw new ScheduleConflictException(
                        "Schedule conflict: " + clash, existing);
            }
        }

        if (c.isFull()) throw new EnrollmentException(c.getCode() + " is full");
        if (s.totalCredits() + c.getCredits() > MAX_CREDITS) {
            throw new EnrollmentException("Credit limit of " + MAX_CREDITS + " exceeded ("
                    + s.totalCredits() + " + " + c.getCredits() + ")");
        }

        s.getEnrolledCourses().add(c);
        c.incrementEnrolled();
    }

    public void drop(String studentId, String courseCode) throws EnrollmentException {
        Student s = findStudent(studentId);
        if (s == null) throw new EnrollmentException("No student with id " + studentId);
        Course target = null;
        for (Course c : s.getEnrolledCourses()) {
            if (c.getCode().equalsIgnoreCase(courseCode.trim())) target = c;
        }
        if (target == null) throw new EnrollmentException(s.getName() + " is not enrolled in " + courseCode);
        s.getEnrolledCourses().remove(target);
        target.decrementEnrolled();
    }

    /** Clash detector: checks every pair in an arbitrary list of course codes. */
    public List<String> detectClashes(List<String> courseCodes) {
        List<String> report = new ArrayList<>();
        List<Course> list = new ArrayList<>();
        for (String code : courseCodes) {
            Course c = findCourse(code);
            if (c == null) report.add("Unknown course: " + code);
            else list.add(c);
        }
        for (int i = 0; i < list.size(); i++) {
            for (int j = i + 1; j < list.size(); j++) {
                String clash = list.get(i).clashWith(list.get(j));
                if (clash != null) report.add(clash);
            }
        }
        return report;
    }

    public List<String> detectClashes(Student s) {
        List<String> codes = new ArrayList<>();
        for (Course c : s.getEnrolledCourses()) codes.add(c.getCode());
        return detectClashes(codes);
    }

    /** Prints a Mon-Sat weekly timetable for the student's enrolled courses. */
    public void printTimetable(Student s) {
        System.out.println("\nTimetable for " + s.getName() + " (" + s.totalCredits() + " credits)");
        if (s.getEnrolledCourses().isEmpty()) {
            System.out.println("  (no courses enrolled)");
            return;
        }
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"};
        for (String day : days) {
            List<String> lines = new ArrayList<>();
            for (Course c : s.getEnrolledCourses()) {
                for (TimeSlot t : c.getSlots()) {
                    if (t.getDay().toString().equals(day)) {
                        lines.add(t.getStart() + "-" + t.getEnd() + "  " + c.getCode() + " " + c.getName());
                    }
                }
            }
            if (!lines.isEmpty()) {
                java.util.Collections.sort(lines);
                System.out.println("  " + day.charAt(0) + day.substring(1).toLowerCase());
                for (String l : lines) System.out.println("    " + l);
            }
        }
    }
}
