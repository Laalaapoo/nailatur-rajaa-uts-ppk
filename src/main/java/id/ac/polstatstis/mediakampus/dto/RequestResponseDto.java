package id.ac.polstatstis.mediakampus.dto;

import lombok.Builder;
import lombok.Getter;
import java.util.List;

@Getter
@Builder
public class RequestResponseDto {
    private Long id;
    private String title;
    private String description;
    private String eventTime;
    private String status;
    private String pemohonEmail;


    private String rejectionReason; // Tampilkan alasan jika ditolak
    private List<String> divisions; // Tampilkan divisi yang terkait
}