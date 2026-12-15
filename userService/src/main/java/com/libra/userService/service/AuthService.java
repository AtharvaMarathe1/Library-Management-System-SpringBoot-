package com.libra.userService.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.libra.userService.Exception.UserServiceException;
import com.libra.userService.dto.LoginDTO;
import com.libra.userService.dto.RegisterDTO;
import com.libra.userService.model.Users;
import com.libra.userService.repo.UserRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Users registerUser(RegisterDTO registerDTO) {
        userRepository.findUserByEmail(registerDTO.getEmail())
            .ifPresent(u ->  {throw new UserServiceException("Email already registered"); });

             Users user = new Users(
            registerDTO.getName(),
            registerDTO.getEmail(),
            registerDTO.getPassword(),
            registerDTO.getPhoneNo()
        );
             System.out.println(user);
        return userRepository.save(user);
    }

    /** The current saved version of a user (role or library may have changed since login). */
    public java.util.Optional<Users> reload(long id) {
        return userRepository.findById(id);
    }

    public Users login(LoginDTO loginDTO) {
        Users user = userRepository.findUserByEmail(loginDTO.getEmail())
            .orElseThrow(() -> new UserServiceException("User not found"));

        if (!user.getPassword().equals(loginDTO.getPassword())) {
            throw new UserServiceException("Invalid credentials");
        }
        return user;
    }
    
    public void logout(HttpServletRequest req) {
    	req.getSession().setAttribute("user", null);
    	req.getSession().invalidate();
    }
}