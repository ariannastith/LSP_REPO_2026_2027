package org.howard.edu.lsp.project;

/**
 * Thrown when a registration operation is not allowed in its current state.
 */
public class InvalidRegistrationStateException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public InvalidRegistrationStateException(String message) {
        super(message);
    }
}
