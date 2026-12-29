package com.aditya.finance.user.service;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.aditya.finance.user.dto.RegisterRequest;
import com.aditya.finance.user.entity.User;
import com.aditya.finance.user.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
	
	public User createTestUser() {
		
		User user = new User();
		
		user.setUsername("Srivastava");
		user.setEmail("Srivastava@gmail.com");
		user.setPassword("1233");
		
		return userRepository.save(user);
	}

	public User registerUser(
	        RegisterRequest request) {
		
		

	    User user = new User();

	    user.setUsername(
	            request.getUsername());

	    user.setEmail(
	            request.getEmail());

	    user.setPassword(
	    		passwordEncoder.encode(
	            request.getPassword()));
	    
	    if (userRepository.findByEmail(
	            request.getEmail()).isPresent()) {

	        throw new RuntimeException(
	                "Email already exists");
	    }
	    if(userRepository.findByUsername(
	            request.getUsername()).isPresent()) {


	        throw new RuntimeException(
	                "Username already exists");// show friendly error
	    }

	    return userRepository.save(user);
	}
	 

}
