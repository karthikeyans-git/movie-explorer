package com.movieexplorer.movieexplorerapi.controller;

import com.movieexplorer.movieexplorerapi.dto.AuthResponseDTO;
import com.movieexplorer.movieexplorerapi.dto.LoginRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.RegisterRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.UserProfileDTO;
import com.movieexplorer.movieexplorerapi.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        AuthResponseDTO response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserProfileDTO currentUser(Principal principal) {
        return authService.getProfile(principal.getName());
    }
}
