package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Account;
import ABB.Tech.Class2.test.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByRole(Role role);
    Optional<Account> findByUsername(String username);
    Optional<Account> findByUsernameOrEmail(String username, String email);
    List<Account> findAllByRole(Role role);
}
