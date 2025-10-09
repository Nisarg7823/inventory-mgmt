package com.inventory.order.repository;

import com.inventory.order.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsersRepository extends JpaRepository<Users, String> {
    
    // Find user by username
    Optional<Users> findByUsername(String username);
    
    // Find all enabled users
    List<Users> findByEnabledTrue();
    
    // Find all disabled users
    List<Users> findByEnabledFalse();
    
    // Check if user exists by username
    boolean existsByUsername(String username);
    
    // Find users by enabled status
    List<Users> findByEnabled(Boolean enabled);
    
    // Find users by username containing the specified text
    List<Users> findByUsernameContainingIgnoreCase(String username);
    
    // Find users by username starting with the specified text
    List<Users> findByUsernameStartingWithIgnoreCase(String username);
}



