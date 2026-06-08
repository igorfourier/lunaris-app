package com.igor.lunaris.auth;

import com.igor.lunaris.auth.dto.*;
import com.igor.lunaris.common.exception.BadRequestException;
import com.igor.lunaris.common.exception.ConflictException;
import com.igor.lunaris.security.JwtService;
import com.igor.lunaris.user.Role;
import com.igor.lunaris.user.User;
import com.igor.lunaris.user.UserMapper;
import com.igor.lunaris.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final EmailVerificationService emailVerificationService;
    private final AuthenticationManager authenticationManager;
    private final Environment environment;

    @Transactional
    public EmailVerificationDeliveryResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered");
        }

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.OWNER)
                .emailVerified(false)
                .enabled(true)
                .build();

        userRepository.save(user);
        log.info("New user registered: {}", user.getEmail());

        String verificationUrl = emailVerificationService.createAndSendVerificationToken(user);

        return new EmailVerificationDeliveryResponse(exposeVerificationUrlIfLocal(verificationUrl));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException("User not found"));

        if (!user.isEmailVerified()) {
            throw new BadRequestException("Please verify your email before logging in");
        }

        if (!user.isEnabled()) {
            throw new BadRequestException("Your account has been disabled");
        }

        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        log.info("User logged in: {}", user.getEmail());

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                userMapper.toResponse(user)
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        Long userId = jwtService.getUserIdFromToken(request.refreshToken());
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("User not found"));

        String newAccessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole());
        String newRefreshToken = jwtService.generateRefreshToken(user.getId());

        return new AuthResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer",
                jwtService.getAccessTokenExpirationSeconds(),
                userMapper.toResponse(user)
        );
    }

    public void verifyEmail(VerifyEmailRequest request) {
        emailVerificationService.verifyEmail(request.token());
    }

    public EmailVerificationDeliveryResponse resendVerificationEmail(ResendEmailVerificationRequest request) {
        String verificationUrl = emailVerificationService.resendVerificationEmail(request.email());
        return new EmailVerificationDeliveryResponse(exposeVerificationUrlIfLocal(verificationUrl));
    }

    private String exposeVerificationUrlIfLocal(String verificationUrl) {
        return environment.acceptsProfiles(Profiles.of("dev", "test")) ? verificationUrl : null;
    }
}
