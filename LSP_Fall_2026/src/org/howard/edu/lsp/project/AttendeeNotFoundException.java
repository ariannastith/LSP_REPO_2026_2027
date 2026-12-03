package org.howard.edu.lsp.project;

/**
 * Thrown when an attendee identifier does not match any attendee.
 */
public class AttendeeNotFoundException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public AttendeeNotFoundException(String message) {
        super(message);
    }
}
