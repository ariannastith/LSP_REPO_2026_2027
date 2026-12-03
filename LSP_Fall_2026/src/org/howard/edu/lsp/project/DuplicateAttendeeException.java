package org.howard.edu.lsp.project;

/**
 * Thrown when an attendee identifier is already in use.
 */
public class DuplicateAttendeeException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public DuplicateAttendeeException(String message) {
        super(message);
    }
}
