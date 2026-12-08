package backend;

/**
 * Thrown by the hitbox math when lines don't intersect. This is thrown and caught many times per frame during
 * collision checks, so it skips capturing a stack trace (by far the most expensive part of creating an exception).
 */
public class NoIntersectionException extends Exception {
    public NoIntersectionException(String message) {
        super(message, null, false, false);
    }
}
