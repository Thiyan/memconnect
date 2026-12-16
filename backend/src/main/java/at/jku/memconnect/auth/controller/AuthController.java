package at.jku.memconnect.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.auth.dto.AuthResponse;
import at.jku.memconnect.auth.dto.ForgotPasswordRequest;
import at.jku.memconnect.auth.dto.LoginRequest;
import at.jku.memconnect.auth.dto.MessageResponse;
import at.jku.memconnect.auth.dto.RegisterRequest;
import at.jku.memconnect.auth.dto.ResetPasswordRequest;
import at.jku.memconnect.auth.dto.UserResponse;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Auth", description = "Registration, login and password reset")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CurrentUser currentUser;

    @Operation(summary = "Create an account and get a token")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Log in and get a token")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "The logged-in user")
    @GetMapping("/me")
    public UserResponse me() {
        return authService.getUser(currentUser.id());
    }

    @Operation(summary = "Request a password reset link (the link is logged in the prototype)")
    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request.email());
        return new MessageResponse("If an account exists for this address, a reset link will be sent.");
    }

    @Operation(summary = "Set a new password with the token from the reset link")
    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return new MessageResponse("Your password has been changed. You can now log in.");
    }
}
