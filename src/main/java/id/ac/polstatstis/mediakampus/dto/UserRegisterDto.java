package id.ac.polstatstis.mediakampus.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserRegisterDto {
    private String name;
    private String email;
    private String password;
}
