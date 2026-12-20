package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.entity.AuthToken;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.enums.TokenType;
import ABB.Tech.Class2.test.repository.AuthTokenRepository;
import ABB.Tech.Class2.test.response.AuthResponse;
import ABB.Tech.Class2.test.security.jwt.IssuedToken;
import ABB.Tech.Class2.test.security.jwt.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Captor;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenServiceImplTest {

    @Mock JwtService jwtService;
    @Mock AuthTokenRepository authTokenRepository;
    @Captor ArgumentCaptor<List<AuthToken>> captor;
    @InjectMocks TokenServiceImpl service;

    @Test
    void issuePair_persistsBothTokensAndReturnsResponse() {
        Account account = Account.builder().id(1L).username("u").email("u@x.az")
                .password("p").role(Role.USER).build();
        Instant now = Instant.parse("2026-01-01T10:00:00Z");
        IssuedToken access = new IssuedToken("acc", "j1", TokenType.ACCESS, now, now.plusSeconds(900));
        IssuedToken refresh = new IssuedToken("ref", "j2", TokenType.REFRESH, now, now.plusSeconds(86400));
        when(jwtService.generate(account, TokenType.ACCESS, "sid-1")).thenReturn(access);
        when(jwtService.generate(account, TokenType.REFRESH, "sid-1")).thenReturn(refresh);

        AuthResponse response = service.issuePair(account, "sid-1");

        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.accessToken()).isEqualTo("acc");
        assertThat(response.accessExpiresIn()).isEqualTo(900);
        assertThat(response.refreshToken()).isEqualTo("ref");
        assertThat(response.refreshExpiresIn()).isEqualTo(86400);

        verify(authTokenRepository).saveAll(captor.capture());
        assertThat(captor.getValue()).hasSize(2)
                .extracting(AuthToken::getJti).containsExactly("j1", "j2");
        assertThat(captor.getValue()).allSatisfy(t -> {
            assertThat(t.getSessionId()).isEqualTo("sid-1");
            assertThat(t.getAccount()).isSameAs(account);
        });
    }
}