package de.fhfrankfurt.viatrix.core.api.exception;

/**
 *
 * RuntimeException thrown when a connection to SUMO fails
 * or an invalid operation related to SUMO is performed.
 * <p> This is an unchecked exception, so it does not need to be
 * explicitly caught or declared.</p>
 */
public class SumoConnectionException extends RuntimeException {
    /**
     * Creates a new SumoConnectionException with a default message.
     */
    public SumoConnectionException() {
        super("Invalid Sumo Connection or Operation.");
    }

    /**
     * Creates a new SumoConnectionException with a custom message.
     *
     * @param message the detailed message of the exception
     */
    public SumoConnectionException(String message) {
        super(message);
    }

    /**
     * Creates a new SumoConnectionException with a custom message
     * and a cause (Throwable).
     *
     * @param message the detailed message of the exception
     * @param cause the cause that triggered this exception
     */
    public SumoConnectionException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates a new SumoConnectionException with a cause (Throwable).
     *
     * @param cause the cause that triggered this exception
     */
    public SumoConnectionException(Throwable cause) {
        super(cause);
    }


}
