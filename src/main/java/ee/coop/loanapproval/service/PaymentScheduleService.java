package ee.coop.loanapproval.service;

import ee.coop.loanapproval.model.LoanApplication;
import ee.coop.loanapproval.model.PaymentScheduleInstallment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentScheduleService {

    private static final int MONEY_SCALE = 2;
    private static final MathContext MATH_CONTEXT = new MathContext(16, RoundingMode.HALF_UP);

    public List<PaymentScheduleInstallment> generateSchedule(LoanApplication application) {
        List<PaymentScheduleInstallment> installments = new ArrayList<>();

        BigDecimal loanAmount = application.getLoanAmount();
        int months = application.getLoanPeriodMonths();

        BigDecimal annualInterestRate = application.getBaseInterestRate()
                .add(application.getInterestMargin());

        BigDecimal monthlyInterestRate = annualInterestRate
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        BigDecimal monthlyPayment = calculateMonthlyPayment(loanAmount, monthlyInterestRate, months);
        BigDecimal remainingBalance = loanAmount;

        LocalDate firstPaymentDate = LocalDate.now();

        for (int i = 1; i <= months; i++) {
            BigDecimal interestPart = remainingBalance
                    .multiply(monthlyInterestRate, MATH_CONTEXT)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            BigDecimal principalPart = monthlyPayment
                    .subtract(interestPart)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            if (i == months) {
                principalPart = remainingBalance.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
                monthlyPayment = principalPart.add(interestPart).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            }

            remainingBalance = remainingBalance
                    .subtract(principalPart)
                    .max(BigDecimal.ZERO)
                    .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            PaymentScheduleInstallment installment = new PaymentScheduleInstallment();
            installment.setLoanApplication(application);
            installment.setInstallmentNumber(i);
            installment.setDueDate(firstPaymentDate.plusMonths(i - 1));
            installment.setTotalPayment(monthlyPayment.setScale(MONEY_SCALE, RoundingMode.HALF_UP));
            installment.setPrincipalPart(principalPart);
            installment.setInterestPart(interestPart);
            installment.setRemainingBalance(remainingBalance);

            installments.add(installment);
        }

        return installments;
    }

    private BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal monthlyRate, int months) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(months), MONEY_SCALE, RoundingMode.HALF_UP);
        }

        double r = monthlyRate.doubleValue();
        double p = principal.doubleValue();
        double numerator = p * r;
        double denominator = 1 - Math.pow(1 + r, -months);
        double payment = numerator / denominator;

        return BigDecimal.valueOf(payment).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}