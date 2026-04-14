package ee.coop.loanapproval.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstonianPersonalCodeUtilTest {

    @Test
    void isValid_shouldReturnTrue_forValidPersonalCode() {
        assertTrue(EstonianPersonalCodeUtil.isValid("60101100129"));
    }

    @Test
    void isValid_shouldReturnFalse_forTooShortPersonalCode() {
        assertFalse(EstonianPersonalCodeUtil.isValid("12345"));
    }

    @Test
    void isValid_shouldReturnFalse_forNonNumericPersonalCode() {
        assertFalse(EstonianPersonalCodeUtil.isValid("6041117ABCD"));
    }

    @Test
    void isValid_shouldReturnFalse_forInvalidChecksum() {
        assertFalse(EstonianPersonalCodeUtil.isValid("60411170812"));
    }

    @Test
    void isValid_shouldReturnFalse_forInvalidDate() {
        assertFalse(EstonianPersonalCodeUtil.isValid("39913990000"));
    }

    @Test
    void isValid_shouldReturnFalse_forFutureBirthDate() {
        assertFalse(EstonianPersonalCodeUtil.isValid("62612319999"));
    }
}