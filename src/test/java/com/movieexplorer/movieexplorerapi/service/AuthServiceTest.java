package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.AuthResponseDTO;
import com.movieexplorer.movieexplorerapi.dto.RegisterRequestDTO;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.repository.UserRepository;
import com.movieexplorer.movieexplorerapi.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerCreatesUserAndReturnsToken() {
        RegisterRequestDTO request = new RegisterRequestDTO("karthik", "Karthik@Example.com", "secret123");
        User savedUser = new User("karthik", "karthik@example.com", "encoded-pass", "USER");
        savedUser.setId(5L);

        when(userRepository.existsByUsername("karthik")).thenReturn(false);
        when(userRepository.existsByEmail("karthik@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-pass");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken("karthik", 5L, "USER")).thenReturn("jwt-token");

        AuthResponseDTO response = authService.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("karthik", response.getUsername());
        assertEquals("karthik@example.com", response.getEmail());
        assertEquals("USER", response.getRole());
    }

    @Test
    void registerWithDuplicateUsernameThrowsConflict() {
        RegisterRequestDTO request = new RegisterRequestDTO("karthik", "karthik@example.com", "secret123");
        when(userRepository.existsByUsername("karthik")).thenReturn(true);

        assertThrows(ResponseStatusException.class, () -> authService.register(request));
    }
}
