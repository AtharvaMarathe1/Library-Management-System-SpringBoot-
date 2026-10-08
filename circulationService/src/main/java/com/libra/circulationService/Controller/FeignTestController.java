package com.libra.circulationService.Controller;

import org.springframework.web.bind.annotation.*;

import com.libra.circulationService.DTO.UserDto;
import com.libra.circulationService.client.UserClient;


@RestController
@RequestMapping("/feign-test")
public class FeignTestController {

    private final UserClient userClient;

    public FeignTestController(UserClient userClient) {
        this.userClient = userClient;
    }

    @GetMapping("/user/{id}")
    public UserDto testFeign(@PathVariable long id) {
        return userClient.getUserById(id);
    }
}
