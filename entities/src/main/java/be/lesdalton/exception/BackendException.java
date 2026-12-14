package be.lesdalton.exception;

public class BackendException extends Exception {

    private final ErrorCode errorCode;
    public BackendException(ErrorCode errorCode,  String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BackendException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode()
    {
        return errorCode;
    }
}
