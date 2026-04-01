package com.project.fcm.identity_service.utils;

import java.time.LocalDate;
import java.time.Period;

public class InputValidator {
    public static boolean isValidBirthday(LocalDate birthday) {

        if (birthday == null) {
            return false;
        }

        LocalDate today = LocalDate.now();

        if (birthday.isAfter(today)) {
            return false;
        }

        Period age = Period.between(birthday, today);
        int MIN_AGE = 18;
        if (age.getYears() < MIN_AGE) {
            return false;
        }

        return true;
    }
}
