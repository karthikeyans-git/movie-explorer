package com.movieexplorer.movieexplorerapi.service;

import com.movieexplorer.movieexplorerapi.dto.AuthResponseDTO;
import com.movieexplorer.movieexplorerapi.dto.LoginRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.RegisterRequestDTO;
import com.movieexplorer.movieexplorerapi.dto.UserProfileDTO;
import com.movieexplorer.movieexplorerapi.entity.User;
import com.movieexplorer.movieexplorerapi.repository.UserRepository;
import com.movieexplorer.movieexplorerapi.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponseDTO register(RegisterRequestDTO request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = new User(username, email, passwordEncoder.encode(request.getPassword()), "USER");
        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser.getUsername(), savedUser.getId(), savedUser.getRole());

        return new AuthResponseDTO(
                token,
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String loginId = request.getUsernameOrEmail().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginId, request.getPassword())
        );

        User user = userRepository.findByUsernameOrEmail(loginId, loginId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        String token = jwtService.generateToken(user.getUsername(), user.getId(), user.getRole());

        return new AuthResponseDTO(token, user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    public UserProfileDTO getProfile(String username) {
        User user = getUserByUsername(username);
        return new UserProfileDTO(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
