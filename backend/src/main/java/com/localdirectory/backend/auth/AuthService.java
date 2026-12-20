package com.localdirectory.backend.auth;

import com.localdirectory.backend.exception.ConflictException;
import com.localdirectory.backend.exception.TooManyRequestsException;
import com.localdirectory.backend.exception.UnauthorizedException;
import com.localdirectory.backend.user.Role;
import com.localdirectory.backend.user.User;
import com.localdirectory.backend.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {

    private static final String LOGIN_ERROR = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptLimiter loginAttemptLimiter;
    private final String dummyHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
                       LoginAttemptLimiter loginAttemptLimiter) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAttemptLimiter = loginAttemptLimiter;
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(request.role() == null ? Role.USER : Role.valueOf(request.role()));

        return UserResponse.from(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (loginAttemptLimiter.isBlocked(email)) {
            throw new TooManyRequestsException("Too many login attempts. Try again later.");
        }
        User user = userRepository.findByEmail(email).orElse(null);

        // Always run one BCrypt comparison, so unknown emails take about as long as wrong passwords.
        String hashToCheck = user != null ? user.getPasswordHash() : dummyHash;
        boolean passwordMatches = passwordEncoder.matches(request.password(), hashToCheck);

        if (user == null || !passwordMatches || !user.isEnabled()) {
            loginAttemptLimiter.recordFailure(email);
            throw new UnauthorizedException(LOGIN_ERROR);
        }

        loginAttemptLimiter.clearFailures(email);
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.lifetimeSeconds(),
                UserResponse.from(user));
    }
}