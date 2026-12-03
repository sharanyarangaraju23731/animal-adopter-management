package adoption.exception;

public class DatabaseException extends Exception {

    private static final long serialVersionUID = 1L;

    public static final int ORA_UNIQUE_VIOLATION = 1;
    public static final int ORA_CHILD_RECORD_FOUND = 2292;

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}