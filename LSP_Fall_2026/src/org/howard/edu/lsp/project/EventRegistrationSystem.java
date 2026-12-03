package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Facade/service that manages events, attendees and registrations in memory
 * and enforces all business rules.
 *
 * <p>A {@link Clock} is injected so time-dependent rules (modification before the
 * event date, registration timestamps) are deterministic and testable.
 *
 * <p>Design decisions where the specification is silent: canceling an event does not
 * alter its existing registrations; a canceled event cannot be modified, closed or
 * re-canceled; only OPEN events can be closed; an attendee may register again for an
 * event after canceling an earlier registration.
 */
public class EventRegistrationSystem {
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();
    private final Map<String, Registration> registrations = new LinkedHashMap<>();
    private final Clock clock;
    private int nextRegistrationNumber = 1;

    /** Creates a system that uses the system default clock. */
    public EventRegistrationSystem() {
        this(Clock.systemDefaultZone());
    }

    /**
     * Creates a system using the supplied clock.
     *
     * @param clock the time source
     * @throws InvalidInputException if clock is null
     */
    public EventRegistrationSystem(Clock clock) {
        this.clock = Validation.requireNonNull(clock, "Clock");
    }

    // ---------------------------------------------------------------- events

    /**
     * Creates a new OPEN event.
     *
     * @param id          unique event identifier
     * @param name        event name
     * @param description event description
     * @param location    event location
     * @param dateTime    event date and time
     * @param capacity    maximum capacity (at least 1)
     * @return the created event
     * @throws DuplicateEventException if the identifier is already used
     * @throws InvalidInputException   if any value is invalid
     */
    public Event createEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int capacity) {
        Validation.requireText(id, "Event id");
        if (events.containsKey(id)) {
            throw new DuplicateEventException("Event id already exists: " + id);
        }
        Event event = new Event(id, name, description, location, dateTime, capacity);
        events.put(id, event);
        return event;
    }

    /**
     * Retrieves an event.
     *
     * @param id event identifier
     * @return the event
     * @throws EventNotFoundException if no such event exists
     */
    public Event getEvent(String id) {
        Event event = id == null ? null : events.get(id);
        if (event == null) {
            throw new EventNotFoundException("Event not found: " + id);
        }
        return event;
    }

    /**
     * Returns all events in creation order.
     *
     * @return a new list of events
     */
    public List<Event> getAllEvents() {
        return new ArrayList<>(events.values());
    }

    /**
     * Modifies an event's details; allowed only before the event's current date/time and
     * while the event is not canceled. The new capacity may not be lower than the
     * number of ACTIVE registrations.
     *
     * @param id          event identifier
     * @param name        new name
     * @param description new description
     * @param location    new location
     * @param dateTime    new date and time
     * @param capacity    new capacity
     * @return the updated event
     * @throws EventNotFoundException     if the event does not exist
     * @throws InvalidEventStateException if the event is canceled, has already occurred,
     *                                    or the capacity is below current registrations
     * @throws InvalidInputException      if any value is invalid
     */
    public Event updateEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int capacity) {
        Event event = getEvent(id);
        if (event.getStatus() == EventStatus.CANCELED) {
            throw new InvalidEventStateException("Canceled events cannot be modified: " + id);
        }
        if (!LocalDateTime.now(clock).isBefore(event.getDateTime())) {
            throw new InvalidEventStateException("Event date has passed; cannot modify: " + id);
        }
        Validation.requireValidCapacity(capacity);
        int active = countActiveRegistrations(id);
        if (capacity < active) {
            throw new InvalidEventStateException("Capacity " + capacity
                    + " is below current registrations (" + active + ")");
        }
        event.update(name, description, location, dateTime, capacity);
        return event;
    }

    /**
     * Closes an OPEN event so it accepts no further registrations.
     *
     * @param id event identifier
     * @throws EventNotFoundException     if the event does not exist
     * @throws InvalidEventStateException if the event is not OPEN
     */
    public void closeEvent(String id) {
        Event event = getEvent(id);
        if (event.getStatus() != EventStatus.OPEN) {
            throw new InvalidEventStateException("Only OPEN events can be closed; status is "
                    + event.getStatus());
        }
        event.setStatus(EventStatus.CLOSED);
    }

    /**
     * Cancels an event (OPEN or CLOSED). Existing registrations are left unchanged.
     *
     * @param id event identifier
     * @throws EventNotFoundException     if the event does not exist
     * @throws InvalidEventStateException if the event is already canceled
     */
    public void cancelEvent(String id) {
        Event event = getEvent(id);
        if (event.getStatus() == EventStatus.CANCELED) {
            throw new InvalidEventStateException("Event is already canceled: " + id);
        }
        event.setStatus(EventStatus.CANCELED);
    }

    // ------------------------------------------------------------- attendees

    /**
     * Creates an attendee record.
     *
     * @param id        unique attendee identifier
     * @param firstName first name
     * @param lastName  last name
     * @param email     email address
     * @return the created attendee
     * @throws DuplicateAttendeeException if the identifier is already used
     * @throws InvalidInputException      if any value is invalid
     */
    public Attendee createAttendee(String id, String firstName, String lastName, String email) {
        Validation.requireText(id, "Attendee id");
        if (attendees.containsKey(id)) {
            throw new DuplicateAttendeeException("Attendee id already exists: " + id);
        }
        Attendee attendee = new Attendee(id, firstName, lastName, email);
        attendees.put(id, attendee);
        return attendee;
    }

    /**
     * Retrieves an attendee.
     *
     * @param id attendee identifier
     * @return the attendee
     * @throws AttendeeNotFoundException if no such attendee exists
     */
    public Attendee getAttendee(String id) {
        Attendee attendee = id == null ? null : attendees.get(id);
        if (attendee == null) {
            throw new AttendeeNotFoundException("Attendee not found: " + id);
        }
        return attendee;
    }

    // --------------------------------------------------------- registrations

    /**
     * Registers an attendee for an event. Requires that the attendee and event exist,
     * the event is OPEN, capacity has not been reached, and the attendee has no ACTIVE
     * registration for the event.
     *
     * @param attendeeId attendee identifier
     * @param eventId    event identifier
     * @return the new ACTIVE registration
     * @throws AttendeeNotFoundException      if the attendee does not exist
     * @throws EventNotFoundException         if the event does not exist
     * @throws EventNotOpenException          if the event is CLOSED or CANCELED
     * @throws DuplicateRegistrationException if the attendee is already registered
     * @throws EventFullException             if the event is at capacity
     */
    public Registration register(String attendeeId, String eventId) {
        Attendee attendee = getAttendee(attendeeId);
        Event event = getEvent(eventId);
        if (event.getStatus() != EventStatus.OPEN) {
            throw new EventNotOpenException("Event is " + event.getStatus()
                    + " and cannot accept registrations: " + eventId);
        }
        if (findActive(attendeeId, eventId) != null) {
            throw new DuplicateRegistrationException("Attendee " + attendeeId
                    + " is already registered for event " + eventId);
        }
        if (countActiveRegistrations(eventId) >= event.getCapacity()) {
            throw new EventFullException("Event is at capacity (" + event.getCapacity() + "): " + eventId);
        }
        Registration registration = new Registration("REG-" + nextRegistrationNumber++,
                attendee, event, LocalDateTime.now(clock));
        registrations.put(registration.getId(), registration);
        return registration;
    }

    /**
     * Retrieves a registration.
     *
     * @param registrationId registration identifier
     * @return the registration
     * @throws RegistrationNotFoundException if no such registration exists
     */
    public Registration getRegistration(String registrationId) {
        Registration registration = registrationId == null ? null : registrations.get(registrationId);
        if (registration == null) {
            throw new RegistrationNotFoundException("Registration not found: " + registrationId);
        }
        return registration;
    }

    /**
     * Cancels a registration, freeing its capacity.
     *
     * @param registrationId registration identifier
     * @throws RegistrationNotFoundException     if the registration does not exist
     * @throws InvalidRegistrationStateException if it is already canceled
     */
    public void cancelRegistration(String registrationId) {
        Registration registration = getRegistration(registrationId);
        if (!registration.isActive()) {
            throw new InvalidRegistrationStateException("Registration already canceled: " + registrationId);
        }
        registration.markCanceled();
    }

    /**
     * Lists attendees with an ACTIVE registration for an event, in registration order.
     *
     * @param eventId event identifier
     * @return a new list of attendees
     * @throws EventNotFoundException if the event does not exist
     */
    public List<Attendee> getAttendeesForEvent(String eventId) {
        getEvent(eventId);
        List<Attendee> result = new ArrayList<>();
        for (Registration r : registrations.values()) {
            if (r.isActive() && r.getEvent().getId().equals(eventId)) {
                result.add(r.getAttendee());
            }
        }
        return result;
    }

    /**
     * Lists events for which an attendee has an ACTIVE registration, in registration order.
     *
     * @param attendeeId attendee identifier
     * @return a new list of events
     * @throws AttendeeNotFoundException if the attendee does not exist
     */
    public List<Event> getEventsForAttendee(String attendeeId) {
        getAttendee(attendeeId);
        List<Event> result = new ArrayList<>();
        for (Registration r : registrations.values()) {
            if (r.isActive() && r.getAttendee().getId().equals(attendeeId)) {
                result.add(r.getEvent());
            }
        }
        return result;
    }

    /**
     * Counts ACTIVE registrations for an event.
     *
     * @param eventId event identifier
     * @return the number of ACTIVE registrations
     * @throws EventNotFoundException if the event does not exist
     */
    public int getActiveRegistrationCount(String eventId) {
        getEvent(eventId);
        return countActiveRegistrations(eventId);
    }

    /**
     * Counts ACTIVE registrations for an event without validating the id.
     *
     * @param eventId event identifier
     * @return the number of ACTIVE registrations
     */
    private int countActiveRegistrations(String eventId) {
        int count = 0;
        for (Registration r : registrations.values()) {
            if (r.isActive() && r.getEvent().getId().equals(eventId)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Finds an ACTIVE registration for an attendee/event pair.
     *
     * @param attendeeId attendee identifier
     * @param eventId    event identifier
     * @return the registration, or null if none
     */
    private Registration findActive(String attendeeId, String eventId) {
        for (Registration r : registrations.values()) {
            if (r.isActive() && r.getAttendee().getId().equals(attendeeId)
                    && r.getEvent().getId().equals(eventId)) {
                return r;
            }
        }
        return null;
    }
}
