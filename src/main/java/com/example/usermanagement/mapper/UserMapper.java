package com.example.usermanagement.mapper;

import com.example.usermanagement.dto.UserRequestDTO;
import com.example.usermanagement.dto.UserResponseDTO;
import com.example.usermanagement.entity.Role;
import com.example.usermanagement.entity.User;

public class UserMapper {

    public static User toEntity(UserRequestDTO dto) {

        return User.builder()
                .username(dto.getUsername()) 
                .password(dto.getPassword())
                .name(dto.getName())
                .email(dto.getEmail())
                .role(Role.valueOf(dto.getRoles()))
                .enabled(true)
                .build();
    }

    public static UserResponseDTO toDTO(User user) {

        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRoles(user.getRole().name());

        return dto;
    }
}
