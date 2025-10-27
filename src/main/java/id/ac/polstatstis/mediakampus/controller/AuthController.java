package id.ac.polstatstis.mediakampus.controller;

import id.ac.polstatstis.mediakampus.dto.*;
import id.ac.polstatstis.mediakampus.entity.*;
import id.ac.polstatstis.mediakampus.repository.*;
import id.ac.polstatstis.mediakampus.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping
    public String sayHello() {
        return "Hello, this endpoint requires JWT!";
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @PostMapping("/register")
    public String register(@RequestBody UserRegisterDto dto) {
        Role defaultRole = roleRepository.findByName("PEMOHON")
                .orElseThrow(() -> new RuntimeException("Default role not found"));

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(defaultRole)
                .build();

        userRepository.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public String login(@RequestBody UserLoginDto dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );
        return jwtService.generateToken(dto.getEmail());
    }
}
