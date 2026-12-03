package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

/**
 * An attendee's participation in exactly one event.
 */
public final class Registration {
    private final String id;
    private final Attendee attendee;
    private final Event event;
    private final LocalDateTime timestamp;
    private RegistrationStatus status;

    /**
     * Creates an ACTIVE registration.
     *
     * @param id        registration identifier
     * @param attendee  the registering attendee
     * @param event     the event being registered for
     * @param timestamp when the registration was made
     * @throws InvalidInputException if any argument is null/blank
     */
    public Registration(String id, Attendee attendee, Event event, LocalDateTime timestamp) {
        this.id = Validation.requireText(id, "Registration id");
        this.attendee = Validation.requireNonNull(attendee, "Attendee");
        this.event = Validation.requireNonNull(event, "Event");
        this.timestamp = Validation.requireNonNull(timestamp, "Timestamp");
        this.status = RegistrationStatus.ACTIVE;
    }

    /**
     * Marks this registration as canceled (package-private).
     */
    void markCanceled() {
        this.status = RegistrationStatus.CANCELED;
    }

    /** @return the registration identifier */
    public String getId() { return id; }

    /** @return the attendee */
    public Attendee getAttendee() { return attendee; }

    /** @return the event */
    public Event getEvent() { return event; }

    /** @return the time the registration was made */
    public LocalDateTime getTimestamp() { return timestamp; }

    /** @return the registration status */
    public RegistrationStatus getStatus() { return status; }

    /** @return true if the registration is ACTIVE */
    public boolean isActive() { return status == RegistrationStatus.ACTIVE; }

    /** @return a readable description of this registration */
    @Override
    public String toString() {
        return "Registration[" + id + ", " + attendee.getId() + " -> " + event.getId()
                + ", " + timestamp + ", " + status + "]";
    }
}
