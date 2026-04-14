package ee.coop.loanapproval.exception;

public class LoanApplicationNotFoundException extends RuntimeException {
    public LoanApplicationNotFoundException() {
        super("Loan application not found");
    }
}