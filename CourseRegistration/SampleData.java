/** Sample courses and students used by Main and Demo. */
public class SampleData {
    public static void load(RegistrationService service) {
        service.addCourse(new Course("CS101", "Intro to Programming", 4, 3)
                .addSlot("MON 09:00-10:30").addSlot("WED 09:00-10:30"));
        service.addCourse(new Course("CS102", "Data Structures", 4, 30).addPrerequisite("CS101")
                .addSlot("TUE 09:00-10:30").addSlot("THU 09:00-10:30"));
        service.addCourse(new Course("CS201", "OOP with Java", 4, 30).addPrerequisite("CS101")
                .addSlot("MON 10:00-11:30").addSlot("FRI 10:00-11:30"));
        service.addCourse(new Course("CS202", "Database Systems", 3, 30).addPrerequisite("CS102")
                .addSlot("TUE 11:00-12:30").addSlot("THU 11:00-12:30"));
        service.addCourse(new Course("CS301", "Operating Systems", 4, 30)
                .addPrerequisite("CS201").addPrerequisite("CS102")
                .addSlot("WED 11:00-12:30").addSlot("FRI 14:00-15:30"));
        service.addCourse(new Course("MA101", "Calculus", 4, 30)
                .addSlot("TUE 09:30-11:00").addSlot("THU 11:00-12:00"));
        service.addCourse(new Course("PH101", "Physics", 3, 30)
                .addSlot("MON 14:00-15:30").addSlot("WED 14:00-15:30"));
        service.addCourse(new Course("EN101", "Communication English", 2, 30)
                .addSlot("FRI 09:00-10:00"));

        service.addStudent(new Student("S001", "Arun"));
        service.addStudent(new Student("S002", "Meena").addCompleted("CS101"));
        service.addStudent(new Student("S003", "Karthik")
                .addCompleted("CS101").addCompleted("CS102").addCompleted("CS201"));
    }
}
