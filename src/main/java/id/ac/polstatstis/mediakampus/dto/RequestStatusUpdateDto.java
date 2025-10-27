package id.ac.polstatstis.mediakampus.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RequestStatusUpdateDto {
    private String status; // "DITERIMA", "DITOLAK", "SELESAI"
    private String rejectionReason; // Opsional, diisi jika status DITOLAK
}