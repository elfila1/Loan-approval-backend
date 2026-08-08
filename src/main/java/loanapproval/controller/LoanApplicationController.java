package loanapproval.controller;
import loanapproval.dto.CreateLoanApplicationRequest;
import loanapproval.dto.LoanApplicationDetailResponse;
import loanapproval.dto.LoanApplicationResponse;
import loanapproval.service.LoanApplicationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import loanapproval.dto.LoanApplicationListItemResponse;
import java.util.List;
import java.util.UUID;
import loanapproval.dto.RejectLoanApplicationRequest;

@RestController
@RequestMapping("/api/loan-applications")
public class LoanApplicationController {

    private final LoanApplicationService loanApplicationService;

    public LoanApplicationController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @PostMapping
    public LoanApplicationResponse createLoanApplication(@Valid @RequestBody CreateLoanApplicationRequest request) {
        return loanApplicationService.createApplication(request);
    }
    
    @GetMapping
    public List<LoanApplicationListItemResponse> getAllLoanApplications() {
        return loanApplicationService.getAllApplications();
    }
    @GetMapping("/{id}")
    public LoanApplicationDetailResponse getApplication(@PathVariable UUID id) {
        return loanApplicationService.getApplication(id);
    }

    @PostMapping("/{id}/approve")
    public LoanApplicationResponse approveApplication(@PathVariable UUID id) {
        return loanApplicationService.approveApplication(id);
    }

    @PostMapping("/{id}/reject")
    public LoanApplicationResponse rejectApplication(
            @PathVariable UUID id,
            @Valid @RequestBody RejectLoanApplicationRequest request) {
        return loanApplicationService.rejectApplication(id, request.getReason());
    }
}