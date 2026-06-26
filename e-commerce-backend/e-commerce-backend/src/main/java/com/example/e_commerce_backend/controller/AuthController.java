package com.example.e_commerce_backend.controller;

import com.example.e_commerce_backend.dto.AuthRequest;
import com.example.e_commerce_backend.dto.AuthResponse;
import com.example.e_commerce_backend.dto.RegisterRequest;
import com.example.e_commerce_backend.dto.TokenRefreshRequest;
import com.example.e_commerce_backend.entity.RefreshToken;
import com.example.e_commerce_backend.entity.User;
import com.example.e_commerce_backend.repository.UserRepository;
import com.example.e_commerce_backend.security.JwtService;
import com.example.e_commerce_backend.service.RefreshTokenService;
import com.example.e_commerce_backend.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegisterRequest request) {
        User user = userService.registerUser(
                request.getName(),
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity.ok("User registered successfully! Please log in to continue.");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        Authentication auth = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
        authenticationManager.authenticate(auth);

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        String accessToken = jwtService.generateToken(userDetails);

        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());

        return ResponseEntity.ok(new AuthResponse(accessToken, refreshToken.getToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody TokenRefreshRequest request) {

        return refreshTokenService.findByToken(request.getRefreshToken())
                .map(refreshTokenService::verifyExpiration)
                .map(refreshToken -> {


                    var user = userRepository.findById(refreshToken.getUserId())
                            .orElseThrow(() -> new RuntimeException("User not found"));

                    UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
                    String newAccessToken = jwtService.generateToken(userDetails);

                    return ResponseEntity.ok(
                            new AuthResponse(newAccessToken, request.getRefreshToken())
                    );
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }


}
