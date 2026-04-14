package ee.coop.loanapproval.exception;

public class DuplicateActiveApplicationException extends RuntimeException {
    public DuplicateActiveApplicationException() {
        super("The customer already has an active request.");
    }
}