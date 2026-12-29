package com.aditya.finance.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Setter;
import lombok.Getter;

@Getter
@Setter

public class RegisterRequest {
	
	@NotBlank(message="Username is required")
	private String username;
	
    @NotBlank(message="Email is required")
    @Email(message="Invalid email")
	private String email;
    
    @NotBlank(message="Password is required")
    @Size(min =8)
	private String password;

}
