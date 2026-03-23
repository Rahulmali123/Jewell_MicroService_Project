package com.jewell.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jewell.dto.AuthRequest;
import com.jewell.dto.AuthResponse;
import com.jewell.entity.Role;
import com.jewell.entity.User;
import com.jewell.repo.RoleRepository;
import com.jewell.repo.UserRepository;
import com.jewell.security.JwtUtil;
import com.jewell.service.AuthService;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String register(AuthRequest req) {

        userRepo.findByEmail(req.getEmail()).ifPresent(u -> {
            throw new RuntimeException("Email already exists ❌");
        });    

        Set<Role> roles = req.getRoles().stream()
                .map(r -> roleRepo.findByName(r)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + r)))
                .collect(Collectors.toSet());
        
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setName(req.getName());
        user.setRoles(roles);

        userRepo.save(user);

        return "User Registered ✅";
    }

    @Override
    public AuthResponse login(AuthRequest req) {

        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email ❌"));

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password ❌");
        }

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        String accessToken = jwtUtil.generateToken(user.getEmail(), roles);
        String refreshToken = jwtUtil.generateRefreshToken(user.getEmail());

        return new AuthResponse(
                accessToken,
                refreshToken,
                user.getEmail(),
                user.getName(),
                roles
        );
    }
}