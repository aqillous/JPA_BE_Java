package ABB.Tech.Class2.test.security;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.admin.username}") private String username;
    @Value("${app.security.admin.email}")    private String email;
    @Value("${app.security.admin.password}") private String password;

    @Override
    public void run(String... args) {
        if (accountRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        accountRepository.save(Account.builder()
                .username(username)
                .email(email.toLowerCase(Locale.ROOT))
                .password(passwordEncoder.encode(password))
                .role(Role.ADMIN)
                .build());
        log.info("Seeded initial ADMIN account '{}'", username);
    }
}
