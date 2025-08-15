package com.example.demo.Controller;

import com.example.demo.DTO.AccountDTO;
import com.example.demo.DTO.UserDTO;
import com.example.demo.Service.AuthService;
import com.example.demo.Utility.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService, JwtUtil jwtUtil) {
        this.authService = authService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/status")
    public ResponseEntity<Boolean> status(
            @CookieValue(value = "authToken", required = false) String token)
    {
        if (token != null) {
            String username = jwtUtil.extractEmail(token);
            boolean valid = jwtUtil.validateToken(token, username);
            return ResponseEntity.ok(valid);
        }
        return ResponseEntity.ok(false);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody AccountDTO accountDTO,
            HttpServletResponse response) {

        boolean authenticated = authService.verifyCredentials(accountDTO.getEmail(), accountDTO.getPassword());
        if (!authenticated) {
            return ResponseEntity.status(401).body("Invalid email or password");
        }

        String token = jwtUtil.generateToken(accountDTO.getEmail());

        ResponseCookie cookie = ResponseCookie.from("authToken", token)
                .httpOnly(true)
                .secure(true) // required for SameSite=None
                .sameSite("None") // allow cross-site requests
                .path("/")
                .maxAge(3600 * 24 * 7)
                .build();


        response.addHeader("Set-Cookie", cookie.toString());

        return ResponseEntity.ok("Login successful");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletResponse response, HttpSession session) {
        session.invalidate();

        // Overwrite cookie to expire immediately
        ResponseCookie deleteCookie = ResponseCookie.from("authToken", "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();

        response.addHeader("Set-Cookie", deleteCookie.toString());
        return ResponseEntity.ok("Logout successful");
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@RequestBody AccountDTO accountDTO) {
        authService.registerAccount(accountDTO);
        return ResponseEntity.ok("Signup successful for " + accountDTO.getEmail());
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> me(
            @CookieValue(value = "authToken", required = false) String token) {

        if (token == null) {
            return ResponseEntity.status(401).build();
        }

        String username = jwtUtil.extractEmail(token);
        if (!jwtUtil.validateToken(token, username)) {
            return ResponseEntity.status(401).build();
        }

        UserDTO userDTO = authService.getUserByEmail(username);
        return ResponseEntity.ok(userDTO);
    }
}
