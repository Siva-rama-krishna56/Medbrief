package com.medbrief.service;

import com.medbrief.dto.ResetPasswordRequest;
import com.medbrief.entity.PasswordResetToken;
import com.medbrief.entity.User;
import com.medbrief.exception.AuthException;
import com.medbrief.repository.PasswordResetTokenRepository;
import com.medbrief.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
public class PasswordResetService {

    private static final Logger log = LoggerFactory.getLogger(PasswordResetService.class);
    private static final int TOKEN_EXPIRY_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(UserRepository userRepository,
                                PasswordResetTokenRepository tokenRepository,
                                BCryptPasswordEncoder passwordEncoder,
                                EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public void createResetToken(String email) {
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            String token = generateToken();
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setUserId(user.getId());
            resetToken.setToken(token);
            resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(TOKEN_EXPIRY_MINUTES));
            resetToken.setUsed(false);
            resetToken.setCreatedAt(LocalDateTime.now());
            tokenRepository.save(resetToken);

            try {
                emailService.sendPasswordResetEmail(email, token);
            } catch (Exception ex) {
                // Email delivery failures are not surfaced to the client to avoid
                // revealing whether the email is registered.
                log.warn("Failed to send password reset email to {}", email, ex);
            }
        }
    }

    @Transactional
    public User validateToken(String token) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
            .orElseThrow(() -> new AuthException("Invalid or expired reset token"));

        if (resetToken.isUsed()) {
            throw new AuthException("Reset token has already been used");
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new AuthException("Reset token has expired");
        }

        return userRepository.findById(resetToken.getUserId())
            .orElseThrow(() -> new AuthException("Invalid or expired reset token"));
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AuthException("Password and confirm password do not match");
        }

        User user = validateToken(request.getToken());

        // Invalidate all other unused reset tokens for this user
        List<PasswordResetToken> existing = tokenRepository.findByUserIdAndUsedFalseOrderByCreatedAtDesc(user.getId());
        for (PasswordResetToken t : existing) {
            t.setUsed(true);
        }
        tokenRepository.saveAll(existing);

        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes)
            .replace('+', '-').replace('/', '_').replaceAll("=$", "");
    }
}