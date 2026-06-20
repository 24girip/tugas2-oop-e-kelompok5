package exception;

import java.lang.RuntimeException;
// TO - DO: implementasi class

public class EventNotFoundException extends RuntimeException {
    public EventNotFoundException(String message) {
        super(message);
    }
}