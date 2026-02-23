package com.example.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequestDTO {
    
	  @NotBlank
	  private String username;
	
	   @NotBlank
	 private String password;
	
	 @NotBlank(message = "Name is mandatory")
	  private String name;
	  
	  @Email(message = "Invalid email formate")
	  @NotBlank(message = "Email is mandatory")
	  private String email;
	  
	  @NotBlank(message = "Role is mandatory")
	  private String roles;
	   
}
