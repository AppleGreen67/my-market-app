package ru.yandex.practicum.mymarket.service.user;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.Assert.assertTrue;

public class UserTest {


    @Test
    public void encoderTest() {
        BCryptPasswordEncoder bCryptPasswordEncoder = new BCryptPasswordEncoder();

        String password1 = "User1";
        String expectedHash1 = "$2a$10$qKyJWbamC3v2bXR9wyCTaei8JpwMiLprgMyzhx89OcZzxfUYKMNk2";
        assertTrue(bCryptPasswordEncoder.matches(password1, expectedHash1));

        String password2 = "User2";
        String expectedHash2 = "$2a$10$kDO36UktWUcHWb79xmEn5eR9f7r.MzrYzgNvsiq3aPgGYKqskKXbG";
        assertTrue(bCryptPasswordEncoder.matches(password2, expectedHash2));
    }
}
