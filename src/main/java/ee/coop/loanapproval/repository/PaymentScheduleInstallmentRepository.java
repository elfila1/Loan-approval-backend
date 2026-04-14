package ee.coop.loanapproval.repository;

import ee.coop.loanapproval.model.PaymentScheduleInstallment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;
import ee.coop.loanapproval.model.LoanApplication;

public interface PaymentScheduleInstallmentRepository extends JpaRepository<PaymentScheduleInstallment, UUID> {
    List<PaymentScheduleInstallment> findByLoanApplicationOrderByInstallmentNumberAsc(LoanApplication loanApplication);
}