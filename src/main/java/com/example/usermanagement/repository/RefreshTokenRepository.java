package com.example.usermanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.usermanagement.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	   Optional<RefreshToken> findByToken(String token);
	   
	   void deleteBytoken(String token);
	   
	   void deleteByUserUsername(String username);
}
