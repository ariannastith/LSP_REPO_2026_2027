package org.howard.edu.lsp.project;

/**
 * Thrown when an argument is null, blank, or otherwise invalid.
 */
public class InvalidInputException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public InvalidInputException(String message) {
        super(message);
    }
}
