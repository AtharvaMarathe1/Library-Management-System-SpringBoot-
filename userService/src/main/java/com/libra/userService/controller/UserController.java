package com.libra.userService.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.libra.userService.Exception.UserServiceException;
import com.libra.userService.dto.CreateMemberDTO;
import com.libra.userService.model.Role;
import com.libra.userService.model.Users;
import com.libra.userService.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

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

    /**
     * Add a member (USER) or a LIBRARIAN, with a password they sign in with.
     * ADMIN may add either; a LIBRARIAN may only add USER members.
     */
    @PostMapping
    public ResponseEntity<Users> createMember(@RequestBody @Valid CreateMemberDTO dto, HttpSession session) {
        Users loggedIn = (Users) session.getAttribute("user");
        if (loggedIn == null || (loggedIn.getRole() != Role.ADMIN && loggedIn.getRole() != Role.LIBRARIAN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Role role = UserService.parseStaffAssignableRole(dto.getRole());
        if (loggedIn.getRole() == Role.LIBRARIAN && role != Role.USER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createMember(dto, role));
    }

    /**
     * Admin only: switch a user between USER and LIBRARIAN.
     * libraryId is required when the new role is LIBRARIAN.
     */
    @PutMapping("/{id}/role")
    public ResponseEntity<Users> updateRole(
            @PathVariable Long id,
            @RequestParam String role,
            @RequestParam(value = "libraryId", required = false) Long libraryId,
            HttpSession session
    ) {

        Users loggedIn = (Users) session.getAttribute("user");

        if (loggedIn == null || loggedIn.getRole() != Role.ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Role newRole = UserService.parseStaffAssignableRole(role);

        return ResponseEntity.ok(userService.assignRole(id, newRole, libraryId));
    }

}
