package com.libra.userService.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.libra.userService.model.Users;

@FeignClient(name = "user-service", url = "http://localhost:8081")
public interface UserClient {

    @GetMapping("/users/{id}")
    Users getUserById(@PathVariable("id") long id);

    @GetMapping("/users/")
    List<Users> getAllUsers();

    @PutMapping("/users/{id}/role")
    Users updateUserRole(
        @PathVariable("id") Long id,
        @RequestParam("role") String role
    );
}
