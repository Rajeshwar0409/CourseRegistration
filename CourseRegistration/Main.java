import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final RegistrationService service = new RegistrationService();
    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        SampleData.load(service);
        System.out.println("=== Course Registration & Clash Detector ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose an option: ");
            switch (choice) {
                case "1": listCourses(); break;
                case "2": listStudents(); break;
                case "3": enrollFlow(); break;
                case "4": dropFlow(); break;
                case "5": timetableFlow(); break;
                case "6": clashCheckFlow(); break;
                case "7": markCompletedFlow(); break;
                case "8": addCourseFlow(); break;
                case "9": addStudentFlow(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option, try again.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("1. List courses");
        System.out.println("2. List students");
        System.out.println("3. Enroll a student in a course");
        System.out.println("4. Drop a course");
        System.out.println("5. View student timetable");
        System.out.println("6. Check clashes for a list of courses");
        System.out.println("7. Mark a course as completed for a student");
        System.out.println("8. Add a new course");
        System.out.println("9. Add a new student");
        System.out.println("0. Exit");
    }

    private static String prompt(String msg) {
        System.out.print(msg);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static void listCourses() {
        System.out.println();
        for (Course c : service.getCourses()) System.out.println(c);
    }

    private static void listStudents() {
        System.out.println();
        for (Student s : service.getStudents()) System.out.println(s);
    }

    private static void enrollFlow() {
        String sid = prompt("Student id: ");
        String code = prompt("Course code: ");
        try {
            service.enroll(sid, code);
            System.out.println("SUCCESS: enrolled " + sid.toUpperCase() + " in " + code.toUpperCase());
        } catch (ScheduleConflictException e) {
            System.out.println("[ScheduleConflictException] " + e.getMessage());
        } catch (PrerequisiteMissingException e) {
            System.out.println("[PrerequisiteMissingException] " + e.getMessage());
        } catch (EnrollmentException e) {
            System.out.println("[EnrollmentException] " + e.getMessage());
        }
    }

    private static void dropFlow() {
        try {
            service.drop(prompt("Student id: "), prompt("Course code: "));
            System.out.println("Course dropped.");
        } catch (EnrollmentException e) {
            System.out.println("[EnrollmentException] " + e.getMessage());
        }
    }

    private static void timetableFlow() {
        Student s = service.findStudent(prompt("Student id: "));
        if (s == null) System.out.println("Student not found.");
        else service.printTimetable(s);
    }

    private static void clashCheckFlow() {
        String line = prompt("Enter course codes separated by commas (e.g. CS101,MA101): ");
        List<String> codes = new ArrayList<>();
        for (String p : line.split(",")) if (!p.trim().isEmpty()) codes.add(p.trim());
        List<String> report = service.detectClashes(codes);
        if (report.isEmpty()) System.out.println("No clashes found.");
        else for (String r : report) System.out.println("CLASH: " + r);
    }

    private static void markCompletedFlow() {
        Student s = service.findStudent(prompt("Student id: "));
        if (s == null) { System.out.println("Student not found."); return; }
        String code = prompt("Completed course code: ");
        if (service.findCourse(code) == null) { System.out.println("Course not found."); return; }
        s.addCompleted(code);
        System.out.println("Recorded.");
    }

    private static void addCourseFlow() {
        try {
            String code = prompt("Course code: ").toUpperCase();
            String name = prompt("Course name: ");
            int credits = Integer.parseInt(prompt("Credits: "));
            int cap = Integer.parseInt(prompt("Capacity: "));
            Course c = new Course(code, name, credits, cap);
            String pre = prompt("Prerequisites (comma separated, blank for none): ");
            for (String p : pre.split(",")) if (!p.trim().isEmpty()) c.addPrerequisite(p.trim().toUpperCase());
            String slots = prompt("Slots separated by ';' (e.g. MON 09:00-10:30; WED 09:00-10:30): ");
            for (String sl : slots.split(";")) if (!sl.trim().isEmpty()) c.addSlot(sl.trim());
            service.addCourse(c);
            System.out.println("Course added.");
        } catch (RuntimeException e) {
            System.out.println("Invalid input, course not added (" + e.getMessage() + ")");
        }
    }

    private static void addStudentFlow() {
        String id = prompt("Student id: ").toUpperCase();
        String name = prompt("Name: ");
        if (id.isEmpty() || name.isEmpty()) { System.out.println("Id and name required."); return; }
        service.addStudent(new Student(id, name));
        System.out.println("Student added.");
    }
}
