package com.PixBrew.vocabMitra.repository;

import com.PixBrew.vocabMitra.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, Long> {
    boolean existsByUsernameAndEmail(String username, String email);

   Optional<Users> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Optional<Users> findByEmail(String email);

    Optional<Users> findByMyReferralCode(String referralCode);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE Users u SET u.referralPoint = u.referralPoint - :cost " +
            "WHERE u.id = :userId AND u.referralPoint >= :cost")
    int deductReferralPointsIfSufficient(@Param("userId") long userId, @Param("cost") int cost);

    // The EntityGraph tells Hibernate to eagerly fetch the 'vocabProgresses'
    // list in a single SQL JOIN behind the scenes.
//    @EntityGraph(attributePaths = {"vocabProgresses", "vocabProgresses.vocab"})
//    Optional<Users> findByUsername(String username);
//
//    // Or if you prefer fetching by ID:
//    @EntityGraph(attributePaths = {"vocabProgresses", "vocabProgresses.vocab"})
//    Optional<Users> findById(Long id);
}
