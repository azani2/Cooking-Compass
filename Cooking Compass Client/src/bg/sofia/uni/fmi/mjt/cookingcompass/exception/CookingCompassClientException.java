package bg.sofia.uni.fmi.mjt.cookingcompass.exception;

public class CookingCompassClientException extends Exception {
    private static final String DEFAULT_ERROR_CODE = "";
    private final String errorCode;
    private final String errorMessage;

    public CookingCompassClientException(String message) {
        super(message);
        this.errorMessage = message;
        errorCode = DEFAULT_ERROR_CODE;
    }

    public CookingCompassClientException(String code, String message) {
        super(code + ": " + message);
        this.errorCode = code;
        this.errorMessage = message;
    }

    public CookingCompassClientException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = DEFAULT_ERROR_CODE;
        this.errorMessage = message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
