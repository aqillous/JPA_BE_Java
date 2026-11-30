package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.User;
import ABB.Tech.Class2.test.enums.Gender;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ORM (derived)
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    List<User> findAllByGender(Gender gender);
    List<User> findAllByPassportIsNull();

    // JPQL
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.passport WHERE u.id = :id")
    Optional<User> findByIdWithPassport(@Param("id") Long id);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.passport WHERE u.email = :email")
    Optional<User> findByEmailWithPassport(@Param("email") String email);

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.passport")
    List<User> findAllWithPassport();

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.passport WHERE u.gender = :gender")
    List<User> findAllByGenderWithPassport(@Param("gender") Gender gender);
}

