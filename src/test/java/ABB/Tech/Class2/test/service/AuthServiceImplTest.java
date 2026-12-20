package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.entity.TokenBlacklist;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.enums.RevokeReason;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.enums.TokenType;
import ABB.Tech.Class2.test.exception.*;
import ABB.Tech.Class2.test.mapper.AccountMapper;
import ABB.Tech.Class2.test.repository.AccountRepository;
import ABB.Tech.Class2.test.repository.AuthTokenRepository;
import ABB.Tech.Class2.test.repository.TokenBlacklistRepository;
import ABB.Tech.Class2.test.request.ChangePasswordRequest;
import ABB.Tech.Class2.test.request.LoginRequest;
import ABB.Tech.Class2.test.request.RefreshRequest;
import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.response.AuthResponse;
import ABB.Tech.Class2.test.response.SessionResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;
import ABB.Tech.Class2.test.security.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock AccountRepository accountRepository;
    @Mock AuthTokenRepository authTokenRepository;
    @Mock TokenBlacklistRepository blacklistRepository;
    @Mock AccountMapper accountMapper;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;
    @Mock TokenService tokenService;
    @Mock TokenBlacklistService blacklistService;
    @InjectMocks AuthServiceImpl service;

    private final AuthPrincipal principal = new AuthPrincipal(1L, "aqil", Role.USER, "jti", "sid-1");

    private Account account() {
        return Account.builder().id(1L).username("aqil").email("aqil@x.az")
                .password("hash").role(Role.USER).build();
    }

    private AccountResponse accountResponse(Account a) {
        return new AccountResponse(a.getId(), a.getUsername(), a.getEmail(), a.getRole(), a.isEnabled(), null);
    }

    /** Claims mock; lenient because tests stop at different points of refresh(). */
    private Claims claims(String type) {
        Claims c = mock(Claims.class);
        lenient().when(c.get("type", String.class)).thenReturn(type);
        lenient().when(c.getSubject()).thenReturn("aqil");
        lenient().when(c.getId()).thenReturn("old-jti");
        lenient().when(c.get("sid", String.class)).thenReturn("sid-1");
        return c;
    }

    /**
     * Builds the Claims mock FIRST, then stubs jwtService.parse().
     * Doing both in one expression causes UnfinishedStubbingException.
     */
    private void givenParsedToken(String type) {
        Claims c = claims(type);
        when(jwtService.parse("rt")).thenReturn(c);
    }

    // ---------- register ----------

    @Test
    void register_savesLowercasedEmailEncodedPasswordAndUserRole() {
        RegisterRequest req = new RegisterRequest("aqil", "AQIL@X.AZ", "Str0ng!Pass");
        when(accountRepository.existsByUsername("aqil")).thenReturn(false);
        when(accountRepository.existsByEmail("aqil@x.az")).thenReturn(false);
        when(passwordEncoder.encode("Str0ng!Pass")).thenReturn("hash");
        when(accountRepository.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));
        when(accountMapper.toResponse(any(Account.class))).thenAnswer(i -> accountResponse(i.getArgument(0)));

        AccountResponse result = service.register(req);

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("aqil@x.az");
        assertThat(captor.getValue().getPassword()).isEqualTo("hash");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);
        assertThat(result.username()).isEqualTo("aqil");
    }

    @Test
    void register_duplicateUsername_throws() {
        when(accountRepository.existsByUsername("aqil")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("aqil", "a@x.az", "Str0ng!Pass")))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ACCOUNT_USERNAME_EXISTS);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void register_duplicateEmail_throws() {
        when(accountRepository.existsByUsername("aqil")).thenReturn(false);
        when(accountRepository.existsByEmail("a@x.az")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterRequest("aqil", "A@x.az", "Str0ng!Pass")))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ACCOUNT_EMAIL_EXISTS);
        verify(accountRepository, never()).save(any());
    }

    // ---------- login ----------

    @Test
    void login_validCredentials_issuesTokenPairWithNewSessionId() {
        Account a = account();
        AuthResponse tokens = new AuthResponse("Bearer", "acc", 900, "ref", 86400);
        when(accountRepository.findByUsernameOrEmail("Aqil@X.az", "aqil@x.az")).thenReturn(Optional.of(a));
        when(tokenService.issuePair(eq(a), anyString())).thenReturn(tokens);

        AuthResponse result = service.login(new LoginRequest("Aqil@X.az", "pw"));

        assertThat(result).isSameAs(tokens);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void login_badCredentials_propagatesAndIssuesNothing() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThatThrownBy(() -> service.login(new LoginRequest("aqil", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
        verifyNoInteractions(tokenService);
    }

    @Test
    void login_authenticatedButAccountMissing_throwsUnauthorized() {
        when(accountRepository.findByUsernameOrEmail("ghost", "ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("ghost", "pw")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_BAD_CREDENTIALS);
    }

    // ---------- refresh ----------

    @Test
    void refresh_validToken_rotatesSessionAndIssuesNewPair() {
        Account a = account();
        AuthResponse tokens = new AuthResponse("Bearer", "acc2", 900, "ref2", 86400);
        givenParsedToken("REFRESH");
        when(accountRepository.findByUsername("aqil")).thenReturn(Optional.of(a));
        when(blacklistRepository.findByJti("old-jti")).thenReturn(Optional.empty());
        when(tokenService.issuePair(a, "sid-1")).thenReturn(tokens);

        AuthResponse result = service.refresh(new RefreshRequest("rt"));

        assertThat(result).isSameAs(tokens);
        verify(blacklistService).revokeSession("sid-1", RevokeReason.REFRESH_ROTATION);
    }

    @Test
    void refresh_expiredToken_throwsTokenExpired() {
        ExpiredJwtException expired = mock(ExpiredJwtException.class);
        when(jwtService.parse("rt")).thenThrow(expired);

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_TOKEN_EXPIRED);
    }

    @Test
    void refresh_malformedToken_throwsTokenInvalid() {
        when(jwtService.parse("rt")).thenThrow(new JwtException("bad"));

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_TOKEN_INVALID);
    }

    @Test
    void refresh_accessTokenUsedAsRefresh_throwsTypeMismatch() {
        givenParsedToken("ACCESS");

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_TOKEN_TYPE_MISMATCH);
    }

    @Test
    void refresh_unknownSubject_throwsTokenInvalid() {
        givenParsedToken("REFRESH");
        when(accountRepository.findByUsername("aqil")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_TOKEN_INVALID);
    }

    @Test
    void refresh_tokenAlreadyRotated_revokesAllSessionsAndThrowsReuse() {
        TokenBlacklist rotated = TokenBlacklist.builder()
                .jti("old-jti").reason(RevokeReason.REFRESH_ROTATION).build();
        givenParsedToken("REFRESH");
        when(accountRepository.findByUsername("aqil")).thenReturn(Optional.of(account()));
        when(blacklistRepository.findByJti("old-jti")).thenReturn(Optional.of(rotated));

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_REFRESH_REUSED);
        verify(blacklistService).revokeAll(1L, RevokeReason.REFRESH_REUSE_DETECTED);
        verifyNoInteractions(tokenService);
    }

    @Test
    void refresh_tokenRevokedForOtherReason_throwsRevoked() {
        TokenBlacklist loggedOut = TokenBlacklist.builder()
                .jti("old-jti").reason(RevokeReason.LOGOUT).build();
        givenParsedToken("REFRESH");
        when(accountRepository.findByUsername("aqil")).thenReturn(Optional.of(account()));
        when(blacklistRepository.findByJti("old-jti")).thenReturn(Optional.of(loggedOut));

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(UnauthorizedException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_TOKEN_REVOKED);
        verify(blacklistService, never()).revokeAll(any(), any());
    }

    @Test
    void refresh_disabledAccount_throwsForbidden() {
        Account a = account();
        a.setEnabled(false);
        givenParsedToken("REFRESH");
        when(accountRepository.findByUsername("aqil")).thenReturn(Optional.of(a));

        assertThatThrownBy(() -> service.refresh(new RefreshRequest("rt")))
                .isInstanceOf(ForbiddenException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_ACCOUNT_DISABLED);
        verifyNoInteractions(tokenService);
    }

    // ---------- logout / me / sessions ----------

    @Test
    void logout_revokesCurrentSessionOnly() {
        service.logout(principal);
        verify(blacklistService).revokeSession("sid-1", RevokeReason.LOGOUT);
    }

    @Test
    void logoutAll_revokesEveryTokenOfAccount() {
        service.logoutAll(principal);
        verify(blacklistService).revokeAll(1L, RevokeReason.LOGOUT_ALL);
    }

    @Test
    void me_returnsCurrentAccount() {
        Account a = account();
        when(accountRepository.findById(1L)).thenReturn(Optional.of(a));
        when(accountMapper.toResponse(a)).thenReturn(accountResponse(a));

        assertThat(service.me(principal).username()).isEqualTo("aqil");
    }

    @Test
    void me_missingAccount_throwsNotFound() {
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.me(principal))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND);
    }

    @Test
    void sessions_marksTheCurrentOne() {
        Instant now = Instant.now();
        AuthToken current = AuthToken.builder().sessionId("sid-1").issuedAt(now).expiresAt(now.plusSeconds(100)).build();
        AuthToken other = AuthToken.builder().sessionId("sid-2").issuedAt(now).expiresAt(now.plusSeconds(100)).build();
        when(authTokenRepository.findActive(eq(1L), eq(TokenType.REFRESH), any(Instant.class)))
                .thenReturn(List.of(current, other));

        List<SessionResponse> result = service.sessions(principal);

        assertThat(result).extracting(SessionResponse::sessionId).containsExactly("sid-1", "sid-2");
        assertThat(result).extracting(SessionResponse::current).containsExactly(true, false);
    }

    // ---------- revokeSession ----------

    @Test
    void revokeSession_ownSession_revokes() {
        AuthToken t = AuthToken.builder().sessionId("sid-2").account(account()).build();
        when(authTokenRepository.findAllBySessionIdAndRevokedFalse("sid-2")).thenReturn(List.of(t));

        service.revokeSession(principal, "sid-2");

        verify(blacklistService).revokeSession("sid-2", RevokeReason.SESSION_REVOKED);
    }

    @Test
    void revokeSession_someoneElsesSession_throwsNotFound() {
        Account other = account();
        other.setId(99L);
        AuthToken t = AuthToken.builder().sessionId("sid-2").account(other).build();
        when(authTokenRepository.findAllBySessionIdAndRevokedFalse("sid-2")).thenReturn(List.of(t));

        assertThatThrownBy(() -> service.revokeSession(principal, "sid-2"))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.SESSION_NOT_FOUND);
        verifyNoInteractions(blacklistService);
    }

    @Test
    void revokeSession_unknownSession_throwsNotFound() {
        when(authTokenRepository.findAllBySessionIdAndRevokedFalse("nope")).thenReturn(List.of());

        assertThatThrownBy(() -> service.revokeSession(principal, "nope"))
                .isInstanceOf(NotFoundException.class);
    }

    // ---------- changePassword ----------

    @Test
    void changePassword_valid_encodesSavesAndRevokesAllTokens() {
        Account a = account();
        when(accountRepository.findById(1L)).thenReturn(Optional.of(a));
        when(passwordEncoder.matches("old", "hash")).thenReturn(true);
        when(passwordEncoder.matches("New!Passw0rd", "hash")).thenReturn(false);
        when(passwordEncoder.encode("New!Passw0rd")).thenReturn("newhash");

        service.changePassword(principal, new ChangePasswordRequest("old", "New!Passw0rd"));

        assertThat(a.getPassword()).isEqualTo("newhash");
        assertThat(a.getPasswordChangedAt()).isNotNull();
        verify(accountRepository).save(a);
        verify(blacklistService).revokeAll(1L, RevokeReason.PASSWORD_CHANGED);
    }

    @Test
    void changePassword_wrongOldPassword_throws() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account()));
        when(passwordEncoder.matches("bad", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(principal, new ChangePasswordRequest("bad", "New!Passw0rd")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_OLD_PASSWORD_WRONG);
        verify(accountRepository, never()).save(any());
    }

    @Test
    void changePassword_sameAsOld_throws() {
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account()));
        when(passwordEncoder.matches("same", "hash")).thenReturn(true);

        assertThatThrownBy(() -> service.changePassword(principal, new ChangePasswordRequest("same", "same")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.AUTH_PASSWORD_SAME);
        verifyNoInteractions(blacklistService);
    }
}