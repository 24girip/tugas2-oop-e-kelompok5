package exception;

import java.lang.RuntimeException;

public class TicketSoldOutException extends RuntimeException{
    public TicketSoldOutException(String message) {
        super(message);
    }
}