package ee.coop.loanapproval.util;

import java.time.LocalDate;
import java.time.Period;

public class EstonianPersonalCodeUtil {

    public static boolean isValid(String code) {
        if (code == null || !code.matches("\\d{11}")) {
            return false;
        }

        int firstDigit = Character.getNumericValue(code.charAt(0));
        if (firstDigit < 1 || firstDigit > 8) {
            return false;
        }

        int century;
        if (firstDigit <= 2) century = 1800;
        else if (firstDigit <= 4) century = 1900;
        else if (firstDigit <= 6) century = 2000;
        else century = 2100;

        int year = Integer.parseInt(code.substring(1, 3));
        int month = Integer.parseInt(code.substring(3, 5));
        int day = Integer.parseInt(code.substring(5, 7));

        LocalDate birthDate;
        try {
            birthDate = LocalDate.of(century + year, month, day);
        } catch (Exception e) {
            return false;
        }

        if (birthDate.isAfter(LocalDate.now())) {
            return false;
        }

        int[] weights1 = {1,2,3,4,5,6,7,8,9,1};
        int[] weights2 = {3,4,5,6,7,8,9,1,2,3};

        int sum = 0;
        for (int i = 0; i < 10; i++) {
            sum += Character.getNumericValue(code.charAt(i)) * weights1[i];
        }

        int remainder = sum % 11;

        if (remainder == 10) {
            sum = 0;
            for (int i = 0; i < 10; i++) {
                sum += Character.getNumericValue(code.charAt(i)) * weights2[i];
            }
            remainder = sum % 11;

            if (remainder == 10) {
                remainder = 0;
            }
        }

        int controlNumber = Character.getNumericValue(code.charAt(10));

        return remainder == controlNumber;
    }

    public static int calculateAge(String code) {
        if (!isValid(code)) {
            throw new IllegalArgumentException("Invalid personal code");
        }

        int firstDigit = Character.getNumericValue(code.charAt(0));

        int century;
        if (firstDigit <= 2) century = 1800;
        else if (firstDigit <= 4) century = 1900;
        else if (firstDigit <= 6) century = 2000;
        else century = 2100;

        int year = Integer.parseInt(code.substring(1, 3));
        int month = Integer.parseInt(code.substring(3, 5));
        int day = Integer.parseInt(code.substring(5, 7));

        LocalDate birthDate = LocalDate.of(century + year, month, day);

        return Period.between(birthDate, LocalDate.now()).getYears();
    }
}