package ee.coop.loanapproval.service;

import ee.coop.loanapproval.dto.CreateLoanApplicationRequest;
import ee.coop.loanapproval.dto.LoanApplicationDetailResponse;
import ee.coop.loanapproval.dto.LoanApplicationResponse;
import ee.coop.loanapproval.exception.DuplicateActiveApplicationException;
import ee.coop.loanapproval.exception.LoanApplicationNotFoundException;
import ee.coop.loanapproval.model.LoanApplication;
import ee.coop.loanapproval.model.LoanStatus;
import ee.coop.loanapproval.model.PaymentScheduleInstallment;
import ee.coop.loanapproval.model.RejectionReason;
import ee.coop.loanapproval.repository.LoanApplicationRepository;
import ee.coop.loanapproval.repository.PaymentScheduleInstallmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanApplicationServiceTest {

    @Mock
    private LoanApplicationRepository repository;

    @Mock
    private PaymentScheduleService paymentScheduleService;

    @Mock
    private PaymentScheduleInstallmentRepository installmentRepository;

    @InjectMocks
    private LoanApplicationService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "maxAge", 70);
    }

    @Test
    void createApplication_shouldCreateInReviewApplicationAndGenerateSchedule_whenRequestIsValid() {
        CreateLoanApplicationRequest request = buildRequest("60101100129");

        when(repository.existsByPersonalCodeAndStatus(request.getPersonalCode(), LoanStatus.IN_REVIEW))
                .thenReturn(false);

        when(repository.save(any(LoanApplication.class)))
                .thenAnswer(invocation -> {
                    LoanApplication saved = invocation.getArgument(0);
                    if (saved.getId() == null) {
                        saved.setId(UUID.randomUUID());
                    }
                    return saved;
                });

        when(paymentScheduleService.generateSchedule(any(LoanApplication.class)))
                .thenReturn(List.of(buildInstallment(1)));

        LoanApplicationResponse response = service.createApplication(request);

        assertEquals("Loan application saved and payment schedule generated", response.getMessage());

        ArgumentCaptor<LoanApplication> captor = ArgumentCaptor.forClass(LoanApplication.class);
        verify(repository).save(captor.capture());

        LoanApplication saved = captor.getValue();
        assertEquals("Mari", saved.getFirstName());
        assertEquals("Maasikas", saved.getLastName());
        assertEquals("60101100129", saved.getPersonalCode());
        assertEquals(LoanStatus.IN_REVIEW, saved.getStatus());

        verify(paymentScheduleService).generateSchedule(any());
        verify(installmentRepository).saveAll(any());
    }

    @Test
    void createApplication_shouldThrow_whenInvalidPersonalCode() {
        CreateLoanApplicationRequest request = buildRequest("123");

        assertThrows(IllegalArgumentException.class, () -> service.createApplication(request));

        verify(repository, never()).save(any());
    }

    @Test
    void createApplication_shouldThrow_whenDuplicate() {
        CreateLoanApplicationRequest request = buildRequest("60101100129");

        when(repository.existsByPersonalCodeAndStatus(any(), any())).thenReturn(true);

        assertThrows(DuplicateActiveApplicationException.class, () -> service.createApplication(request));

        verify(repository, never()).save(any());
    }

    @Test
    void createApplication_shouldReject_whenTooOld() {
        CreateLoanApplicationRequest request = buildRequest("33111110110");

        when(repository.existsByPersonalCodeAndStatus(any(), any())).thenReturn(false);
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        LoanApplicationResponse response = service.createApplication(request);

        assertEquals("Application rejected", response.getMessage());
    }

    @Test
    void approve_shouldWork() {
        UUID id = UUID.randomUUID();
        LoanApplication app = new LoanApplication();
        app.setId(id);
        app.setStatus(LoanStatus.IN_REVIEW);

        when(repository.findById(id)).thenReturn(Optional.of(app));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        LoanApplicationResponse response = service.approveApplication(id);

        assertEquals("Application approved", response.getMessage());
        assertEquals(LoanStatus.APPROVED, app.getStatus());
    }

    @Test
    void reject_shouldWork() {
        UUID id = UUID.randomUUID();
        LoanApplication app = new LoanApplication();
        app.setId(id);
        app.setStatus(LoanStatus.IN_REVIEW);

        when(repository.findById(id)).thenReturn(Optional.of(app));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        LoanApplicationResponse response = service.rejectApplication(id, RejectionReason.MANUALLY_REJECTED);

        assertEquals("Application rejected", response.getMessage());
        assertEquals(LoanStatus.REJECTED, app.getStatus());
    }

    @Test
    void reject_shouldFail_whenReasonNull() {
        UUID id = UUID.randomUUID();
        LoanApplication app = new LoanApplication();
        app.setId(id);
        app.setStatus(LoanStatus.IN_REVIEW);

        when(repository.findById(id)).thenReturn(Optional.of(app));

        assertThrows(IllegalArgumentException.class, () -> service.rejectApplication(id, null));
    }

    @Test
    void getApplication_shouldReturnData() {
        UUID id = UUID.randomUUID();

        LoanApplication app = new LoanApplication();
        app.setId(id);
        app.setFirstName("Mari");
        app.setLastName("Maasikas");
        app.setPersonalCode("60101100129");
        app.setLoanPeriodMonths(12);
        app.setInterestMargin(new BigDecimal("1.50"));
        app.setBaseInterestRate(new BigDecimal("2.00"));
        app.setLoanAmount(new BigDecimal("10000.00"));
        app.setStatus(LoanStatus.IN_REVIEW);

        when(repository.findById(id)).thenReturn(Optional.of(app));
        when(installmentRepository.findByLoanApplicationOrderByInstallmentNumberAsc(app))
                .thenReturn(List.of(buildInstallment(1), buildInstallment(2)));

        LoanApplicationDetailResponse response = service.getApplication(id);

        assertEquals(id, response.getId());
        assertEquals(2, response.getSchedule().size());
    }

    @Test
    void getApplication_shouldThrow_whenNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(LoanApplicationNotFoundException.class, () -> service.getApplication(id));
    }

    private CreateLoanApplicationRequest buildRequest(String personalCode) {
        CreateLoanApplicationRequest r = new CreateLoanApplicationRequest();
        r.setFirstName("Mari");
        r.setLastName("Maasikas");
        r.setPersonalCode(personalCode);
        r.setLoanPeriodMonths(12);
        r.setInterestMargin(new BigDecimal("1.50"));
        r.setBaseInterestRate(new BigDecimal("2.00"));
        r.setLoanAmount(new BigDecimal("10000.00"));
        return r;
    }

    private PaymentScheduleInstallment buildInstallment(int n) {
        PaymentScheduleInstallment i = new PaymentScheduleInstallment();
        i.setInstallmentNumber(n);
        i.setDueDate(LocalDate.now().plusMonths(n - 1));
        i.setTotalPayment(new BigDecimal("849.22"));
        i.setPrincipalPart(new BigDecimal("820.05"));
        i.setInterestPart(new BigDecimal("29.17"));
        i.setRemainingBalance(new BigDecimal("9179.95"));
        return i;
    }
}