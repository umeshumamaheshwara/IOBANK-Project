package iocode.web.app.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import iocode.web.app.dto.requestdto.UserRequestDto;
import iocode.web.app.dto.requestdto.LoginRequestDto;
import iocode.web.app.dto.responsedto.ApiResponse;
import iocode.web.app.dto.responsedto.AuthResponseDto;
import iocode.web.app.dto.responsedto.UserResponseDto;
import iocode.web.app.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User", description = "User management APIs")
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponseDto>> register(
            @Valid @RequestBody UserRequestDto request) {

        log.info("Register request received for username: {}", request.username());

        UserResponseDto response = userService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response,
                "User registered successfully"));
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> authenticateUser(
            @Valid @RequestBody LoginRequestDto request
    ) {
        log.info("Authentication request received for username: {}", request.username());

        AuthResponseDto authResponse = userService.authenticateUser(request);

        return ResponseEntity.ok().header(HttpHeaders.AUTHORIZATION, "Bearer " + authResponse.token())
                .body(ApiResponse.success(authResponse, "Authentication successful"));
    }



}