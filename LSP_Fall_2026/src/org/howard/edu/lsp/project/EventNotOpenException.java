package org.howard.edu.lsp.project;

/**
 * Thrown when registering for an event whose status is not OPEN.
 */
public class EventNotOpenException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public EventNotOpenException(String message) {
        super(message);
    }
}
