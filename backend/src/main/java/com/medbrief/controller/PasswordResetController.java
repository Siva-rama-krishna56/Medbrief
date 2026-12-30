package com.medbrief.controller;

import com.medbrief.dto.ForgotPasswordRequest;
import com.medbrief.dto.MessageResponse;
import com.medbrief.dto.ResetPasswordRequest;
import com.medbrief.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        // Always return success to avoid revealing whether the email is registered
        passwordResetService.createResetToken(request.getEmail());
        return ResponseEntity.ok(new MessageResponse(
            "If an account exists for this email, a password reset link has been sent."
        ));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.ok(new MessageResponse(
            "Your password has been reset successfully. You can now sign in with your new password."
        ));
    }
}