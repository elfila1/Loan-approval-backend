package ee.coop.loanapproval.service;

import ee.coop.loanapproval.model.LoanApplication;
import ee.coop.loanapproval.model.PaymentScheduleInstallment;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PaymentScheduleServiceTest {

    private final PaymentScheduleService service = new PaymentScheduleService();

    @Test
    void generateSchedule_shouldCreateCorrectNumberOfInstallments() {
        LoanApplication application = buildApplication(
                12,
                "1.50",
                "2.00",
                "10000.00"
        );

        List<PaymentScheduleInstallment> schedule = service.generateSchedule(application);

        assertEquals(12, schedule.size());
    }

    @Test
    void generateSchedule_shouldSetFirstDueDateToToday() {
        LoanApplication application = buildApplication(
                12,
                "1.50",
                "2.00",
                "10000.00"
        );

        List<PaymentScheduleInstallment> schedule = service.generateSchedule(application);

        assertFalse(schedule.isEmpty());
        assertEquals(LocalDate.now(), schedule.get(0).getDueDate());
    }

    @Test
    void generateSchedule_shouldIncreaseDueDatesByOneMonth() {
        LoanApplication application = buildApplication(
                3,
                "1.50",
                "2.00",
                "10000.00"
        );

        List<PaymentScheduleInstallment> schedule = service.generateSchedule(application);

        assertEquals(LocalDate.now(), schedule.get(0).getDueDate());
        assertEquals(LocalDate.now().plusMonths(1), schedule.get(1).getDueDate());
        assertEquals(LocalDate.now().plusMonths(2), schedule.get(2).getDueDate());
    }

    @Test
    void generateSchedule_shouldEndWithZeroRemainingBalance() {
        LoanApplication application = buildApplication(
                12,
                "1.50",
                "2.00",
                "10000.00"
        );

        List<PaymentScheduleInstallment> schedule = service.generateSchedule(application);

        PaymentScheduleInstallment last = schedule.get(schedule.size() - 1);
        assertEquals(new BigDecimal("0.00"), last.getRemainingBalance());
    }

    @Test
    void generateSchedule_shouldHaveConsistentPaymentBreakdown() {
        LoanApplication application = buildApplication(
                12,
                "1.50",
                "2.00",
                "10000.00"
        );

        List<PaymentScheduleInstallment> schedule = service.generateSchedule(application);

        for (PaymentScheduleInstallment installment : schedule) {
            BigDecimal expectedTotal = installment.getPrincipalPart().add(installment.getInterestPart());
            assertEquals(0, expectedTotal.compareTo(installment.getTotalPayment()));
        }
    }

    @Test
    void generateSchedule_shouldHandleZeroInterest() {
        LoanApplication application = buildApplication(
                12,
                "0.00",
                "0.00",
                "12000.00"
        );

        List<PaymentScheduleInstallment> schedule = service.generateSchedule(application);

        assertEquals(12, schedule.size());
        assertEquals(new BigDecimal("0.00"), schedule.get(schedule.size() - 1).getRemainingBalance());
    }

    private LoanApplication buildApplication(
            int months,
            String interestMargin,
            String baseInterestRate,
            String loanAmount
    ) {
        LoanApplication application = new LoanApplication();
        application.setLoanPeriodMonths(months);
        application.setInterestMargin(new BigDecimal(interestMargin));
        application.setBaseInterestRate(new BigDecimal(baseInterestRate));
        application.setLoanAmount(new BigDecimal(loanAmount));
        return application;
    }
}