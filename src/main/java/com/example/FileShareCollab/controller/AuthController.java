package com.example.FileShareCollab.controller;

import com.example.FileShareCollab.dto.authDto.AuthenticationResponse;
import com.example.FileShareCollab.dto.authDto.RefreshTokenDto;
import com.example.FileShareCollab.dto.authDto.RegisterRequestDto;
import com.example.FileShareCollab.dto.userDto.UserDto;
import com.example.FileShareCollab.service.jwt.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(@RequestBody RegisterRequestDto registerRequestDto) {
        return ResponseEntity.ok(authService.registerUser(registerRequestDto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody RegisterRequestDto registerRequestDto) {
        return ResponseEntity.ok(authService.loginUser(registerRequestDto));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(@RequestBody RefreshTokenDto refreshTokenDto) {
        return ResponseEntity.ok(authService.refreshToken(refreshTokenDto.refreshToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser() {
        return ResponseEntity.ok(authService.getCurrentUser());
    }

}
