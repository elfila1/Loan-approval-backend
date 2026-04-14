package ee.coop.loanapproval.dto;

public class LoanApplicationResponse {

    private String message;

    public LoanApplicationResponse() {
    }

    public LoanApplicationResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}