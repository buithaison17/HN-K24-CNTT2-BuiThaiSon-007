package exception;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException() {
        super("Tên đăng nhập đã được sử dụng");
    }

    public UsernameAlreadyExistsException(String message) {
        super(message);
    }
}
