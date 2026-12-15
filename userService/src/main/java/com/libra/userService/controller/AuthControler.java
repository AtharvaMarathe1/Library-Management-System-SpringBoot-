package com.libra.userService.controller;


import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.net.http.HttpResponse;
import java.util.List;

import org.apache.catalina.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.libra.userService.dto.LoginDTO;
import com.libra.userService.dto.RegisterDTO;
import com.libra.userService.model.Users;
import com.libra.userService.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController("/auth")
@Validated
public class AuthControler {
	
	private AuthService authService;
	
	
	public AuthControler(@Autowired AuthService authService) {
		super();
		this.authService = authService;
	}


	
	@PostMapping("/register")
	public Users register(@RequestBody @Valid RegisterDTO registerDTO,HttpServletRequest request) {
		System.out.println(registerDTO);
		Users user1 =  authService.registerUser(registerDTO);
		HttpSession session = request.getSession(true);
		session.setAttribute("user", user1);
		 System.out.println(user1);  
		return user1;
	}
	
	@PostMapping("/login")
	public Users login(@RequestBody @Valid  LoginDTO loginDTO ,HttpServletRequest request) {
		Users user1 =  authService.login(loginDTO);
		HttpSession session = request.getSession(true);
		session.setAttribute("user", user1);
		return user1;
	}

	// Ends the session started by /login or /register.
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}
		return ResponseEntity.noContent().build();
	}

	// Returns the logged-in user, or 401 when there is no session.
	// The admin UI calls this on load to restore a login.
	@GetMapping("/me")
	public ResponseEntity<Users> me(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		Users user = session == null ? null : (Users) session.getAttribute("user");
		if (user == null) {
			return ResponseEntity.status(401).build();
		}
		// Reload so a role or library change made by the admin shows up without signing in again.
		Users fresh = authService.reload(user.getId()).orElse(null);
		if (fresh == null) {
			session.invalidate();
			return ResponseEntity.status(401).build();
		}
		session.setAttribute("user", fresh);
		return ResponseEntity.ok(fresh);
	}
}
