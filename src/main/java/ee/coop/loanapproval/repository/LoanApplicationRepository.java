package ee.coop.loanapproval.repository;

import ee.coop.loanapproval.model.LoanApplication;
import ee.coop.loanapproval.model.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {

    boolean existsByPersonalCodeAndStatus(String personalCode, LoanStatus status);
}