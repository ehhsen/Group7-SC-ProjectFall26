package repository;

public class DatabaseAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DatabaseAccessException(String message, Throwable cause) {
        super(withCauseMessage(message, cause), cause);
    }

    public DatabaseAccessException(String message) {
        super(message);
    }

    private static String withCauseMessage(String message, Throwable cause) {
        if (cause == null || cause.getMessage() == null || cause.getMessage().isEmpty()) {
            return message;
        }
        return message + " Details: " + cause.getMessage();
    }
}
