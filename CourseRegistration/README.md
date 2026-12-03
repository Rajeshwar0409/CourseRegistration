# Course Registration & Clash Detector (Java)

Console app. Throws `ScheduleConflictException` or `PrerequisiteMissingException` on student enrollment.

## Run in VS Code
1. Install JDK 11+ and the "Extension Pack for Java" in VS Code.
2. File > Open Folder > select this `CourseRegistration` folder.
3. Open `Main.java` and click **Run** above `public static void main`.

## Run from terminal
    javac *.java
    java Main      (interactive menu)
    java Demo      (automatic demo + 15 self-tests)

## Files
- Main.java - console menu UI
- Demo.java - automatic demo and 15 self-tests
- SampleData.java - sample courses and students
- RegistrationService.java - enroll/drop rules, clash detection, timetable
- Course.java, Student.java, TimeSlot.java - model classes
- ScheduleConflictException, PrerequisiteMissingException, EnrollmentException - custom exceptions

## Try this
- Enroll S001 in CS102 -> PrerequisiteMissingException
- Enroll S003 in MA101 then CS202 -> ScheduleConflictException
- Option 6 with `CS102,MA101` -> lists the clash
