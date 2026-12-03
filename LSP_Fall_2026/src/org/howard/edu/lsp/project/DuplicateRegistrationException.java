package org.howard.edu.lsp.project;

/**
 * Thrown when an attendee already has an ACTIVE registration for an event.
 */
public class DuplicateRegistrationException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
