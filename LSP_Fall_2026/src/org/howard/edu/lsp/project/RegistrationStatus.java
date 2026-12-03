package org.howard.edu.lsp.project;

/**
 * Lifecycle states of a {@link Registration}.
 */
public enum RegistrationStatus {
    /** The registration counts toward event capacity. */
    ACTIVE,
    /** The registration was canceled and no longer counts toward capacity. */
    CANCELED
}
