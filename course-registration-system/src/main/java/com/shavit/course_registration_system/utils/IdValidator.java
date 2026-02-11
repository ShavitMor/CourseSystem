package com.shavit.course_registration_system.utils;

public class IdValidator {

    public static boolean isValid(String id) {
        if (id == null || id.length() > 9) {
            return false;
        }

        // Pad to 9 digits
        while (id.length() < 9) {
            id = "0" + id;
        }

        try {
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                int num = Character.getNumericValue(id.charAt(i));
                int step = num * ((i % 2) + 1);
                if (step > 9) step -= 9;
                sum += step;
            }
            return sum % 10 == 0;
        } catch (Exception e) {
            return false;
        }
    }
}