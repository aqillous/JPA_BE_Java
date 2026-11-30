package ABB.Tech.Class2.test.repository;

import ABB.Tech.Class2.test.entity.Passport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PassportRepository extends JpaRepository<Passport, Long>{

    boolean existsByUserId(Long userId);
    Optional<Passport> findByUserId(Long userId);
    boolean existsBySerialNumber(String serialNumber);

    @Query("SELECT p FROM Passport p JOIN FETCH p.user WHERE p.serialNumber = :serial")
    Optional<Passport> findBySerialWithUser(@Param("serial") String serial);

    @Query("SELECT p FROM Passport p JOIN FETCH p.user WHERE p.user.id = :userId")
    Optional<Passport> findByUserIdWithUser(@Param("userId") Long userId);
}
