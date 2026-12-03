package org.howard.edu.lsp.project;

/**
 * Thrown when an event operation is not allowed in the event's current state or time.
 */
public class InvalidEventStateException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public InvalidEventStateException(String message) {
        super(message);
    }
}
