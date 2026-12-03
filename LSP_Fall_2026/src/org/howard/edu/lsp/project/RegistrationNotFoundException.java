package org.howard.edu.lsp.project;

/**
 * Thrown when a registration identifier does not match any registration.
 */
public class RegistrationNotFoundException extends EventRegistrationException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message description of the problem
     */
    public RegistrationNotFoundException(String message) {
        super(message);
    }
}
