package com.example.usermanagement.service;


import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.usermanagement.entity.User;
import com.example.usermanagement.repository.UserRepository;


@Service
public class CustomUserDetailsService implements UserDetailsService {

	
	 private final UserRepository repository;
	 
	 public CustomUserDetailsService(UserRepository repository) {
		 
		 this.repository = repository;
	 }
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		
		 User user = repository.findByUsername(username)
				        .orElseThrow( () ->
				           new UsernameNotFoundException("User Not Found :"+username));
		 System.out.println("Loaded user: " + user.getUsername() + ", role: " + user.getRole());
		return new org.springframework.security.core.userdetails
				     .User(user.getUsername(),
				    		 user.getPassword(),
				    		  List.of(new SimpleGrantedAuthority(user.getRole().name()))
				    						   
				    						   );
	}

}
