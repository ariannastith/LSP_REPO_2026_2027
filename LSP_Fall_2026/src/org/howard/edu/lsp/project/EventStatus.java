package org.howard.edu.lsp.project;

/**
 * Lifecycle states of an {@link Event}.
 */
public enum EventStatus {
    /** The event accepts registrations. */
    OPEN,
    /** The event no longer accepts registrations but has not been canceled. */
    CLOSED,
    /** The event has been canceled. */
    CANCELED
}
