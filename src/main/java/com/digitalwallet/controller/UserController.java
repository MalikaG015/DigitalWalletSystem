package com.digitalwallet.controller;

import com.digitalwallet.dto.request.CreateUserRequest;
import com.digitalwallet.dto.response.UserResponse;
import com.digitalwallet.mapper.UserMapper;
import com.digitalwallet.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User registration endpoints")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register user", description = "Create a new user account with wallet")
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userMapper.toResponse(userService.createUser(
                request.getEmail(),
                request.getFirstName(),
                request.getLastName(),
                request.getCurrency(),
                request.getPassword()
        ));
    }
}
