package com.tp39.DTO;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UserCreateDTO {

    @NotBlank
    private String name;

    @NotBlank
    private String role;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 4, max = 10)
    private String password;

    private ProfileDTO profile;
    private DepartmentDTO department;
    private RoleDTO[] roles;
}
