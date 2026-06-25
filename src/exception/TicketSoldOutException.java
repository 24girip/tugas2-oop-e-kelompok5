package exception;

import java.lang.RuntimeException;

//Author : Prananda

public class TicketSoldOutException extends RuntimeException{
    public TicketSoldOutException(String message) {
        super(message);
    }
}