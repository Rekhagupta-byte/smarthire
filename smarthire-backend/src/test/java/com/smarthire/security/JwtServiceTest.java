package com.smarthire.security;

import com.smarthire.entity.User;
import com.smarthire.enums.Role;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private static final String SECRET = "test-jwt-secret-key-at-least-32-characters-long";

    private CustomUserDetails buildUserDetails(boolean active) {
        User user = new User("Rohan Verma", "rohan@example.com", "hashed", Role.CANDIDATE);
        user.setId(1L);
        user.setActive(active);
        return new CustomUserDetails(user);
    }

    @Test
    void shouldRejectShortJwtSecretOnConstruction() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService("too-short-secret", 60000L));
    }

    @Test
    void shouldGenerateAndValidateJwtToken() {
        JwtService jwtService = new JwtService(SECRET, 60000L);
        CustomUserDetails userDetails = buildUserDetails(true);

        String token = jwtService.generateToken(userDetails);

        assertEquals("rohan@example.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtService jwtService = new JwtService(SECRET, -1000L);
        CustomUserDetails userDetails = buildUserDetails(true);

        String expiredToken = jwtService.generateToken(userDetails);

        assertFalse(jwtService.isTokenValid(expiredToken, userDetails));
    }

    @Test
    void shouldRejectTamperedToken() {
        JwtService jwtService = new JwtService(SECRET, 60000L);
        CustomUserDetails userDetails = buildUserDetails(true);
        String token = jwtService.generateToken(userDetails);
        String tampered = token.substring(0, token.length() - 4) + "XXXX";

        assertFalse(jwtService.isTokenValid(tampered, userDetails));
    }

    @Test
    void shouldRejectDisabledUserEvenWithValidSignature() {
        JwtService jwtService = new JwtService(SECRET, 60000L);
        CustomUserDetails activeUser = buildUserDetails(true);
        CustomUserDetails suspendedUser = buildUserDetails(false);

        String token = jwtService.generateToken(activeUser);

        assertFalse(jwtService.isTokenValid(token, suspendedUser));
    }
}
