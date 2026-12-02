package com.smashcourt.pos.controller;

import com.smashcourt.pos.dto.PosDtos.*;
import com.smashcourt.pos.entity.AppUserEntity;
import com.smashcourt.pos.repository.AppUserRepository;
import com.smashcourt.pos.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AppUserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final boolean allowQuickLogin;

    public AuthController(
            AppUserRepository userRepo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${app.allow-quick-login:true}") boolean allowQuickLogin
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.allowQuickLogin = allowQuickLogin;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        AppUserEntity user = userRepo
                .findByEmailIgnoreCaseOrEmployeeCodeIgnoreCase(req.identifier().trim(), req.identifier().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!user.isActive() || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return toAuthResponse(user);
    }

    @PostMapping("/quick-login")
    public AuthResponse quickLogin(@Valid @RequestBody QuickLoginRequest req) {
        if (!allowQuickLogin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Quick login is disabled");
        }
        AppUserEntity user = userRepo.findFirstByRoleAndActiveTrue(req.role())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No active user for role"));
        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(AppUserEntity user) {
        String token = jwtService.generateToken(
                user.getId().toString(),
                user.getName(),
                user.getEmployeeCode(),
                user.getRole()
        );
        return new AuthResponse(
                token,
                new UserDto(user.getId(), user.getName(), user.getEmployeeCode(), user.getEmail(), user.getRole())
        );
    }
}
