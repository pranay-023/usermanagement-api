package com.example.usermanagement.service;



import com.example.usermanagement.dto.PaginationResponseDTO;
import com.example.usermanagement.dto.UserRequestDTO;
import com.example.usermanagement.dto.UserResponseDTO;
import com.example.usermanagement.dto.UserUpdateDTO;



public interface UserService {

	   UserResponseDTO createUser(UserRequestDTO requestDTO);
	   
	   PaginationResponseDTO<UserResponseDTO> getAllUsers(String keywordint ,int page, int size, String sortBy, String direction);
	   
	   UserResponseDTO getUserById(Long id);
	   
	   void deleteUser(Long id);
	   
	   UserResponseDTO updateUser(Long id, UserUpdateDTO dto);
}
