package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.ChangePasswordRequest;
import ABB.Tech.Class2.test.request.LoginRequest;
import ABB.Tech.Class2.test.request.RefreshRequest;
import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.response.AuthResponse;
import ABB.Tech.Class2.test.response.SessionResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;
import ABB.Tech.Class2.test.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Auth", description = "Registration, login, refresh, logout and sessions")
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new user",
            description = "Always creates a USER account. Returns 400 (ERR-1000) if the body is invalid, "
                    + "409 (ERR-2711) if the username exists, 409 (ERR-2712) if the email exists.")
    @SecurityRequirements
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse registerUser(@RequestBody @Valid RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Log in",
            description = "Login can be the username or the email. Returns an access and a refresh token. "
                    + "401 (ERR-2701) for a wrong login or password, 403 (ERR-2708) if the account is disabled.")
    @SecurityRequirements
    @PostMapping("/login")
    public AuthResponse login(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Refresh the token pair",
            description = "Rotation: the old pair is revoked and a new pair is returned for the same session. "
                    + "401 ERR-2706 if an already used refresh token is sent again (all sessions are closed).")
    @SecurityRequirements
    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody @Valid RefreshRequest request) {
        return authService.refresh(request);
    }

    @Operation(summary = "Log out of the current session")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal AuthPrincipal principal) {
        authService.logout(principal);
    }

    @Operation(summary = "Log out of every session")
    @PostMapping("/logout-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logoutAll(@AuthenticationPrincipal AuthPrincipal principal) {
        authService.logoutAll(principal);
    }

    @Operation(summary = "Current account")
    @GetMapping("/me")
    public AccountResponse me(@AuthenticationPrincipal AuthPrincipal principal) {
        return authService.me(principal);
    }

    @Operation(summary = "Active sessions of the current account",
            description = "`current` is true for the session that made this request.")
    @GetMapping("/sessions")
    public List<SessionResponse> sessions(@AuthenticationPrincipal AuthPrincipal principal) {
        return authService.sessions(principal);
    }

    @Operation(summary = "Revoke one session",
            description = "404 (ERR-2716) if the session does not exist or belongs to someone else.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/sessions/{sessionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeSession(@AuthenticationPrincipal AuthPrincipal principal,
                              @PathVariable String sessionId) {
        authService.revokeSession(principal, sessionId);
    }

    @Operation(summary = "Change the password",
            description = "400 ERR-2713 if the old password is wrong, 400 ERR-2714 if the new one is the same. "
                    + "All tokens are revoked: log in again afterwards.")
    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal AuthPrincipal principal,
                               @RequestBody @Valid ChangePasswordRequest request) {
        authService.changePassword(principal, request);
    }
}