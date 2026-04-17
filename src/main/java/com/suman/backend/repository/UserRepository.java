package com.suman.backend.repository;

import com.suman.backend.entity.User;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * This interface represents the repository that will manage the persistence of the user entity. It
 * extends the JpaRepository interface provided by Spring Data JPA.
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> , JpaSpecificationExecutor<User> {

  @Query("SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END FROM User u WHERE u.email = ?1")
  boolean existsByEmail(String email);

  @Query("select u.profileImagePath from User u where u.id = :id")
  Optional<String> findProfileImagePathById(@Param("id") String id);

  @Query("SELECT u FROM User u WHERE u.email = ?1")
  Optional<User> findByEmail(String email);
  @Query("SELECT u FROM User u WHERE u.role= 'ROLE_USER'")
  List<User> findAllUsers();

  @Query("SELECT u FROM User u WHERE u.role = 'ROLE_USER' AND u.accountNonLocked = FALSE")
  List<User> findLockedUsers();

  @Query("SELECT u FROM User u WHERE u.role = 'ROLE_USER' AND u.accountNonLocked = TRUE")
  List<User> findUnlockedUsers();


}
