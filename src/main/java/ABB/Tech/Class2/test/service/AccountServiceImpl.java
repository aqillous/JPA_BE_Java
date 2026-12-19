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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final TokenBlacklistService blacklistService;

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> findAll(Role role) {
        List<Account> accounts = role == null ? accountRepository.findAll() : accountRepository.findAllByRole(role);
        return accounts.stream().map(accountMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public AccountResponse changeRole(Long id, Role role, AuthPrincipal admin) {
        denySelf(id, admin);
        Account account = find(id);
        account.setRole(role);
        accountRepository.save(account);
        blacklistService.revokeAll(id, RevokeReason.ADMIN_REVOKE);
        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponse disable(Long id, AuthPrincipal admin) {
        denySelf(id, admin);
        Account account = find(id);
        account.setEnabled(false);
        accountRepository.save(account);
        blacklistService.revokeAll(id, RevokeReason.ACCOUNT_DISABLED);
        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponse enable(Long id) {
        Account account = find(id);
        account.setEnabled(true);
        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void revokeTokens(Long id) {
        find(id);
        blacklistService.revokeAll(id, RevokeReason.ADMIN_REVOKE);
    }

    private Account find(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.ACCOUNT_NOT_FOUND, id));
    }

    private void denySelf(Long id, AuthPrincipal admin) {
        if (admin.accountId().equals(id)) {
            throw new BusinessException(ErrorCode.ACCOUNT_SELF_MODIFICATION);
        }
    }
}