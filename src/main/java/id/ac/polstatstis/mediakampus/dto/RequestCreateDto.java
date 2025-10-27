package id.ac.polstatstis.mediakampus.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class RequestCreateDto {
    private String title;
    private String description;
    private String eventTime; // ISO string, contoh "2025-10-27T14:00"


    private List<Long> divisionIds; // ID dari divisi yang dibutuhkan
}