package com.dietplanner.util;

import java.security.SecureRandom;
import java.util.Random;

public class OTPGenerator {
    private static final Random RANDOM = new SecureRandom();

    public static String generateOTP() {
        int number = RANDOM.nextInt(900000) + 100000;
        return String.valueOf(number);
    }
}
