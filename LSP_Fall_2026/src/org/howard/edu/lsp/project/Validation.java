package org.howard.edu.lsp.project;

/**
 * Small package-private helper for argument validation.
 */
final class Validation {

    /** Utility class; not instantiable. */
    private Validation() { }

    /**
     * Requires a non-null, non-blank string.
     *
     * @param value the value to check
     * @param label name used in the error message
     * @return the value, unchanged
     * @throws InvalidInputException if the value is null or blank
     */
    static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(label + " must not be null or blank");
        }
        return value;
    }

    /**
     * Requires a non-null object.
     *
     * @param <T> the value type
     * @param value the value to check
     * @param label name used in the error message
     * @return the value, unchanged
     * @throws InvalidInputException if the value is null
     */
    static <T> T requireNonNull(T value, String label) {
        if (value == null) {
            throw new InvalidInputException(label + " must not be null");
        }
        return value;
    }

    /**
     * Requires a capacity of at least one.
     *
     * @param capacity the capacity to check
     * @throws InvalidInputException if capacity is less than one
     */
    static void requireValidCapacity(int capacity) {
        if (capacity < 1) {
            throw new InvalidInputException("Capacity must be at least 1 but was " + capacity);
        }
    }
}
