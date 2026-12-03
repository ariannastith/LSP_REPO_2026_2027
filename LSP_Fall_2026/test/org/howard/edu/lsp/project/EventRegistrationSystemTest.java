package org.howard.edu.lsp.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * JUnit 5 tests for the Howard University event registration system.
 */
class EventRegistrationSystemTest {
    private static final ZoneId ZONE = ZoneId.of("UTC");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 9, 0);
    private static final LocalDateTime FUTURE = LocalDateTime.of(2027, 2, 1, 18, 0);

    private EventRegistrationSystem system;

    /** Creates a fresh system with a fixed clock and sample data before each test. */
    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
        system = new EventRegistrationSystem(clock);
        system.createEvent("E1", "Career Fair", "Meet employers", "Blackburn Center", FUTURE, 2);
        system.createAttendee("A1", "Ada", "Lovelace", "ada@howard.edu");
        system.createAttendee("A2", "Alan", "Turing", "alan@howard.edu");
        system.createAttendee("A3", "Grace", "Hopper", "grace@howard.edu");
    }

    // ------------------------------------------------------------ events
    /** Verifies behavior: create event stores fields. */
    @Test
    @DisplayName("Create event stores all fields and starts OPEN")
    void createEventStoresFields() {
        Event e = system.getEvent("E1");
        assertEquals("E1", e.getId());
        assertEquals("Career Fair", e.getName());
        assertEquals("Meet employers", e.getDescription());
        assertEquals("Blackburn Center", e.getLocation());
        assertEquals(FUTURE, e.getDateTime());
        assertEquals(2, e.getCapacity());
        assertEquals(EventStatus.OPEN, e.getStatus());
    }

    /** Verifies behavior: duplicate event id rejected. */
    @Test
    void duplicateEventIdRejected() {
        assertThrows(DuplicateEventException.class,
                () -> system.createEvent("E1", "X", "X", "X", FUTURE, 5));
        assertEquals(1, system.getAllEvents().size());
    }

    /** Verifies behavior: invalid event input rejected. */
    @Test
    void invalidEventInputRejected() {
        assertThrows(InvalidInputException.class, () -> system.createEvent(" ", "n", "d", "l", FUTURE, 5));
        assertThrows(InvalidInputException.class, () -> system.createEvent(null, "n", "d", "l", FUTURE, 5));
        assertThrows(InvalidInputException.class, () -> system.createEvent("E2", "", "d", "l", FUTURE, 5));
        assertThrows(InvalidInputException.class, () -> system.createEvent("E2", "n", null, "l", FUTURE, 5));
        assertThrows(InvalidInputException.class, () -> system.createEvent("E2", "n", "d", " ", FUTURE, 5));
        assertThrows(InvalidInputException.class, () -> system.createEvent("E2", "n", "d", "l", null, 5));
        assertEquals(1, system.getAllEvents().size());
    }

    /** Verifies behavior: capacity boundary. */
    @Test
    void capacityBoundary() {
        assertThrows(InvalidInputException.class, () -> system.createEvent("E2", "n", "d", "l", FUTURE, 0));
        assertThrows(InvalidInputException.class, () -> system.createEvent("E2", "n", "d", "l", FUTURE, -3));
        Event e = system.createEvent("E2", "n", "d", "l", FUTURE, 1);
        assertEquals(1, e.getCapacity());
    }

    /** Verifies behavior: get event not found. */
    @Test
    void getEventNotFound() {
        assertThrows(EventNotFoundException.class, () -> system.getEvent("nope"));
        assertThrows(EventNotFoundException.class, () -> system.getEvent(null));
    }

    /** Verifies behavior: get all events returns copy in order. */
    @Test
    void getAllEventsReturnsCopyInOrder() {
        system.createEvent("E2", "Gala", "d", "l", FUTURE, 5);
        List<Event> all = system.getAllEvents();
        assertEquals(2, all.size());
        assertEquals("E1", all.get(0).getId());
        assertEquals("E2", all.get(1).getId());
        all.clear();
        assertEquals(2, system.getAllEvents().size());
    }

    /** Verifies behavior: update event before date. */
    @Test
    void updateEventBeforeDate() {
        LocalDateTime newDate = FUTURE.plusDays(7);
        Event e = system.updateEvent("E1", "Job Fair", "New desc", "Founders Library", newDate, 10);
        assertSame(e, system.getEvent("E1"));
        assertEquals("Job Fair", e.getName());
        assertEquals("New desc", e.getDescription());
        assertEquals("Founders Library", e.getLocation());
        assertEquals(newDate, e.getDateTime());
        assertEquals(10, e.getCapacity());
        assertEquals("E1", e.getId());
    }

    /** Verifies behavior: update event after date rejected. */
    @Test
    void updateEventAfterDateRejected() {
        Clock later = Clock.fixed(FUTURE.plusHours(1).atZone(ZONE).toInstant(), ZONE);
        EventRegistrationSystem late = new EventRegistrationSystem(later);
        late.createEvent("E1", "n", "d", "l", FUTURE, 5);
        assertThrows(InvalidEventStateException.class,
                () -> late.updateEvent("E1", "x", "d", "l", FUTURE.plusDays(1), 5));
        assertEquals("n", late.getEvent("E1").getName());
    }

    /** Verifies behavior: update event exactly at event time rejected. */
    @Test
    void updateEventExactlyAtEventTimeRejected() {
        Clock atTime = Clock.fixed(FUTURE.atZone(ZONE).toInstant(), ZONE);
        EventRegistrationSystem s = new EventRegistrationSystem(atTime);
        s.createEvent("E1", "n", "d", "l", FUTURE, 5);
        assertThrows(InvalidEventStateException.class, () -> s.updateEvent("E1", "x", "d", "l", FUTURE, 5));
    }

    /** Verifies behavior: update canceled event rejected. */
    @Test
    void updateCanceledEventRejected() {
        system.cancelEvent("E1");
        assertThrows(InvalidEventStateException.class,
                () -> system.updateEvent("E1", "x", "d", "l", FUTURE, 5));
    }

    /** Verifies behavior: update unknown event rejected. */
    @Test
    void updateUnknownEventRejected() {
        assertThrows(EventNotFoundException.class,
                () -> system.updateEvent("zzz", "x", "d", "l", FUTURE, 5));
    }

    /** Verifies behavior: update with invalid values leaves event unchanged. */
    @Test
    void updateWithInvalidValuesLeavesEventUnchanged() {
        assertThrows(InvalidInputException.class, () -> system.updateEvent("E1", "", "d", "l", FUTURE, 5));
        assertThrows(InvalidInputException.class, () -> system.updateEvent("E1", "x", "d", "l", FUTURE, 0));
        assertEquals("Career Fair", system.getEvent("E1").getName());
        assertEquals(2, system.getEvent("E1").getCapacity());
    }

    /** Verifies behavior: update capacity below registrations rejected. */
    @Test
    void updateCapacityBelowRegistrationsRejected() {
        system.register("A1", "E1");
        system.register("A2", "E1");
        assertThrows(InvalidEventStateException.class,
                () -> system.updateEvent("E1", "n", "d", "l", FUTURE, 1));
        Event e = system.updateEvent("E1", "n", "d", "l", FUTURE, 2);
        assertEquals(2, e.getCapacity());
    }

    /** Verifies behavior: close event prevents registration. */
    @Test
    void closeEventPreventsRegistration() {
        system.closeEvent("E1");
        assertEquals(EventStatus.CLOSED, system.getEvent("E1").getStatus());
        assertThrows(EventNotOpenException.class, () -> system.register("A1", "E1"));
        assertEquals(0, system.getActiveRegistrationCount("E1"));
    }

    /** Verifies behavior: close event invalid states. */
    @Test
    void closeEventInvalidStates() {
        system.closeEvent("E1");
        assertThrows(InvalidEventStateException.class, () -> system.closeEvent("E1"));
        system.cancelEvent("E1");
        assertThrows(InvalidEventStateException.class, () -> system.closeEvent("E1"));
        assertThrows(EventNotFoundException.class, () -> system.closeEvent("nope"));
    }

    /** Verifies behavior: cancel event prevents registration. */
    @Test
    void cancelEventPreventsRegistration() {
        system.cancelEvent("E1");
        assertEquals(EventStatus.CANCELED, system.getEvent("E1").getStatus());
        assertThrows(EventNotOpenException.class, () -> system.register("A1", "E1"));
    }

    /** Verifies behavior: cancel closed event allowed but not twice. */
    @Test
    void cancelClosedEventAllowedButNotTwice() {
        system.closeEvent("E1");
        system.cancelEvent("E1");
        assertEquals(EventStatus.CANCELED, system.getEvent("E1").getStatus());
        assertThrows(InvalidEventStateException.class, () -> system.cancelEvent("E1"));
        assertThrows(EventNotFoundException.class, () -> system.cancelEvent("nope"));
    }

    // --------------------------------------------------------- attendees
    /** Verifies behavior: create and retrieve attendee. */
    @Test
    void createAndRetrieveAttendee() {
        Attendee a = system.getAttendee("A1");
        assertEquals("A1", a.getId());
        assertEquals("Ada", a.getFirstName());
        assertEquals("Lovelace", a.getLastName());
        assertEquals("ada@howard.edu", a.getEmail());
    }

    /** Verifies behavior: duplicate attendee id rejected. */
    @Test
    void duplicateAttendeeIdRejected() {
        assertThrows(DuplicateAttendeeException.class,
                () -> system.createAttendee("A1", "Other", "Person", "o@howard.edu"));
        assertEquals("Ada", system.getAttendee("A1").getFirstName());
    }

    /** Verifies behavior: invalid attendee input rejected. */
    @Test
    void invalidAttendeeInputRejected() {
        assertThrows(InvalidInputException.class, () -> system.createAttendee("", "a", "b", "a@b.c"));
        assertThrows(InvalidInputException.class, () -> system.createAttendee(null, "a", "b", "a@b.c"));
        assertThrows(InvalidInputException.class, () -> system.createAttendee("A9", " ", "b", "a@b.c"));
        assertThrows(InvalidInputException.class, () -> system.createAttendee("A9", "a", null, "a@b.c"));
        assertThrows(InvalidInputException.class, () -> system.createAttendee("A9", "a", "b", "not-an-email"));
        assertThrows(InvalidInputException.class, () -> system.createAttendee("A9", "a", "b", null));
        assertThrows(AttendeeNotFoundException.class, () -> system.getAttendee("A9"));
    }

    /** Verifies behavior: get attendee not found. */
    @Test
    void getAttendeeNotFound() {
        assertThrows(AttendeeNotFoundException.class, () -> system.getAttendee("nope"));
        assertThrows(AttendeeNotFoundException.class, () -> system.getAttendee(null));
    }

    // ----------------------------------------------------- registrations
    /** Verifies behavior: register creates active registration. */
    @Test
    void registerCreatesActiveRegistration() {
        Registration r = system.register("A1", "E1");
        assertEquals(RegistrationStatus.ACTIVE, r.getStatus());
        assertTrue(r.isActive());
        assertEquals("A1", r.getAttendee().getId());
        assertEquals("E1", r.getEvent().getId());
        assertEquals(NOW, r.getTimestamp());
        assertSame(r, system.getRegistration(r.getId()));
        assertEquals(1, system.getActiveRegistrationCount("E1"));
    }

    /** Verifies behavior: registration ids are unique. */
    @Test
    void registrationIdsAreUnique() {
        Registration r1 = system.register("A1", "E1");
        Registration r2 = system.register("A2", "E1");
        assertNotEquals(r1.getId(), r2.getId());
    }

    /** Verifies behavior: register unknown attendee or event. */
    @Test
    void registerUnknownAttendeeOrEvent() {
        assertThrows(AttendeeNotFoundException.class, () -> system.register("nope", "E1"));
        assertThrows(EventNotFoundException.class, () -> system.register("A1", "nope"));
        assertThrows(AttendeeNotFoundException.class, () -> system.register(null, "E1"));
        assertEquals(0, system.getActiveRegistrationCount("E1"));
    }

    /** Verifies behavior: duplicate registration rejected. */
    @Test
    void duplicateRegistrationRejected() {
        system.register("A1", "E1");
        assertThrows(DuplicateRegistrationException.class, () -> system.register("A1", "E1"));
        assertEquals(1, system.getActiveRegistrationCount("E1"));
    }

    /** Verifies behavior: capacity never exceeded. */
    @Test
    void capacityNeverExceeded() {
        system.register("A1", "E1");
        system.register("A2", "E1");
        assertThrows(EventFullException.class, () -> system.register("A3", "E1"));
        assertEquals(2, system.getActiveRegistrationCount("E1"));
    }

    /** Verifies behavior: capacity of one boundary. */
    @Test
    void capacityOfOneBoundary() {
        system.createEvent("E2", "Tiny", "d", "l", FUTURE, 1);
        system.register("A1", "E2");
        assertThrows(EventFullException.class, () -> system.register("A2", "E2"));
    }

    /** Verifies behavior: cancel registration frees capacity. */
    @Test
    void cancelRegistrationFreesCapacity() {
        Registration r1 = system.register("A1", "E1");
        system.register("A2", "E1");
        assertThrows(EventFullException.class, () -> system.register("A3", "E1"));
        system.cancelRegistration(r1.getId());
        assertEquals(RegistrationStatus.CANCELED, r1.getStatus());
        assertFalse(r1.isActive());
        assertEquals(1, system.getActiveRegistrationCount("E1"));
        Registration r3 = system.register("A3", "E1");
        assertTrue(r3.isActive());
        assertEquals(2, system.getActiveRegistrationCount("E1"));
    }

    /** Verifies behavior: can re register after cancel. */
    @Test
    void canReRegisterAfterCancel() {
        Registration first = system.register("A1", "E1");
        system.cancelRegistration(first.getId());
        Registration second = system.register("A1", "E1");
        assertNotEquals(first.getId(), second.getId());
        assertTrue(second.isActive());
    }

    /** Verifies behavior: cancel registration errors. */
    @Test
    void cancelRegistrationErrors() {
        Registration r = system.register("A1", "E1");
        system.cancelRegistration(r.getId());
        assertThrows(InvalidRegistrationStateException.class, () -> system.cancelRegistration(r.getId()));
        assertThrows(RegistrationNotFoundException.class, () -> system.cancelRegistration("nope"));
        assertThrows(RegistrationNotFoundException.class, () -> system.getRegistration(null));
    }

    /** Verifies behavior: closed event keeps existing registrations. */
    @Test
    void closedEventKeepsExistingRegistrations() {
        system.register("A1", "E1");
        system.closeEvent("E1");
        assertEquals(1, system.getAttendeesForEvent("E1").size());
        assertThrows(EventNotOpenException.class, () -> system.register("A2", "E1"));
    }

    /** Verifies behavior: canceled event does not alter existing registrations. */
    @Test
    void canceledEventDoesNotAlterExistingRegistrations() {
        Registration r = system.register("A1", "E1");
        system.cancelEvent("E1");
        assertTrue(r.isActive());
    }

    // ------------------------------------------------------------ queries
    /** Verifies behavior: attendees for event lists only active in order. */
    @Test
    void attendeesForEventListsOnlyActiveInOrder() {
        system.createEvent("E2", "Other", "d", "l", FUTURE, 5);
        Registration r1 = system.register("A1", "E1");
        system.register("A2", "E1");
        system.register("A3", "E2");
        List<Attendee> list = system.getAttendeesForEvent("E1");
        assertEquals(2, list.size());
        assertEquals("A1", list.get(0).getId());
        assertEquals("A2", list.get(1).getId());
        system.cancelRegistration(r1.getId());
        list = system.getAttendeesForEvent("E1");
        assertEquals(1, list.size());
        assertEquals("A2", list.get(0).getId());
    }

    /** Verifies behavior: attendees for event empty and unknown. */
    @Test
    void attendeesForEventEmptyAndUnknown() {
        assertTrue(system.getAttendeesForEvent("E1").isEmpty());
        assertThrows(EventNotFoundException.class, () -> system.getAttendeesForEvent("nope"));
    }

    /** Verifies behavior: events for attendee lists only active. */
    @Test
    void eventsForAttendeeListsOnlyActive() {
        system.createEvent("E2", "Gala", "d", "l", FUTURE, 5);
        system.createEvent("E3", "Talk", "d", "l", FUTURE, 5);
        system.register("A1", "E1");
        Registration r2 = system.register("A1", "E2");
        system.register("A2", "E3");
        system.cancelRegistration(r2.getId());
        List<Event> events = system.getEventsForAttendee("A1");
        assertEquals(1, events.size());
        assertEquals("E1", events.get(0).getId());
    }

    /** Verifies behavior: events for attendee empty and unknown. */
    @Test
    void eventsForAttendeeEmptyAndUnknown() {
        assertTrue(system.getEventsForAttendee("A1").isEmpty());
        assertThrows(AttendeeNotFoundException.class, () -> system.getEventsForAttendee("nope"));
    }

    /** Verifies behavior: active count unknown event. */
    @Test
    void activeCountUnknownEvent() {
        assertThrows(EventNotFoundException.class, () -> system.getActiveRegistrationCount("nope"));
    }

    /** Verifies behavior: null clock rejected. */
    @Test
    void nullClockRejected() {
        assertThrows(InvalidInputException.class, () -> new EventRegistrationSystem(null));
    }

    /** Verifies behavior: default constructor works. */
    @Test
    void defaultConstructorWorks() {
        EventRegistrationSystem s = new EventRegistrationSystem();
        s.createEvent("X", "n", "d", "l", LocalDateTime.now().plusDays(1), 1);
        s.createAttendee("Y", "a", "b", "a@b.c");
        assertEquals(RegistrationStatus.ACTIVE, s.register("Y", "X").getStatus());
    }

    /** Verifies behavior: exceptions share common base type. */
    @Test
    void exceptionsShareCommonBaseType() {
        assertThrows(EventRegistrationException.class, () -> system.getEvent("nope"));
        assertThrows(EventRegistrationException.class, () -> system.register("A1", "nope"));
    }

    /** Verifies behavior: to string methods contain ids. */
    @Test
    void toStringMethodsContainIds() {
        Registration r = system.register("A1", "E1");
        assertTrue(system.getEvent("E1").toString().contains("E1"));
        assertTrue(system.getAttendee("A1").toString().contains("Ada"));
        assertTrue(r.toString().contains("A1"));
    }

    /** Verifies behavior: registration requires non null arguments. */
    @Test
    void registrationRequiresNonNullArguments() {
        Attendee a = system.getAttendee("A1");
        Event e = system.getEvent("E1");
        assertThrows(InvalidInputException.class, () -> new Registration("", a, e, NOW));
        assertThrows(InvalidInputException.class, () -> new Registration("R", null, e, NOW));
        assertThrows(InvalidInputException.class, () -> new Registration("R", a, null, NOW));
        assertThrows(InvalidInputException.class, () -> new Registration("R", a, e, null));
    }
}
