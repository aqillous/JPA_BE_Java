package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.Role;
import ABB.Tech.Class2.test.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock AccountRepository accountRepository;
    @InjectMocks CustomUserDetailsService service;

    @Test
    void loadUserByUsername_mapsAccountToUserDetails() {
        Account a = Account.builder().username("aqil").email("a@x.az").password("hash").role(Role.ADMIN).build();
        when(accountRepository.findByUsernameOrEmail("aqil", "aqil")).thenReturn(Optional.of(a));

        UserDetails d = service.loadUserByUsername("aqil");

        assertThat(d.getUsername()).isEqualTo("aqil");
        assertThat(d.getPassword()).isEqualTo("hash");
        assertThat(d.isEnabled()).isTrue();
        assertThat(d.getAuthorities()).extracting("authority").containsExactly("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_disabledAccount_isDisabled() {
        Account a = Account.builder().username("aqil").email("a@x.az").password("hash")
                .role(Role.USER).enabled(false).build();
        when(accountRepository.findByUsernameOrEmail("aqil", "aqil")).thenReturn(Optional.of(a));

        assertThat(service.loadUserByUsername("aqil").isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_unknown_throwsUsernameNotFound() {
        when(accountRepository.findByUsernameOrEmail("x", "x")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("x"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}