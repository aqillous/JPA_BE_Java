package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.RevokeReason;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.enums.TokenType;
import ABB.Tech.Class2.test.repository.AuthTokenRepository;
import ABB.Tech.Class2.test.repository.TokenBlacklistRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenBlacklistServiceImplTest {

    @Mock AuthTokenRepository authTokenRepository;
    @Mock TokenBlacklistRepository blacklistRepository;
    @InjectMocks TokenBlacklistServiceImpl service;

    private AuthToken token(String jti, Instant expiresAt) {
        Account account = Account.builder().id(7L).username("u").email("u@x.az")
                .password("p").role(Role.USER).build();
        return AuthToken.builder().jti(jti).sessionId("sid").tokenType(TokenType.REFRESH)
                .account(account).issuedAt(Instant.now().minusSeconds(60)).expiresAt(expiresAt).build();
    }

    @Test
    void blacklist_activeToken_marksRevokedAndInsertsRow() {
        AuthToken t = token("j1", Instant.now().plusSeconds(600));
        when(blacklistRepository.existsByJti("j1")).thenReturn(false);
        when(blacklistRepository.insertIgnore(eq("j1"), eq(7L), eq("REFRESH"), eq("LOGOUT"),
                eq(t.getExpiresAt()), any(Instant.class))).thenReturn(1);

        service.blacklist(t, RevokeReason.LOGOUT);

        assertThat(t.isRevoked()).isTrue();
        assertThat(t.getRevokedAt()).isNotNull();
        assertThat(t.getRevokeReason()).isEqualTo(RevokeReason.LOGOUT);
        verify(authTokenRepository).save(t);
    }

    @Test
    void blacklist_parallelInsertReturnsZero_doesNotFail() {
        AuthToken t = token("j1", Instant.now().plusSeconds(600));
        when(blacklistRepository.insertIgnore(any(), any(), any(), any(), any(), any())).thenReturn(0);

        service.blacklist(t, RevokeReason.LOGOUT);

        verify(authTokenRepository).save(t);
    }

    @Test
    void blacklist_alreadyRevokedToken_doesNothing() {
        AuthToken t = token("j1", Instant.now().plusSeconds(600));
        t.setRevoked(true);

        service.blacklist(t, RevokeReason.LOGOUT);

        verifyNoInteractions(authTokenRepository);
        verify(blacklistRepository, never()).insertIgnore(any(), any(), any(), any(), any(), any());
    }

    @Test
    void blacklist_jtiAlreadyBlacklisted_doesNothing() {
        AuthToken t = token("j1", Instant.now().plusSeconds(600));
        when(blacklistRepository.existsByJti("j1")).thenReturn(true);

        service.blacklist(t, RevokeReason.LOGOUT);

        verifyNoInteractions(authTokenRepository);
    }

    @Test
    void blacklist_expiredToken_isMarkedRevokedButNotInserted() {
        AuthToken t = token("j1", Instant.now().minusSeconds(5));

        service.blacklist(t, RevokeReason.LOGOUT);

        assertThat(t.isRevoked()).isTrue();
        verify(authTokenRepository).save(t);
        verify(blacklistRepository, never()).insertIgnore(any(), any(), any(), any(), any(), any());
    }

    @Test
    void revokeSession_blacklistsEveryTokenOfTheSession() {
        AuthToken a = token("a", Instant.now().plusSeconds(600));
        AuthToken b = token("b", Instant.now().plusSeconds(600));
        when(authTokenRepository.findAllBySessionIdAndRevokedFalse("sid")).thenReturn(List.of(a, b));

        service.revokeSession("sid", RevokeReason.LOGOUT);

        assertThat(a.isRevoked()).isTrue();
        assertThat(b.isRevoked()).isTrue();
        verify(authTokenRepository, times(2)).save(any(AuthToken.class));
    }

    @Test
    void revokeAll_blacklistsEveryTokenOfTheAccount() {
        AuthToken a = token("a", Instant.now().plusSeconds(600));
        when(authTokenRepository.findAllByAccountIdAndRevokedFalse(7L)).thenReturn(List.of(a));

        service.revokeAll(7L, RevokeReason.LOGOUT_ALL);

        assertThat(a.getRevokeReason()).isEqualTo(RevokeReason.LOGOUT_ALL);
    }

    @Test
    void isBlacklisted_delegatesToRepository() {
        when(blacklistRepository.existsByJti("x")).thenReturn(true);
        assertThat(service.isBlacklisted("x")).isTrue();
    }
}