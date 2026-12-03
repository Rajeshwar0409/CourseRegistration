/** Thrown when a course's timings overlap with a course the student is already enrolled in. */
public class ScheduleConflictException extends Exception {
    private final Course conflictingCourse;

    public ScheduleConflictException(String message, Course conflictingCourse) {
        super(message);
        this.conflictingCourse = conflictingCourse;
    }

    public Course getConflictingCourse() {
        return conflictingCourse;
    }
}
