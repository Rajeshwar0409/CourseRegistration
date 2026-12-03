/**
 * Non-interactive demo and self-test.  Run:  java Demo
 * Prints sample enrollments, invalid inputs, and a PASS/FAIL test table.
 */
public class Demo {
    interface Check { String run() throws Exception; }

    static RegistrationService fresh() {
        RegistrationService s = new RegistrationService();
        SampleData.load(s);
        return s;
    }

    static String outcome(Check c) {
        try { return c.run(); } catch (Exception e) { return e.getClass().getSimpleName(); }
    }

    static void tryEnroll(RegistrationService svc, String sid, String code) {
        System.out.println("> enroll " + sid + " " + code);
        try {
            svc.enroll(sid, code);
            System.out.println("  -> SUCCESS");
        } catch (ScheduleConflictException | PrerequisiteMissingException | EnrollmentException e) {
            System.out.println("  -> [" + e.getClass().getSimpleName() + "] " + e.getMessage());
        }
    }

    static void banner(String t) {
        System.out.println("\n============================================================");
        System.out.println(t);
        System.out.println("============================================================");
    }

    public static void main(String[] args) {
        RegistrationService svc = fresh();

        banner("Sample 1: Valid enrollment (Meena)");
        tryEnroll(svc, "S002", "CS102");
        tryEnroll(svc, "S002", "CS201");
        tryEnroll(svc, "S002", "PH101");
        svc.printTimetable(svc.findStudent("S002"));

        banner("Sample 2: Prerequisite missing (Arun)");
        tryEnroll(svc, "S001", "CS102");
        tryEnroll(svc, "S001", "CS301");

        banner("Sample 3: Schedule conflict (Karthik)");
        tryEnroll(svc, "S003", "MA101");
        tryEnroll(svc, "S003", "CS202");

        banner("Sample 4: Back-to-back classes are allowed (Karthik)");
        tryEnroll(svc, "S003", "EN101");
        tryEnroll(svc, "S003", "CS201");
        System.out.println("Clashes in S003 schedule: " + svc.detectClashes(svc.findStudent("S003")));

        banner("Sample 5: Course full (CS101, capacity 3)");
        RegistrationService full = fresh();
        full.addStudent(new Student("S004", "Divya").addCompleted("CS101"));
        full.addStudent(new Student("S005", "Esha"));
        tryEnroll(full, "S001", "CS101");
        tryEnroll(full, "S002", "CS101");
        tryEnroll(full, "S003", "CS101");
        tryEnroll(full, "S005", "CS101");

        banner("Invalid inputs");
        RegistrationService inv = fresh();
        tryEnroll(inv, "S999", "CS101");
        tryEnroll(inv, "S001", "XX999");
        tryEnroll(inv, "S001", "CS101");
        tryEnroll(inv, "S001", "CS101");
        try { inv.drop("S001", "PH101"); } catch (EnrollmentException e) {
            System.out.println("> drop S001 PH101\n  -> [EnrollmentException] " + e.getMessage());
        }
        System.out.println("> detect clashes CS102,MA101");
        for (String r : inv.detectClashes(java.util.Arrays.asList("CS102", "MA101"))) {
            System.out.println("  -> CLASH: " + r);
        }

        runTests();
    }

    static void runTests() {
        banner("Self-test results");
        String[][] rows = new String[16][];
        int n = 0, pass = 0;

        n = add(rows, n, "Valid enrollment succeeds", "OK", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S002", "CS102"); return "OK"; }));
        n = add(rows, n, "Credits updated after enroll", "4", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S002", "CS102");
            return String.valueOf(s.findStudent("S002").totalCredits()); }));
        n = add(rows, n, "Seat count increments", "1", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S002", "CS102");
            return String.valueOf(s.findCourse("CS102").getEnrolledCount()); }));
        n = add(rows, n, "Missing prerequisite rejected", "PrerequisiteMissingException", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S001", "CS102"); return "OK"; }));
        n = add(rows, n, "Two missing prerequisites listed", "[CS201, CS102]", outcome(() -> {
            RegistrationService s = fresh();
            try { s.enroll("S001", "CS301"); return "OK"; }
            catch (PrerequisiteMissingException e) { return e.getMissing().toString(); } }));
        n = add(rows, n, "Partial overlap rejected", "ScheduleConflictException", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S003", "MA101"); s.enroll("S003", "CS202"); return "OK"; }));
        n = add(rows, n, "Back-to-back slots allowed", "OK", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S003", "EN101"); s.enroll("S003", "CS201"); return "OK"; }));
        n = add(rows, n, "Full course rejected", "EnrollmentException", outcome(() -> {
            RegistrationService s = fresh(); s.addStudent(new Student("S004", "D"));
            s.enroll("S001", "CS101"); s.enroll("S002", "CS101"); s.enroll("S003", "CS101");
            s.enroll("S004", "CS101"); return "OK"; }));
        n = add(rows, n, "Duplicate enrollment rejected", "EnrollmentException", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S001", "CS101"); s.enroll("S001", "CS101"); return "OK"; }));
        n = add(rows, n, "Credit limit (12) enforced", "EnrollmentException", outcome(() -> {
            RegistrationService s = fresh();
            s.enroll("S003", "CS301"); s.enroll("S003", "MA101"); s.enroll("S003", "PH101");
            s.enroll("S003", "EN101"); return "OK"; }));
        n = add(rows, n, "Drop frees seat and credits", "0/0", outcome(() -> {
            RegistrationService s = fresh(); s.enroll("S002", "CS102"); s.drop("S002", "CS102");
            return s.findCourse("CS102").getEnrolledCount() + "/" + s.findStudent("S002").totalCredits(); }));
        n = add(rows, n, "Unknown student rejected", "EnrollmentException", outcome(() -> {
            fresh().enroll("S999", "CS101"); return "OK"; }));
        n = add(rows, n, "Unknown course rejected", "EnrollmentException", outcome(() -> {
            fresh().enroll("S001", "XX999"); return "OK"; }));
        n = add(rows, n, "Detector finds CS102/MA101 clash", "1", outcome(() ->
            String.valueOf(fresh().detectClashes(java.util.Arrays.asList("CS102", "MA101")).size())));
        n = add(rows, n, "End-before-start slot rejected", "IllegalArgumentException", outcome(() -> {
            TimeSlot.parse("MON 10:00-09:00"); return "OK"; }));

        System.out.printf("%-3s %-36s %-30s %-30s %s%n", "No", "Test", "Expected", "Actual", "Status");
        for (int i = 0; i < n; i++) {
            boolean ok = rows[i][1].equals(rows[i][2]);
            if (ok) pass++;
            System.out.printf("%-3d %-36s %-30s %-30s %s%n", i + 1, rows[i][0], rows[i][1], rows[i][2], ok ? "PASS" : "FAIL");
        }
        System.out.println("\n" + pass + " of " + n + " tests passed.");
    }

    static int add(String[][] rows, int n, String name, String expected, String actual) {
        rows[n] = new String[] {name, expected, actual};
        return n + 1;
    }
}
