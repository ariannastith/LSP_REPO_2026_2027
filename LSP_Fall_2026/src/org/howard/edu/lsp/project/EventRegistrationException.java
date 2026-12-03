package org.howard.edu.lsp.project;

/**
 * Base class for all checked-free (unchecked) exceptions signalling an invalid
 * operation in the event registration system.
 */
public class EventRegistrationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message description of the problem
     */
    public EventRegistrationException(String message) {
        super(message);
    }
}
