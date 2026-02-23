package com.example.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;


@SpringBootApplication
@EnableMethodSecurity
public class UserManagementProjectApplication {

	
	public static void main(String[] args) {
		SpringApplication.run(UserManagementProjectApplication.class, args);
	}

}
