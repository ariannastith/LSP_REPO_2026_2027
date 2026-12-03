package org.howard.edu.lsp.project;

/**
 * Thrown when an event has reached its maximum capacity.
 */
public class EventFullException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public EventFullException(String message) {
        super(message);
    }
}
