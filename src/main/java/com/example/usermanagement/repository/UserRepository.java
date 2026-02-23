package com.example.usermanagement.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.usermanagement.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{

	  boolean existsByEmail(String email);
	  
	  Page<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name,
			                                                                 String email,
			                                                                  Pageable pageable);
	  Optional<User> findByUsername(String username);
	  boolean existsByUsername(String username);
}
