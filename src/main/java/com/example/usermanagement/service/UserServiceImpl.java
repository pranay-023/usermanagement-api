package com.example.usermanagement.service;




import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import com.example.usermanagement.dto.PaginationResponseDTO;
import com.example.usermanagement.dto.UserRequestDTO;
import com.example.usermanagement.dto.UserResponseDTO;
import com.example.usermanagement.dto.UserUpdateDTO;
import com.example.usermanagement.entity.Role;
import com.example.usermanagement.entity.User;
import com.example.usermanagement.exception.EmailAlreadyExistsException;
import com.example.usermanagement.exception.UserNotFoundException;
import com.example.usermanagement.mapper.UserMapper;
import com.example.usermanagement.repository.UserRepository;
import org.slf4j.*;

@Service
public class UserServiceImpl implements UserService {
          
	private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
	     private final UserRepository userRepository;
	     private final PasswordEncoder passwordEncoder;
	     public UserServiceImpl(UserRepository userRepository,
	    		 PasswordEncoder passwordEncoder) {
	    	 
	    	 this.userRepository = userRepository;
	    	 this.passwordEncoder = passwordEncoder;
	     }
	@Override
	public UserResponseDTO createUser(UserRequestDTO dto) {
		
		if(userRepository.existsByEmail(dto.getEmail())) {
			
			throw new EmailAlreadyExistsException("Email already exists :" + dto.getEmail());
		}
		 User user = UserMapper.toEntity(dto);
		 user.setPassword(passwordEncoder.encode(dto.getPassword()));
		 User savedUser = userRepository.save(user);
		return UserMapper.toDTO(savedUser);
	}

	@Override
	public PaginationResponseDTO<UserResponseDTO> getAllUsers(
	        String keyword,
	        int page,
	        int size,
	        String sortBy,
	        String direction) {

	    Sort sort = direction.equalsIgnoreCase("asc")
	            ? Sort.by(sortBy).ascending()
	            : Sort.by(sortBy).descending();

	    Pageable pageable = PageRequest.of(page, size, sort);

	    Page<User> userPage;

	    if (keyword == null || keyword.trim().isEmpty()) {
	        userPage = userRepository.findAll(pageable);
	    } else {
	        userPage = userRepository
	                .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
	                        keyword,
	                        keyword,
	                        pageable);
	    }

	    List<UserResponseDTO> userDTOList = userPage.getContent()
	            .stream()
	            .map(UserMapper::toDTO)
	            .toList();

	    return new PaginationResponseDTO<>(
	            userDTOList,
	            userPage.getNumber(),
	            userPage.getSize(),
	            userPage.getTotalElements(),
	            userPage.getTotalPages(),
	            userPage.isLast()
	    );
	}


	@Override
	public UserResponseDTO getUserById(Long id) {

	    User user = userRepository.findById(id)
	            .orElseThrow(() ->
	                    new UserNotFoundException("User not found with id: " + id));

	    return UserMapper.toDTO(user);
	}

	@Override
	public void deleteUser(Long id) {
		if(!userRepository.existsById(id)) {
			
			throw new UserNotFoundException("User not found with id:" + id);
		}
		
		userRepository.deleteById(id);
	}
	
	
	@Override
	public UserResponseDTO updateUser(Long id, UserUpdateDTO dto) {

	
		//target user
	    User existingUser = userRepository.findById(id)
	            .orElseThrow(() ->
	                    new UserNotFoundException("User not found with id: " + id));
	    
		// get logged in user
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String loggedUsername = authentication.getName();
		User loggedInUser = userRepository.findByUsername(loggedUsername)
				.orElseThrow( () -> new RuntimeException("Logged in user not found"));
		
		//ownerShip check
		if(loggedInUser.getRole() == Role.ROLE_USER && !loggedInUser.getId().equals(id)) {
			throw new AccessDeniedException("You can update only your own peofile");
		}
	    if(dto.getEmail() != null && !dto.getEmail().equals(existingUser.getEmail()) && 
	    		                       userRepository.existsByEmail(dto.getEmail())) {
	    	throw new EmailAlreadyExistsException("Email already Exists :"+dto.getEmail());
	    }
       
	     
	       if(dto.getName() != null) {
	    existingUser.setName(dto.getName());
	       }
	       
	       if(dto.getEmail() != null) {
	    existingUser.setEmail(dto.getEmail());
	       }
	       
	       //Only admin can change the role
	       if(dto.getRoles() != null) {
	    	   if(loggedInUser.getRole() != Role.ROLE_ADMIN) {
	    		   throw new AccessDeniedException("Only admin can change the roles");
	    	   }
	    	   existingUser.setRole(Role.valueOf(dto.getRoles().toUpperCase()));  
	       }
	    

	    User updatedUser = userRepository.save(existingUser);

	    return UserMapper.toDTO(updatedUser);
	}
	

}
