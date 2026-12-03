package org.howard.edu.lsp.project;

/**
 * Thrown when an event identifier does not match any event.
 */
public class EventNotFoundException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public EventNotFoundException(String message) {
        super(message);
    }
}
