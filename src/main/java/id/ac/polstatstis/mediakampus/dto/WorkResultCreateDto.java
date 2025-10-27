package id.ac.polstatstis.mediakampus.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkResultCreateDto {
    private Long assignmentId;
    private String fileUrl;
    private String notes;
}
