package org.howard.edu.lsp.project;

/**
 * An individual eligible to participate in university events. Immutable.
 */
public final class Attendee {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final String email;

    /**
     * Creates an attendee.
     *
     * @param id        unique attendee identifier
     * @param firstName first name
     * @param lastName  last name
     * @param email     email address (must contain '@')
     * @throws InvalidInputException if any value is null/blank or the email is malformed
     */
    public Attendee(String id, String firstName, String lastName, String email) {
        this.id = Validation.requireText(id, "Attendee id");
        this.firstName = Validation.requireText(firstName, "First name");
        this.lastName = Validation.requireText(lastName, "Last name");
        this.email = Validation.requireText(email, "Email");
        if (!email.contains("@")) {
            throw new InvalidInputException("Email address is not valid: " + email);
        }
    }

    /** @return the unique attendee identifier */
    public String getId() { return id; }

    /** @return the first name */
    public String getFirstName() { return firstName; }

    /** @return the last name */
    public String getLastName() { return lastName; }

    /** @return the email address */
    public String getEmail() { return email; }

    /** @return a readable description of this attendee */
    @Override
    public String toString() {
        return "Attendee[" + id + ", " + firstName + " " + lastName + ", " + email + "]";
    }
}
