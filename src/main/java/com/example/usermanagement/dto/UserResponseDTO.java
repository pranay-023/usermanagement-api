package com.example.usermanagement.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;


@JsonPropertyOrder({"id", "name", "email", "roles"})
@Data
public class UserResponseDTO {

	private Long id;
	private String name;
	private String email;
	private String roles;
	  
}
