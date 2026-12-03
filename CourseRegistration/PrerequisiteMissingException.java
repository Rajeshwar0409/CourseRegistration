import java.util.List;

/** Thrown when a student has not completed the prerequisites of a course. */
public class PrerequisiteMissingException extends Exception {
    private final List<String> missing;

    public PrerequisiteMissingException(String message, List<String> missing) {
        super(message);
        this.missing = missing;
    }

    public List<String> getMissing() {
        return missing;
    }
}
