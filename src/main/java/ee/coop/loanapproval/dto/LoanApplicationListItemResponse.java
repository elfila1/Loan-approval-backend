package ee.coop.loanapproval.dto;

import ee.coop.loanapproval.model.LoanStatus;
import ee.coop.loanapproval.model.RejectionReason;

import java.math.BigDecimal;
import java.util.UUID;

public class LoanApplicationListItemResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private String personalCode;
    private int loanPeriodMonths;
    private BigDecimal interestMargin;
    private BigDecimal baseInterestRate;
    private BigDecimal loanAmount;
    private LoanStatus status;
    private RejectionReason rejectionReason;

    public LoanApplicationListItemResponse() {
    }

    public LoanApplicationListItemResponse(
            UUID id,
            String firstName,
            String lastName,
            String personalCode,
            int loanPeriodMonths,
            BigDecimal interestMargin,
            BigDecimal baseInterestRate,
            BigDecimal loanAmount,
            LoanStatus status,
            RejectionReason rejectionReason
    ) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.personalCode = personalCode;
        this.loanPeriodMonths = loanPeriodMonths;
        this.interestMargin = interestMargin;
        this.baseInterestRate = baseInterestRate;
        this.loanAmount = loanAmount;
        this.status = status;
        this.rejectionReason = rejectionReason;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPersonalCode() {
        return personalCode;
    }

    public void setPersonalCode(String personalCode) {
        this.personalCode = personalCode;
    }

    public int getLoanPeriodMonths() {
        return loanPeriodMonths;
    }

    public void setLoanPeriodMonths(int loanPeriodMonths) {
        this.loanPeriodMonths = loanPeriodMonths;
    }

    public BigDecimal getInterestMargin() {
        return interestMargin;
    }

    public void setInterestMargin(BigDecimal interestMargin) {
        this.interestMargin = interestMargin;
    }

    public BigDecimal getBaseInterestRate() {
        return baseInterestRate;
    }

    public void setBaseInterestRate(BigDecimal baseInterestRate) {
        this.baseInterestRate = baseInterestRate;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount) {
        this.loanAmount = loanAmount;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public RejectionReason getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(RejectionReason rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}