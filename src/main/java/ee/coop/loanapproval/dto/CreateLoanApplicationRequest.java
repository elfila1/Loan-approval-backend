package ee.coop.loanapproval.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CreateLoanApplicationRequest {

    @NotBlank(message = "firstName must not be blank")
    @Size(max = 32, message = "firstName must be at most 32 characters")
    private String firstName;

    @NotBlank(message = "lastName must not be blank")
    @Size(max = 32, message = "lastName must be at most 32 characters")
    private String lastName;

    @NotBlank(message = "personalCode must not be blank")
    @Size(min = 11, max = 11, message = "personalCode must be exactly 11 characters")
    @Pattern(regexp = "\\d{11}", message = "personalCode must contain exactly 11 digits")
    private String personalCode;

    @Min(value = 6, message = "loanPeriodMonths must be at least 6")
    @Max(value = 360, message = "loanPeriodMonths must be at most 360")
    private int loanPeriodMonths;

    @NotNull(message = "interestMargin must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "interestMargin must be greater than or equal to 0")
    private BigDecimal interestMargin;

    @NotNull(message = "baseInterestRate must not be null")
    @DecimalMin(value = "0.0", inclusive = true, message = "baseInterestRate must be greater than or equal to 0")
    private BigDecimal baseInterestRate;

    @NotNull(message = "loanAmount must not be null")
    @DecimalMin(value = "5000.0", inclusive = true, message = "loanAmount must be at least 5000")
    private BigDecimal loanAmount;

    public CreateLoanApplicationRequest() {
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
}