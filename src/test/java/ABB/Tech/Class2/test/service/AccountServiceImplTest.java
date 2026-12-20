package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.enums.RevokeReason;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.AccountMapper;
import ABB.Tech.Class2.test.repository.AccountRepository;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.security.AuthPrincipal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock AccountRepository accountRepository;
    @Mock AccountMapper accountMapper;
    @Mock TokenBlacklistService blacklistService;
    @InjectMocks AccountServiceImpl service;

    private final AuthPrincipal admin = new AuthPrincipal(1L, "admin", Role.ADMIN, "jti", "sid");

    private Account account(Long id) {
        return Account.builder().id(id).username("u" + id).email("u" + id + "@x.az")
                .password("pw").role(Role.USER).build();
    }

    private AccountResponse response(Account a) {
        return new AccountResponse(a.getId(), a.getUsername(), a.getEmail(), a.getRole(), a.isEnabled(), null);
    }

    @Test
    void findAll_nullRole_returnsEveryAccount() {
        Account a = account(2L);
        when(accountRepository.findAll()).thenReturn(List.of(a));
        when(accountMapper.toResponse(a)).thenReturn(response(a));

        assertThat(service.findAll(null)).hasSize(1);
        verify(accountRepository, never()).findAllByRole(any());
    }

    @Test
    void findAll_withRole_filtersByRole() {
        Account a = account(2L);
        when(accountRepository.findAllByRole(Role.USER)).thenReturn(List.of(a));
        when(accountMapper.toResponse(a)).thenReturn(response(a));

        assertThat(service.findAll(Role.USER)).hasSize(1);
        verify(accountRepository, never()).findAll();
    }

    @Test
    void changeRole_updatesRoleAndRevokesTokens() {
        Account a = account(2L);
        when(accountRepository.findById(2L)).thenReturn(Optional.of(a));
        when(accountMapper.toResponse(a)).thenReturn(response(a));

        service.changeRole(2L, Role.MANAGER, admin);

        assertThat(a.getRole()).isEqualTo(Role.MANAGER);
        verify(accountRepository).save(a);
        verify(blacklistService).revokeAll(2L, RevokeReason.ADMIN_REVOKE);
    }

    @Test
    void changeRole_onSelf_throwsAndChangesNothing() {
        assertThatThrownBy(() -> service.changeRole(1L, Role.USER, admin))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ACCOUNT_SELF_MODIFICATION);
        verifyNoInteractions(accountRepository, blacklistService);
    }

    @Test
    void changeRole_unknownAccount_throwsNotFound() {
        when(accountRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changeRole(9L, Role.USER, admin))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ACCOUNT_NOT_FOUND);
    }

    @Test
    void disable_disablesAndRevokesTokens() {
        Account a = account(2L);
        when(accountRepository.findById(2L)).thenReturn(Optional.of(a));
        when(accountMapper.toResponse(a)).thenReturn(response(a));

        service.disable(2L, admin);

        assertThat(a.isEnabled()).isFalse();
        verify(accountRepository).save(a);
        verify(blacklistService).revokeAll(2L, RevokeReason.ACCOUNT_DISABLED);
    }

    @Test
    void disable_onSelf_throws() {
        assertThatThrownBy(() -> service.disable(1L, admin))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.ACCOUNT_SELF_MODIFICATION);
    }

    @Test
    void enable_setsEnabledTrue() {
        Account a = account(2L);
        a.setEnabled(false);
        when(accountRepository.findById(2L)).thenReturn(Optional.of(a));
        when(accountRepository.save(a)).thenReturn(a);
        when(accountMapper.toResponse(a)).thenReturn(response(a));

        service.enable(2L);

        assertThat(a.isEnabled()).isTrue();
        verifyNoInteractions(blacklistService);
    }

    @Test
    void enable_unknownAccount_throwsNotFound() {
        when(accountRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.enable(9L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void revokeTokens_existingAccount_revokesAll() {
        when(accountRepository.findById(2L)).thenReturn(Optional.of(account(2L)));

        service.revokeTokens(2L);

        verify(blacklistService).revokeAll(2L, RevokeReason.ADMIN_REVOKE);
    }

    @Test
    void revokeTokens_unknownAccount_throwsNotFound() {
        when(accountRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.revokeTokens(9L)).isInstanceOf(NotFoundException.class);
        verifyNoInteractions(blacklistService);
    }
}