package exception;

import java.lang.RuntimeException;

public class RefundNotAllowedException extends RuntimeException{
    public RefundNotAllowedException(String message) {
        super(message);
    }
}