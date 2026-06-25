package exception;

import java.lang.RuntimeException;

//Author : Prananda

public class RefundNotAllowedException extends RuntimeException{
    public RefundNotAllowedException(String message) {
        super(message);
    }
}