package pl.er.shoper.client.exception;

public class ShoperApiException extends RuntimeException {

    private final int statusCode;
    private final String errorCode;

    public ShoperApiException(int statusCode, String errorCode, String message) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return "ShoperApiException{statusCode=%d, errorCode='%s', message='%s'}"
                .formatted(statusCode, errorCode, getMessage());
    }
}
