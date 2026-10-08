package com.libra.userService.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.libra.userService.Exception.UserServiceException;
import com.libra.userService.model.Role;
import com.libra.userService.model.Users;
import com.libra.userService.service.UserService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable long id) {
        return userService.getUser(id)
            .map(ResponseEntity::ok)
            .orElseThrow(() -> new UserServiceException("User not found"));
    }

    @GetMapping("/")
    public ResponseEntity<List<Users>> getAll() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    
    @PutMapping("/{id}/role")
    public ResponseEntity<Users> updateRole(
            @PathVariable Long id,
            @RequestParam String role,
            HttpSession session
    ) {

        Users loggedIn = (Users) session.getAttribute("user");

        if (loggedIn == null || loggedIn.getRole() != Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Role newRole = Role.valueOf(role.toUpperCase());

        return ResponseEntity.ok(userService.assignRole(id, newRole));
    }

}