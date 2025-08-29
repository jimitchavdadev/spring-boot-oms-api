package com.infoware.assignment.service;

import com.infoware.assignment.config.AppUserDetails;
import com.infoware.assignment.dto.JwtAuthenticationResponse;
import com.infoware.assignment.dto.SignInRequest;
import com.infoware.assignment.dto.SignUpRequest;
import com.infoware.assignment.model.User;
import com.infoware.assignment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public JwtAuthenticationResponse signup(SignUpRequest request) {
        var user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        userRepository.save(user);

        var userDetails = new AppUserDetails(user);
        var jwt = jwtService.generateToken(userDetails);
        return JwtAuthenticationResponse.builder().token(jwt).build();
    }

    public JwtAuthenticationResponse signin(SignInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));

        var userDetails = new AppUserDetails(user);
        var jwt = jwtService.generateToken(userDetails);
        return JwtAuthenticationResponse.builder().token(jwt).build();
    }
}