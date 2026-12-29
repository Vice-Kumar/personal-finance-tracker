package com.aditya.finance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
public class SecurityConfig {
	
	@Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(
	        HttpSecurity http) throws Exception {

	    http
	        .authorizeHttpRequests(auth -> auth

	            // Public pages: No login required
	            .requestMatchers(
	                "/register",
	                "/login",
	                "/css/**",
	                "/js/**",
	                "/images/**"
	            ).permitAll()

	            // Everything else requires login
	            .anyRequest().authenticated()
	        )

	        .formLogin(form -> form
	            .loginPage("/login")
	            .defaultSuccessUrl("/dashboard", true)
	            .permitAll()
	        )

	        .logout(logout -> logout
	            .logoutSuccessUrl("/login?logout")
	            .permitAll()
	        );

	    return http.build();
	}
}