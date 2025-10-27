package id.ac.polstatstis.mediakampus.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminUserCreateDto {
    private String name;
    private String email;
    private String password;
    private String roleName; // "ANGGOTA" atau "ADMIN"
}