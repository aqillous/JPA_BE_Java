package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.mapper.AccountMapper;
import ABB.Tech.Class2.test.repository.AccountRepository;
import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public AccountResponse register(RegisterRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (accountRepository.existsByUsername(request.username())) {
            throw new AlreadyExistsException(ErrorCode.ACCOUNT_USERNAME_EXISTS);
        }
        if (accountRepository.existsByEmail(email)) {
            throw new AlreadyExistsException(ErrorCode.ACCOUNT_EMAIL_EXISTS);
        }

        Account saved = accountRepository.save(Account.builder()
                .username(request.username())
                .email(email)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build());

        return accountMapper.toResponse(saved);

    }

}
