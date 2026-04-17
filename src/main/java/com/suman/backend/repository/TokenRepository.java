package com.suman.backend.repository;

import com.suman.backend.entity.Token;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * This interface represents the repository that will manage the persistence of the token entity. It
 * extends the JpaRepository interface provided by Spring Data JPA.
 */
@Repository
public interface TokenRepository extends JpaRepository<Token, String> {

  @Query(
      value =
          """
        SELECT t FROM Token t INNER JOIN User u
        ON t.user.id = u.id
        WHERE u.id = ?1 AND (t.expired = FALSE OR t.revoked = FALSE)
        """)
  List<Token> findAllValidTokenByUser(String id);

  @Query("""
        SELECT t FROM Token t
        WHERE t.token = ?1
        """)
  Optional<Token> findByToken(String token);

  @Modifying
  @Query("""
        DELETE FROM Token t
        WHERE t.user.id = ?1
        """)
  void deleteAllByUser(String id);
}
