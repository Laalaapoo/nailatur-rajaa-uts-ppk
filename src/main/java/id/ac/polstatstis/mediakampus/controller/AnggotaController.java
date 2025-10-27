package id.ac.polstatstis.mediakampus.controller;

import id.ac.polstatstis.mediakampus.dto.WorkResultCreateDto;
import id.ac.polstatstis.mediakampus.entity.*;
import id.ac.polstatstis.mediakampus.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/anggota")
public class AnggotaController {


    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final WorkResultRepository workResultRepository;

    @GetMapping
    public String sayHello() {
        return "Hello, this endpoint requires JWT!";
    }

    public AnggotaController(UserRepository userRepository,
                             AssignmentRepository assignmentRepository,
                             WorkResultRepository workResultRepository) {
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
        this.workResultRepository = workResultRepository;
    }

    private User currentAnggota(Authentication auth) {
        User u = userRepository.findByEmail(auth.getName())
                .orElseThrow();
        if (!u.getRole().getName().equalsIgnoreCase("ANGGOTA")) {
            throw new RuntimeException("Hanya ANGGOTA yang boleh melakukan aksi ini.");
        }
        return u;
    }

    @GetMapping("/assignments")
    public List<Assignment> myAssignments(
            Authentication auth,
            @RequestParam(required = false) String status
    ) {
        User anggota = currentAnggota(auth);
        List<Assignment> allAssignments = assignmentRepository.findByAnggota(anggota);

        if (status != null && !status.isEmpty()) {
            try {
                RequestStatus reqStatus = RequestStatus.valueOf(status.toUpperCase());
                return allAssignments.stream()
                        .filter(a -> a.getRequest().getStatus() == reqStatus)
                        .toList();
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Status tidak valid: " + status);
            }
        }

        return allAssignments;
    }

    @PostMapping("/result")
    public WorkResult submitResult(@RequestBody WorkResultCreateDto dto, Authentication auth) {
        User anggota = currentAnggota(auth);

        Assignment assignment = assignmentRepository.findById(dto.getAssignmentId())
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        if (!assignment.getAnggota().getUserId().equals(anggota.getUserId())) {
            throw new RuntimeException("Kamu tidak berhak submit hasil untuk assignment ini.");
        }

        WorkResult result = WorkResult.builder()
                .assignment(assignment)
                .fileUrl(dto.getFileUrl())
                .notes(dto.getNotes())
                .submittedAt(LocalDateTime.now())
                .build();

        return workResultRepository.save(result);
    }

    @GetMapping("/result")
    public List<WorkResult> myResults(Authentication auth) {
        User anggota = currentAnggota(auth);

        List<Assignment> assignments = assignmentRepository.findByAnggota(anggota);

        return assignments.stream()
                .flatMap(a -> workResultRepository.findByAssignment(a).stream())
                .toList();
    }
}