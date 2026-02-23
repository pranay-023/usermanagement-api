package com.example.usermanagement.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

	 @Value("${jwt.access-expiration}")
	 private long accessExpiration;
	 
	 @Value("${jwt.refresh-expiration}")
	 private long refreshExpiration;
	 
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    private Key key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    public boolean validateToken(String token) {
        return !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    public String generateAccessToken(String username, String role) {
    	
    	return Jwts.builder()
    			.setSubject(username)
    			.claim("role", role)
    			.setIssuedAt(new Date())
    			.setExpiration(new Date(System.currentTimeMillis() + accessExpiration) )
    			.signWith(key,SignatureAlgorithm.HS256)
    			.compact();
    }
    
    public String generateRefreshToken(String username) {
    	return Jwts.builder()
    			.setSubject(username)
    			.claim("type", "refresh")
    			.setIssuedAt(new Date())
    			.setExpiration(new Date(System.currentTimeMillis() + refreshExpiration))
    			.signWith(key,SignatureAlgorithm.HS256)
    			.compact();
    }
    
    public long getRefreshExpiration() {
    	return refreshExpiration;
    }
    
    public boolean isRefreshToken(String token) {
    	
    	Claims claims = getClaims(token);
    	return "refresh".equals(claims.get("type"));
    }
}