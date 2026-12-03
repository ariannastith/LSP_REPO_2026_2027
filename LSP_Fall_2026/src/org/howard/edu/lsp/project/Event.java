package org.howard.edu.lsp.project;

import java.time.LocalDateTime;

/**
 * A university-sponsored activity that attendees may register to attend.
 * The identifier is fixed; other details are changed only through the
 * {@link EventRegistrationSystem}, which enforces the business rules
 * (mutators are package-private for encapsulation).
 */
public final class Event {
    private final String id;
    private String name;
    private String description;
    private String location;
    private LocalDateTime dateTime;
    private int capacity;
    private EventStatus status;

    /**
     * Creates a new event with status {@link EventStatus#OPEN}.
     *
     * @param id          unique event identifier
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum attendee capacity (at least 1)
     * @throws InvalidInputException if any value is null/blank or capacity is below 1
     */
    public Event(String id, String name, String description, String location,
                 LocalDateTime dateTime, int capacity) {
        this.id = Validation.requireText(id, "Event id");
        apply(name, description, location, dateTime, capacity);
        this.status = EventStatus.OPEN;
    }

    /**
     * Validates and assigns the modifiable details of this event.
     *
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum capacity
     */
    private void apply(String name, String description, String location,
                       LocalDateTime dateTime, int capacity) {
        Validation.requireText(name, "Event name");
        Validation.requireText(description, "Event description");
        Validation.requireText(location, "Event location");
        Validation.requireNonNull(dateTime, "Event date/time");
        Validation.requireValidCapacity(capacity);
        this.name = name;
        this.description = description;
        this.location = location;
        this.dateTime = dateTime;
        this.capacity = capacity;
    }

    /**
     * Replaces the modifiable details of this event (package-private).
     *
     * @param name        new name
     * @param description new description
     * @param location    new location
     * @param dateTime    new date and time
     * @param capacity    new capacity
     */
    void update(String name, String description, String location,
                LocalDateTime dateTime, int capacity) {
        apply(name, description, location, dateTime, capacity);
    }

    /**
     * Sets the status of this event (package-private).
     *
     * @param status the new status
     */
    void setStatus(EventStatus status) {
        this.status = status;
    }

    /** @return the unique event identifier */
    public String getId() { return id; }

    /** @return the event name */
    public String getName() { return name; }

    /** @return the event description */
    public String getDescription() { return description; }

    /** @return the event location */
    public String getLocation() { return location; }

    /** @return the event date and time */
    public LocalDateTime getDateTime() { return dateTime; }

    /** @return the maximum attendee capacity */
    public int getCapacity() { return capacity; }

    /** @return the current status */
    public EventStatus getStatus() { return status; }

    /** @return a readable description of this event */
    @Override
    public String toString() {
        return "Event[" + id + ", " + name + ", " + location + ", " + dateTime
                + ", capacity=" + capacity + ", " + status + "]";
    }
}
