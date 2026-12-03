/** Other enrollment failures: course full, already enrolled, credit limit, unknown ids. */
public class EnrollmentException extends Exception {
    public EnrollmentException(String message) {
        super(message);
    }
}
