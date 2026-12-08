package use_case;

/**
 * Something went wrong while talking to a remote service, such as a city lookup
 * or a weather service.
 */
public class RemoteServiceException extends Exception {

    /**
     * Creates the exception.
     * @param message a short message for the developer
     */
    public RemoteServiceException(String message) {
        super(message);
    }

    /**
     * Creates the exception and keeps the original cause.
     * @param message a short message for the developer
     * @param cause the original exception
     */
    public RemoteServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
