package com.example.usermanagement.security;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;


import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{

	   @Autowired
	   private JwtUtil jwtUtil;
	

	   @Override
	   protected void doFilterInternal(HttpServletRequest request,
	                                   HttpServletResponse response,
	                                   FilterChain filterChain)
	           throws ServletException, IOException {

	       String authHeader = request.getHeader("Authorization");

	       if (authHeader == null || !authHeader.startsWith("Bearer ")) {
	           filterChain.doFilter(request, response);
	           return;
	       }

	       String token = authHeader.substring(7);

	       try {
	           String username = jwtUtil.extractUsername(token);
	           String role = jwtUtil.extractRole(token);

	           if (username != null &&
	               SecurityContextHolder.getContext().getAuthentication() == null &&
	               jwtUtil.validateToken(token)) {

	               UsernamePasswordAuthenticationToken authToken =
	                       new UsernamePasswordAuthenticationToken(
	                               username,
	                               null,
	                               List.of(new SimpleGrantedAuthority(role))
	                       );

	               SecurityContextHolder.getContext().setAuthentication(authToken);

	               System.out.println("Authentication successfully set for: " + username);
	           }

	       } catch (Exception e) {
	           System.out.println("Invalid token");
	       }

	       filterChain.doFilter(request, response);
	   }

}
