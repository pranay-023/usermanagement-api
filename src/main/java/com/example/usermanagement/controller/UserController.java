package com.example.usermanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.usermanagement.dto.PaginationResponseDTO;
import com.example.usermanagement.dto.UserRequestDTO;
import com.example.usermanagement.dto.UserResponseDTO;
import com.example.usermanagement.dto.UserUpdateDTO;
import com.example.usermanagement.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private static final Logger logger =
            LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // =========================
    // CREATE USER (ADMIN)
    // =========================
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(
            @Valid @RequestBody UserRequestDTO userRequestDTO) {

        logger.info("Admin attempting to create user with username: {}",
                userRequestDTO.getUsername());

        UserResponseDTO response = userService.createUser(userRequestDTO);

        logger.info("User created successfully with id: {}", response.getId());

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // =========================
    // GET ALL USERS
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public ResponseEntity<PaginationResponseDTO<UserResponseDTO>> getAllUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        logger.info("Fetching users | page: {} | size: {} | sortBy: {} | direction: {}",
                page, size, sortBy, direction);

        return ResponseEntity.ok(
                userService.getAllUsers(keyword, page, size, sortBy, direction)
        );
    }

    // =========================
    // GET USER BY ID
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {

        logger.info("Fetching user with id: {}", id);

        return ResponseEntity.ok(userService.getUserById(id));
    }

    // =========================
    // DELETE USER (ADMIN)
    // =========================
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable long id) {

        logger.warn("Admin attempting to delete user with id: {}", id);

        userService.deleteUser(id);

        logger.info("User deleted successfully with id: {}", id);

        return ResponseEntity.ok("User deleted successfully");
    }

    // =========================
    // UPDATE USER
    // =========================
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateDTO dto) {

        logger.info("Updating user with id: {}", id);

        UserResponseDTO response = userService.updateUser(id, dto);

        logger.info("User updated successfully with id: {}", id);

        return ResponseEntity.ok(response);
    }
}