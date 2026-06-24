package exception;

public class RefundNotAllowedException extends ResourceNotFoundException{
    public RefundNotAllowedException(String message) {
        super(message);
    }
}