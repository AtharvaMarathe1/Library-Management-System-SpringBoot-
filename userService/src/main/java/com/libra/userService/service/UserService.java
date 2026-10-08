package com.libra.userService.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.libra.userService.Exception.UserServiceException;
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
    
    public Users assignRole(Long userId, Role role) {

        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new UserServiceException("User not found"));

        user.setRole(role);

        return userRepository.save(user);
    }

}
