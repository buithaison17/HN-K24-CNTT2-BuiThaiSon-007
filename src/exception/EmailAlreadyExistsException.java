package exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException() {
        super("Email đã được sử dụng");
    }

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
