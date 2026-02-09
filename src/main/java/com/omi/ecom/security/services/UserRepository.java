package com.omi.ecom.security.services;

import com.omi.ecom.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Removed unused imports: jakarta.validation.constraints.NotBlank, jakarta.validation.constraints.Size, org.aspectj.weaver.loadtime.Options

public interface UserRepository extends JpaRepository<User,Integer> {

  /**
   * Finds a User entity by their userName.
   * Spring Data JPA infers the query "SELECT u FROM User u WHERE u.userName = ?1".
   */
  Optional<User> findByUserName(String username);

  /**
   * Checks for the existence of a User by their userName.
   * Must use the 'existsBy' prefix for existence checks.
   */
  boolean existsByUserName(String username);

  /**
   * Checks for the existence of a User by their email.
   * Must use the 'existsBy' prefix for existence checks.
   */
  boolean existsByEmail(String email);
}