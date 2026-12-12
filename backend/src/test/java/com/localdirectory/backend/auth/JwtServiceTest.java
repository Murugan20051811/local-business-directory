package com.localdirectory.backend.auth;

import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static String secretOf(String text) {
        return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private static final String SECRET = secretOf("0123456789abcdef0123456789abcdef0123456789abcdef");
    private static final String OTHER_SECRET = secretOf("fedcba9876543210fedcba9876543210fedcba9876543210");

    private User owner() {
        User user = new User();
        user.setId("u1");
        user.setRole(Role.OWNER);
        return user;
    }

    @Test
    void generatedToken_canBeParsedBack() {
        JwtService service = new JwtService(SECRET, 60);

        Claims claims = service.parse(service.generateToken(owner()));

        assertThat(claims.getSubject()).isEqualTo("u1");
        assertThat(claims.get("role", String.class)).isEqualTo("OWNER");
    }

    @Test
    void parse_rejectsTokenWithChangedSignature() {
        JwtService service = new JwtService(SECRET, 60);
        String[] parts = service.generateToken(owner()).split("\\.");
        String signature = parts[2];
        char replacement = signature.charAt(10) == 'A' ? 'B' : 'A';
        String tampered = parts[0] + "." + parts[1] + "."
                + signature.substring(0, 10) + replacement + signature.substring(11);

        assertThatThrownBy(() -> service.parse(tampered)).isInstanceOf(JwtException.class);
    }

    @Test
    void parse_rejectsTokenSignedWithAnotherSecret() {
        JwtService service = new JwtService(SECRET, 60);
        String foreignToken = new JwtService(OTHER_SECRET, 60).generateToken(owner());

        assertThatThrownBy(() -> service.parse(foreignToken)).isInstanceOf(JwtException.class);
    }

    @Test
    void parse_rejectsExpiredToken() {
        JwtService service = new JwtService(SECRET, -1);

        String expired = service.generateToken(owner());

        assertThatThrownBy(() -> service.parse(expired)).isInstanceOf(JwtException.class);
    }

    @Test
    void constructor_rejectsSecretShorterThan32Bytes() {
        assertThatThrownBy(() -> new JwtService(secretOf("too-short-secret"), 60))
                .isInstanceOf(IllegalStateException.class);
    }
}