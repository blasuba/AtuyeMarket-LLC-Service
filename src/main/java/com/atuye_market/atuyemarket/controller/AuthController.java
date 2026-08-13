package com.atuye_market.atuyemarket.controller;

import com.atuye_market.atuyemarket.config.jwt.JwtUtil;
import com.atuye_market.atuyemarket.dto.LoginRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService,
                          JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        var userDetails = userDetailsService.loadUserByUsername(req.getUsername());
        String token = jwtUtil.generateToken(userDetails);

        // Return BOTH the token and a user object with roles
        return ResponseEntity.ok(java.util.Map.of(
                "token", token,
                "user", java.util.Map.of(
                        "username", userDetails.getUsername(),
                        "roles", userDetails.getAuthorities().stream()
                                .map(auth -> auth.getAuthority())
                                .toList()
                )
        ));
    }
}