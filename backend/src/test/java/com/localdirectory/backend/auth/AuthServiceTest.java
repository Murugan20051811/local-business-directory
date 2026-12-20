package com.localdirectory.backend.auth;

import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.TooManyRequestsException;
import com.localdirectory.backend.exception.UnauthorizedException;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    private AuthService authService;
    private LoginAttemptLimiter loginAttemptLimiter;

    @BeforeEach
    void setUp() {
        // The AuthService constructor hashes a dummy password once.
        when(passwordEncoder.encode("not-a-real-password")).thenReturn("dummy-hash");
        loginAttemptLimiter = new LoginAttemptLimiter();
        authService = new AuthService(userRepository, passwordEncoder, jwtService, loginAttemptLimiter);
    }

    private User user(boolean enabled) {
        User user = new User();
        user.setId("u1");
        user.setName("Asha");
        user.setEmail("asha@example.com");
        user.setPasswordHash("HASH");
        user.setRole(Role.USER);
        user.setEnabled(enabled);
        return user;
    }

    // ---------- register ----------

    @Test
    void register_defaultsToUserRole_normalizesEmail_andStoresOnlyTheHash() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Passw0rd123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = authService.register(
                new RegisterRequest("Asha", "  Asha@Example.com ", "Passw0rd123", null));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("asha@example.com");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("HASH");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);
        assertThat(response.role()).isEqualTo("USER");
    }

    @Test
    void register_acceptsOwnerRole() {
        when(userRepository.existsByEmail("ravi@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Passw0rd123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserResponse response = authService.register(
                new RegisterRequest("Ravi", "ravi@example.com", "Passw0rd123", "OWNER"));

        assertThat(response.role()).isEqualTo("OWNER");
    }

    @Test
    void register_throwsConflictAndDoesNotSaveWhenEmailExists() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("Asha", "asha@example.com", "Passw0rd123", null)))
                .isInstanceOf(ConflictException.class);

        verify(userRepository, never()).save(any());
    }

    // ---------- login ----------

    @Test
    void login_unknownEmail_failsGenericallyButStillRunsBcrypt() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.matches("pw", "dummy-hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("nobody@example.com", "pw")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");

        verify(passwordEncoder).matches("pw", "dummy-hash");
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_wrongPassword_failsWithTheSameMessage() {
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user(true)));
        when(passwordEncoder.matches("bad", "HASH")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("asha@example.com", "bad")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void login_disabledUser_failsEvenWithCorrectPassword() {
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user(false)));
        when(passwordEncoder.matches("Passw0rd123", "HASH")).thenReturn(true);

        assertThatThrownBy(() -> authService.login(new LoginRequest("asha@example.com", "Passw0rd123")))
                .isInstanceOf(UnauthorizedException.class);

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_success_returnsTokenAndUser() {
        User user = user(true);
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Passw0rd123", "HASH")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("the-token");
        when(jwtService.lifetimeSeconds()).thenReturn(3600L);

        AuthResponse response = authService.login(new LoginRequest("Asha@Example.com", "Passw0rd123"));

        assertThat(response.token()).isEqualTo("the-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.user().email()).isEqualTo("asha@example.com");
    }

    @Test
    void login_blocksAfterFiveFailuresForTheSameNormalizedEmail() {
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user(true)));
        when(passwordEncoder.matches("bad", "HASH")).thenReturn(false);

        for (int attempt = 0; attempt < LoginAttemptLimiter.MAX_FAILURES; attempt++) {
            assertThatThrownBy(() -> authService.login(new LoginRequest("Asha@Example.com", "bad")))
                    .isInstanceOf(UnauthorizedException.class);
        }

        assertThatThrownBy(() -> authService.login(new LoginRequest("asha@example.com", "Passw0rd123")))
                .isInstanceOf(TooManyRequestsException.class)
                .hasMessage("Too many login attempts. Try again later.");

        verify(userRepository, org.mockito.Mockito.times(LoginAttemptLimiter.MAX_FAILURES))
                .findByEmail("asha@example.com");
    }

    @Test
    void login_successClearsPreviousFailures() {
        loginAttemptLimiter.recordFailure("asha@example.com");
        User user = user(true);
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Passw0rd123", "HASH")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("the-token");
        when(jwtService.lifetimeSeconds()).thenReturn(3600L);

        authService.login(new LoginRequest("asha@example.com", "Passw0rd123"));

        assertThat(loginAttemptLimiter.isBlocked("asha@example.com")).isFalse();
    }
}