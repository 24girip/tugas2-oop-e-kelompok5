package exception;

import java.lang.RuntimeException;
// TO - DO: implementasi class

public class RefundNotAllowedException extends RuntimeException{
    public RefundNotAllowedException(String message) {
        super(message);
    }
}