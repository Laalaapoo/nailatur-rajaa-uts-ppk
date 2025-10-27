package id.ac.polstatstis.mediakampus.controller;

import id.ac.polstatstis.mediakampus.dto.RequestCreateDto;
import id.ac.polstatstis.mediakampus.dto.RequestResponseDto;
import id.ac.polstatstis.mediakampus.entity.Request;
import id.ac.polstatstis.mediakampus.entity.RequestStatus;
import id.ac.polstatstis.mediakampus.entity.User;
import id.ac.polstatstis.mediakampus.entity.Division;
import id.ac.polstatstis.mediakampus.repository.RequestRepository;
import id.ac.polstatstis.mediakampus.repository.UserRepository;
import id.ac.polstatstis.mediakampus.repository.DivisionRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/pemohon")
public class PemohonController {

    private final UserRepository userRepository;
    private final RequestRepository requestRepository;
    private final DivisionRepository divisionRepository;

    @GetMapping
    public String sayHello() {
        return "Hello, this endpoint requires JWT!";
    }

    public PemohonController(UserRepository userRepository,
                             RequestRepository requestRepository,
                             DivisionRepository divisionRepository) {
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
        this.divisionRepository = divisionRepository;
    }

    @PostMapping("/request")
    public RequestResponseDto createRequest(@RequestBody RequestCreateDto dto, Authentication auth) {

        User currentUser = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!currentUser.getRole().getName().equalsIgnoreCase("PEMOHON")) {
            throw new RuntimeException("Hanya PEMOHON yang boleh membuat request liputan.");
        }

        List<Division> divisions = divisionRepository.findAllById(dto.getDivisionIds());
        if (divisions.isEmpty() && (dto.getDivisionIds() != null && !dto.getDivisionIds().isEmpty())) {
            throw new RuntimeException("Satu atau lebih Division ID tidak valid.");
        }

        Request req = Request.builder()
                .pemohon(currentUser)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .eventTime(LocalDateTime.parse(dto.getEventTime()))
                .status(RequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .divisions(new HashSet<>(divisions))
                .build();

        Request saved = requestRepository.save(req);

        return mapRequestToDto(saved);
    }

    @GetMapping("/request")
    public List<RequestResponseDto> myRequests(Authentication auth) {
        User currentUser = userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Request> list = requestRepository.findByPemohon(currentUser);

        return list.stream().map(this::mapRequestToDto).toList();
    }

    private RequestResponseDto mapRequestToDto(Request r) {
        List<String> divisionNames = r.getDivisions().stream()
                .map(Division::getName)
                .collect(Collectors.toList());

        return RequestResponseDto.builder()
                .id(r.getRequestId())
                .title(r.getTitle())
                .description(r.getDescription())
                .eventTime(r.getEventTime().toString())
                .status(r.getStatus().name())
                .pemohonEmail(r.getPemohon().getEmail())
                .rejectionReason(r.getRejectionReason())
                .divisions(divisionNames)
                .build();
    }
}