import java.time.DayOfWeek;
import java.time.LocalTime;

/** One weekly class meeting, e.g. MON 09:00-10:30. */
public class TimeSlot {
    private final DayOfWeek day;
    private final LocalTime start;
    private final LocalTime end;

    public TimeSlot(DayOfWeek day, LocalTime start, LocalTime end) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Start time must be before end time");
        }
        this.day = day;
        this.start = start;
        this.end = end;
    }

    /** Parses text like "MON 09:00-10:30". */
    public static TimeSlot parse(String text) {
        String[] parts = text.trim().split("\\s+");
        String[] times = parts[1].split("-");
        DayOfWeek d;
        switch (parts[0].toUpperCase().substring(0, 3)) {
            case "MON": d = DayOfWeek.MONDAY; break;
            case "TUE": d = DayOfWeek.TUESDAY; break;
            case "WED": d = DayOfWeek.WEDNESDAY; break;
            case "THU": d = DayOfWeek.THURSDAY; break;
            case "FRI": d = DayOfWeek.FRIDAY; break;
            case "SAT": d = DayOfWeek.SATURDAY; break;
            default: throw new IllegalArgumentException("Bad day: " + parts[0]);
        }
        return new TimeSlot(d, LocalTime.parse(times[0]), LocalTime.parse(times[1]));
    }

    public DayOfWeek getDay() { return day; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }

    /** Two slots clash if they are on the same day and their time ranges overlap. */
    public boolean overlaps(TimeSlot other) {
        return day == other.day && start.isBefore(other.end) && other.start.isBefore(end);
    }

    @Override
    public String toString() {
        String d = day.toString().substring(0, 3);
        return d + " " + start + "-" + end;
    }
}
