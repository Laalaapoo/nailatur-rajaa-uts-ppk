package id.ac.polstatstis.mediakampus.controller;

import id.ac.polstatstis.mediakampus.dto.AdminUserCreateDto;
import id.ac.polstatstis.mediakampus.dto.RequestStatusUpdateDto;
import id.ac.polstatstis.mediakampus.dto.UserResponseDto;
import id.ac.polstatstis.mediakampus.repository.RoleRepository;
import id.ac.polstatstis.mediakampus.repository.WorkResultRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.stream.Collectors;
import id.ac.polstatstis.mediakampus.dto.AssignmentCreateDto;
import id.ac.polstatstis.mediakampus.entity.*;
import id.ac.polstatstis.mediakampus.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final RequestRepository requestRepository;
    private final AssignmentRepository assignmentRepository;

    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final WorkResultRepository workResultRepository;

    public AdminController(UserRepository userRepository,
                           RequestRepository requestRepository,
                           AssignmentRepository assignmentRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder,
                           WorkResultRepository workResultRepository
    ) {
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
        this.assignmentRepository = assignmentRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.workResultRepository = workResultRepository;
    }

    private void assertAdmin(User u) {
        if (!u.getRole().getName().equalsIgnoreCase("ADMIN")) {
            throw new RuntimeException("Hanya ADMIN yang boleh melakukan aksi ini.");
        }
    }

    @GetMapping("/requests")
    public List<Request> getAllRequests(Authentication auth) {
        User admin = userRepository.findByEmail(auth.getName())
                .orElseThrow();
        assertAdmin(admin);
        return requestRepository.findAll();
    }

    @PutMapping("/requests/{requestId}/status")
    public Request updateStatus(
            @PathVariable Long requestId,
            @RequestBody RequestStatusUpdateDto dto,
            Authentication auth
    ) {
        User admin = userRepository.findByEmail(auth.getName())
                .orElseThrow();
        assertAdmin(admin);

        Request req = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        req.setStatus(RequestStatus.valueOf(dto.getStatus().toUpperCase()));

        if (dto.getStatus().equalsIgnoreCase("DITOLAK")) {
            req.setRejectionReason(dto.getRejectionReason());
        } else {
            req.setRejectionReason(null);
        }

        return requestRepository.save(req);
    }

    @PostMapping("/assign")
    public Assignment assignAnggota(
            @RequestBody AssignmentCreateDto dto,
            Authentication auth
    ) {
        User admin = userRepository.findByEmail(auth.getName())
                .orElseThrow();
        assertAdmin(admin);

        Request request = requestRepository.findById(dto.getRequestId())
                .orElseThrow(() -> new RuntimeException("Request not found"));

        User anggota = userRepository.findById(dto.getAnggotaId())
                .orElseThrow(() -> new RuntimeException("Anggota not found"));

        if (!anggota.getRole().getName().equalsIgnoreCase("ANGGOTA")) {
            throw new RuntimeException("User yang dipilih bukan ANGGOTA");
        }

        Assignment assignment = Assignment.builder()
                .request(request)
                .anggota(anggota)
                .assignedAt(LocalDateTime.now())
                .build();

        return assignmentRepository.save(assignment);
    }

    @GetMapping
    public String sayHello() {
        return "Hello, this endpoint requires JWT!";
    }

    @PostMapping("/users")
    public UserResponseDto createUser(@RequestBody AdminUserCreateDto dto, Authentication auth) {
        User admin = userRepository.findByEmail(auth.getName()).orElseThrow();
        assertAdmin(admin);

        String roleName = dto.getRoleName().toUpperCase();
        if (!roleName.equals("ANGGOTA") && !roleName.equals("ADMIN")) {
            throw new RuntimeException("Role harus 'ANGGOTA' atau 'ADMIN'");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role " + roleName + " not found"));

        User user = User.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(role)
                .isActive(true)
                .build();

        User savedUser = userRepository.save(user);
        return new UserResponseDto(savedUser.getUserId(), savedUser.getName(), savedUser.getEmail(), savedUser.getRole().getName());
    }

    @GetMapping("/users")
    public List<UserResponseDto> getAllUsers(
            @RequestParam(required = false) String role, // "ANGGOTA", "PEMOHON", "ADMIN"
            Authentication auth
    ) {
        User admin = userRepository.findByEmail(auth.getName()).orElseThrow();
        assertAdmin(admin);

        List<User> users = userRepository.findAll();

        if (role != null && !role.isEmpty()) {
            users = users.stream()
                    .filter(u -> u.getRole().getName().equalsIgnoreCase(role))
                    .collect(Collectors.toList());
        }

        return users.stream()
                .map(u -> new UserResponseDto(u.getUserId(), u.getName(), u.getEmail(), u.getRole().getName() + (u.isActive() ? "" : " (Nonaktif)")))
                .collect(Collectors.toList());
    }

    @PutMapping("/users/{userId}/status")
    public UserResponseDto updateUserStatus(
            @PathVariable Long userId,
            @RequestParam boolean active,
            Authentication auth
    ) {
        User admin = userRepository.findByEmail(auth.getName()).orElseThrow();
        assertAdmin(admin);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(active);
        User savedUser = userRepository.save(user);

        return new UserResponseDto(savedUser.getUserId(), savedUser.getName(), savedUser.getEmail(), savedUser.getRole().getName() + (savedUser.isActive() ? "" : " (Nonaktif)"));
    }

    @GetMapping("/assignments/{assignmentId}/results")
    public List<WorkResult> getWorkResultsForAssignment(
            @PathVariable Long assignmentId,
            Authentication auth
    ) {
        User admin = userRepository.findByEmail(auth.getName()).orElseThrow();
        assertAdmin(admin);

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        return workResultRepository.findByAssignment(assignment);
    }
}