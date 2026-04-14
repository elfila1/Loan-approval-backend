package ee.coop.loanapproval.dto;

import ee.coop.loanapproval.model.LoanStatus;
import ee.coop.loanapproval.model.RejectionReason;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class LoanApplicationDetailResponse {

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

    private List<PaymentScheduleItemResponse> schedule;

    public LoanApplicationDetailResponse(
            UUID id,
            String firstName,
            String lastName,
            String personalCode,
            int loanPeriodMonths,
            BigDecimal interestMargin,
            BigDecimal baseInterestRate,
            BigDecimal loanAmount,
            LoanStatus status,
            RejectionReason rejectionReason,
            List<PaymentScheduleItemResponse> schedule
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
        this.schedule = schedule;
    }

    public UUID getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPersonalCode() {
        return personalCode;
    }

    public int getLoanPeriodMonths() {
        return loanPeriodMonths;
    }

    public BigDecimal getInterestMargin() {
        return interestMargin;
    }

    public BigDecimal getBaseInterestRate() {
        return baseInterestRate;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public RejectionReason getRejectionReason() {
        return rejectionReason;
    }

    public List<PaymentScheduleItemResponse> getSchedule() {
        return schedule;
    }
}