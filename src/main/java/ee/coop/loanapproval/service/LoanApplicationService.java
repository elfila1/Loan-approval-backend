package ee.coop.loanapproval.service;

import ee.coop.loanapproval.dto.CreateLoanApplicationRequest;
import ee.coop.loanapproval.dto.LoanApplicationDetailResponse;
import ee.coop.loanapproval.dto.LoanApplicationListItemResponse;
import ee.coop.loanapproval.dto.LoanApplicationResponse;
import ee.coop.loanapproval.dto.PaymentScheduleItemResponse;
import ee.coop.loanapproval.exception.DuplicateActiveApplicationException;
import ee.coop.loanapproval.exception.InvalidLoanStateException;
import ee.coop.loanapproval.exception.LoanApplicationNotFoundException;
import ee.coop.loanapproval.model.LoanApplication;
import ee.coop.loanapproval.model.LoanStatus;
import ee.coop.loanapproval.model.PaymentScheduleInstallment;
import ee.coop.loanapproval.model.RejectionReason;
import ee.coop.loanapproval.repository.LoanApplicationRepository;
import ee.coop.loanapproval.repository.PaymentScheduleInstallmentRepository;
import ee.coop.loanapproval.util.EstonianPersonalCodeUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LoanApplicationService {

    @Value("${loan.max-age}")
    private int maxAge;

    private final LoanApplicationRepository repository;
    private final PaymentScheduleService paymentScheduleService;
    private final PaymentScheduleInstallmentRepository installmentRepository;

    public LoanApplicationService(
            LoanApplicationRepository repository,
            PaymentScheduleService paymentScheduleService,
            PaymentScheduleInstallmentRepository installmentRepository
    ) {
        this.repository = repository;
        this.paymentScheduleService = paymentScheduleService;
        this.installmentRepository = installmentRepository;
    }

    @Transactional
    public LoanApplicationResponse createApplication(CreateLoanApplicationRequest request) {
        if (!EstonianPersonalCodeUtil.isValid(request.getPersonalCode())) {
            throw new IllegalArgumentException("Invalid personal code");
        }

        int age = EstonianPersonalCodeUtil.calculateAge(request.getPersonalCode());

        if (repository.existsByPersonalCodeAndStatus(request.getPersonalCode(), LoanStatus.IN_REVIEW)) {
            throw new DuplicateActiveApplicationException();
        }

        LoanApplication entity = new LoanApplication();
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setPersonalCode(request.getPersonalCode());
        entity.setLoanPeriodMonths(request.getLoanPeriodMonths());
        entity.setInterestMargin(request.getInterestMargin());
        entity.setBaseInterestRate(request.getBaseInterestRate());
        entity.setLoanAmount(request.getLoanAmount());

        if (age > maxAge) {
            entity.setStatus(LoanStatus.REJECTED);
            entity.setRejectionReason(RejectionReason.CUSTOMER_TOO_OLD);
            repository.save(entity);

            return new LoanApplicationResponse("Application rejected");
        }

        entity.setStatus(LoanStatus.IN_REVIEW);
        entity.setRejectionReason(null);
        repository.save(entity);

        List<PaymentScheduleInstallment> installments = paymentScheduleService.generateSchedule(entity);
        installmentRepository.saveAll(installments);

        return new LoanApplicationResponse("Loan application saved and payment schedule generated");
    }

    public List<LoanApplicationListItemResponse> getAllApplications() {
        return repository.findAll()
                .stream()
                .map(application -> new LoanApplicationListItemResponse(
                        application.getId(),
                        application.getFirstName(),
                        application.getLastName(),
                        application.getPersonalCode(),
                        application.getLoanPeriodMonths(),
                        application.getInterestMargin(),
                        application.getBaseInterestRate(),
                        application.getLoanAmount(),
                        application.getStatus(),
                        application.getRejectionReason()
                ))
                .toList();
    }

    public LoanApplicationDetailResponse getApplication(UUID id) {
        LoanApplication application = repository.findById(id)
                .orElseThrow(LoanApplicationNotFoundException::new);

        List<PaymentScheduleInstallment> installments =
                installmentRepository.findByLoanApplicationOrderByInstallmentNumberAsc(application);

        List<PaymentScheduleItemResponse> schedule = installments.stream()
                .map(i -> new PaymentScheduleItemResponse(
                        i.getInstallmentNumber(),
                        i.getDueDate(),
                        i.getTotalPayment(),
                        i.getPrincipalPart(),
                        i.getInterestPart(),
                        i.getRemainingBalance()
                ))
                .toList();

        return new LoanApplicationDetailResponse(
                application.getId(),
                application.getFirstName(),
                application.getLastName(),
                application.getPersonalCode(),
                application.getLoanPeriodMonths(),
                application.getInterestMargin(),
                application.getBaseInterestRate(),
                application.getLoanAmount(),
                application.getStatus(),
                application.getRejectionReason(),
                schedule
        );
    }

    @Transactional
    public LoanApplicationResponse approveApplication(UUID id) {
        LoanApplication application = repository.findById(id)
                .orElseThrow(LoanApplicationNotFoundException::new);

        if (application.getStatus() != LoanStatus.IN_REVIEW) {
            throw new InvalidLoanStateException("Only IN_REVIEW applications can be approved");
        }

        application.setStatus(LoanStatus.APPROVED);
        application.setRejectionReason(null);
        repository.save(application);

        return new LoanApplicationResponse("Application approved");
    }

    @Transactional
    public LoanApplicationResponse rejectApplication(UUID id, RejectionReason reason) {
        LoanApplication application = repository.findById(id)
                .orElseThrow(LoanApplicationNotFoundException::new);

        if (reason == null) {
            throw new IllegalArgumentException("Reject reason is required");
        }

        if (application.getStatus() != LoanStatus.IN_REVIEW) {
            throw new InvalidLoanStateException("Only IN_REVIEW applications can be rejected");
        }

        application.setStatus(LoanStatus.REJECTED);
        application.setRejectionReason(reason);
        repository.save(application);

        return new LoanApplicationResponse("Application rejected");
    }
}