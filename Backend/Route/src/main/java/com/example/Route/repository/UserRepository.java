
package com.example.Route.repository;

import com.example.Route.Role;
import com.example.Route.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Find user by phone number
    Optional<User> findByPhone(String phone);

    // Check whether email already exists
    boolean existsByEmail(String email);

    // Check whether phone number already exists
    boolean existsByPhone(String phone);

    // Find users according to their role
    List<User> findByRole(Role role);

}
