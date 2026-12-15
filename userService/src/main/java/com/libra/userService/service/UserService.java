package com.libra.userService.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.libra.userService.dto.CreateMemberDTO;
import com.libra.userService.model.Role;
import com.libra.userService.model.Users;
import com.libra.userService.repo.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<Users> getUser(long id) {
        return userRepository.findById(id);
    }

    public List<Users> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<Users> getUserByEmail(String email) {
        return userRepository.findUserByEmail(email);
    }

    /**
     * Turns "user"/"librarian" into a Role. There is exactly one ADMIN
     * (created by AdminSeeder), so ADMIN is never accepted here.
     */
    public static Role parseStaffAssignableRole(String role) {
        Role r;
        try {
            r = Role.valueOf(role.trim().toUpperCase());
        } catch (RuntimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be USER or LIBRARIAN");
        }
        if (r == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "There can only be one admin");
        }
        return r;
    }

    /** Staff adding a member or librarian. A librarian must be given one library. */
    public Users createMember(CreateMemberDTO dto, Role role) {
        if (userRepository.findUserByEmail(dto.getEmail().trim()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (role == Role.LIBRARIAN && dto.getLibraryId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose the library this librarian works at");
        }
        Users user = new Users(dto.getName().trim(), dto.getEmail().trim(), dto.getPassword(), dto.getPhoneNo());
        user.setRole(role);
        user.setLibraryId(role == Role.LIBRARIAN ? dto.getLibraryId() : null);
        return userRepository.save(user);
    }

    /**
     * Admin switching someone between USER and LIBRARIAN. A librarian works at
     * exactly one library: libraryId is required for LIBRARIAN (and replaces any
     * previous library); switching back to USER clears it.
     */
    public Users assignRole(Long userId, Role role, Long libraryId) {

        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The admin's role cannot be changed");
        }
        if (role == Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "There can only be one admin");
        }
        if (role == Role.LIBRARIAN && libraryId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose the library this librarian works at");
        }

        user.setRole(role);
        user.setLibraryId(role == Role.LIBRARIAN ? libraryId : null);

        return userRepository.save(user);
    }

}
