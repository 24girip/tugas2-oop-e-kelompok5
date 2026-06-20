package exception;

import java.lang.RuntimeException;

// TO - DO: implementasi class

public class TicketSoldOutException extends RuntimeException{
    public TicketSoldOutException(String message) {
        super(message);
    }
}