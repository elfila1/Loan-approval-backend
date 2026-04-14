package ee.coop.loanapproval.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentScheduleItemResponse {

    private int installmentNumber;
    private LocalDate dueDate;
    private BigDecimal totalPayment;
    private BigDecimal principalPart;
    private BigDecimal interestPart;
    private BigDecimal remainingBalance;

    public PaymentScheduleItemResponse() {
    }

    public PaymentScheduleItemResponse(
            int installmentNumber,
            LocalDate dueDate,
            BigDecimal totalPayment,
            BigDecimal principalPart,
            BigDecimal interestPart,
            BigDecimal remainingBalance
    ) {
        this.installmentNumber = installmentNumber;
        this.dueDate = dueDate;
        this.totalPayment = totalPayment;
        this.principalPart = principalPart;
        this.interestPart = interestPart;
        this.remainingBalance = remainingBalance;
    }

    public int getInstallmentNumber() {
        return installmentNumber;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public BigDecimal getTotalPayment() {
        return totalPayment;
    }

    public BigDecimal getPrincipalPart() {
        return principalPart;
    }

    public BigDecimal getInterestPart() {
        return interestPart;
    }

    public BigDecimal getRemainingBalance() {
        return remainingBalance;
    }
}