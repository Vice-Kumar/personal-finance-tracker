package com.aditya.finance.user.controller;

import com.aditya.finance.user.dto.RegisterRequest;
import com.aditya.finance.user.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.validation.BindingResult;

import jakarta.validation.Valid;


@Controller
public class UserController {
	
	private final UserService userService;
	
	public UserController(UserService userService) {
		this.userService = userService;
	}
      
	@GetMapping("/register")
	public String showRegistrationPage(Model model) {
		
		model.addAttribute("registerRequest", new RegisterRequest());
		
		return "register";
				}
	
	@PostMapping("/register")
	public String registerUser(
			@Valid
			@ModelAttribute
	        RegisterRequest registerRequest,
	        BindingResult bindingResult) {
		
		if(bindingResult.hasErrors()) {
			return "register";
		}

	    userService.registerUser(registerRequest);

	    return "redirect:/login";
	}
	
}
