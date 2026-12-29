package com.aditya.finance.user.controller;

//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aditya.finance.user.entity.User;
import com.aditya.finance.user.service.UserService;

@RestController
public class TestController {

//    @Autowired
//    private UserRepository userRepository;  Old - Dependency hidden, accidentally remain null in tests, hard to test.Use below code
//    Constructor injection->
	
	private final UserService userService;
	
	public TestController(UserService userService) {
		this.userService = userService; // Dependency explicit, easy unit testing, field immutable(final), recommended by Sprint team
	}
	

    @GetMapping("/test")
    public String test() {

        
//        User user = new User();
//        user.setUsername("Aditya");
//        user.setEmail("aditya@gmail.com"); was used earlier before UserService was created
//        user.setPassword("123");

//        userRepository.save(user);

    	userService.createTestUser();
    	
        return "saved";
    }
}