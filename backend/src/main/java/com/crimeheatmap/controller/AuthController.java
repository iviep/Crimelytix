
package com.crimeheatmap.controller;

import com.crimeheatmap.model.User;
import com.crimeheatmap.repository.UserRepository;
import com.crimeheatmap.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        if (email == null || password == null) return ResponseEntity.badRequest().body(Map.of("error", "email and password required"));

        if (userRepository.findByEmail(email).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already in use"));
        }
        User u = new User();
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole("USER");
        userRepository.save(u);
        return ResponseEntity.ok(Map.of("message", "registered"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");
        Optional<User> ou = userRepository.findByEmail(email);
        if (ou.isEmpty()) return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        User u = ou.get();
        if (!passwordEncoder.matches(password, u.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "invalid credentials"));
        }
        String token = jwtUtil.generateToken(u.getId(), u.getRole());
        return ResponseEntity.ok(Map.of("token", token, "role", u.getRole()));
    }

    @PostMapping("/forgot")
    public ResponseEntity<?> forgot(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        Optional<User> ou = userRepository.findByEmail(email);
        if (ou.isEmpty()) return ResponseEntity.ok(Map.of("message", "If user exists, reset token generated"));
        User u = ou.get();
        String token = UUID.randomUUID().toString();
        u.setResetToken(token);
        userRepository.save(u);
        // NOTE: in production send token via email. Here we return it for demo.
        return ResponseEntity.ok(Map.of("resetToken", token));
    }

    @PostMapping("/reset")
    public ResponseEntity<?> reset(@RequestBody Map<String, String> body) {
        String token = body.get("token");
        String newPass = body.get("password");
        Optional<User> ou = userRepository.findByResetToken(token);
        if (ou.isEmpty()) return ResponseEntity.badRequest().body(Map.of("error", "Invalid token"));
        User u = ou.get();
        u.setPassword(passwordEncoder.encode(newPass));
        u.setResetToken(null);
        userRepository.save(u);
        return ResponseEntity.ok(Map.of("message", "password updated"));
    }
}
