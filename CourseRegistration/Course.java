import java.util.ArrayList;
import java.util.List;

public class Course {
    private final String code;
    private final String name;
    private final int credits;
    private final int capacity;
    private final List<String> prerequisites = new ArrayList<>();
    private final List<TimeSlot> slots = new ArrayList<>();
    private int enrolledCount = 0;

    public Course(String code, String name, int credits, int capacity) {
        this.code = code;
        this.name = name;
        this.credits = credits;
        this.capacity = capacity;
    }

    public Course addPrerequisite(String courseCode) {
        prerequisites.add(courseCode);
        return this;
    }

    public Course addSlot(String slotText) {
        slots.add(TimeSlot.parse(slotText));
        return this;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
    public int getCapacity() { return capacity; }
    public List<String> getPrerequisites() { return prerequisites; }
    public List<TimeSlot> getSlots() { return slots; }
    public int getEnrolledCount() { return enrolledCount; }
    public boolean isFull() { return enrolledCount >= capacity; }

    void incrementEnrolled() { enrolledCount++; }
    void decrementEnrolled() { if (enrolledCount > 0) enrolledCount--; }

    /** Returns a description of the first overlapping slot pair, or null if no clash. */
    public String clashWith(Course other) {
        for (TimeSlot a : slots) {
            for (TimeSlot b : other.slots) {
                if (a.overlaps(b)) {
                    return code + " [" + a + "] overlaps " + other.code + " [" + b + "]";
                }
            }
        }
        return null;
    }

    public String scheduleText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < slots.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(slots.get(i));
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%-6s %-26s %dcr  seats %2d/%2d  prereq: %-12s  %s",
                code, name, credits, enrolledCount, capacity,
                prerequisites.isEmpty() ? "none" : String.join("+", prerequisites),
                scheduleText());
    }
}
