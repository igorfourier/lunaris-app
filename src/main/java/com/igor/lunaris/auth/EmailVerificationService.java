package com.igor.lunaris.auth;

import com.igor.lunaris.common.exception.BadRequestException;
import com.igor.lunaris.common.exception.VerificationException;
import com.igor.lunaris.user.User;
import com.igor.lunaris.user.UserRepository;
import com.igor.lunaris.verification.EmailService;
import com.igor.lunaris.verification.EmailToken;
import com.igor.lunaris.verification.EmailTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {

    private final EmailTokenRepository emailTokenRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Transactional
    public String createAndSendVerificationToken(User user) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        EmailToken emailToken = EmailToken.builder()
                .token(token)
                .expiresAt(expiresAt)
                .used(false)
                .user(user)
                .build();

        emailTokenRepository.save(emailToken);

        String verificationUrl = frontendUrl + "/verify-email?token=" + token;
        emailService.sendEmailVerification(user.getEmail(), user.getName(), verificationUrl);
        
        log.info("Verification email sent to user: {}", user.getEmail());

        return verificationUrl;
    }

    @Transactional
    public void verifyEmail(String token) {
        EmailToken emailToken = emailTokenRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid verification token"));

        if (emailToken.isUsed()) {
            throw new VerificationException("This verification token has already been used");
        }

        if (emailToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new VerificationException("This verification token has expired");
        }

        User user = emailToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);

        emailToken.setUsed(true);
        emailTokenRepository.save(emailToken);

        log.info("Email verified for user: {}", user.getEmail());
    }

    @Transactional
    public String resendVerificationEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("No account found with this email"));

        if (user.isEmailVerified()) {
            throw new BadRequestException("Email is already verified");
        }

        return createAndSendVerificationToken(user);
    }
}
