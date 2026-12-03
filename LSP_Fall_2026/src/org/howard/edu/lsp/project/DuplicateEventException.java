package org.howard.edu.lsp.project;

/**
 * Thrown when an event identifier is already in use.
 */
public class DuplicateEventException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public DuplicateEventException(String message) {
        super(message);
    }
}
