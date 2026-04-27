package com.tp39.DTO;

import lombok.*;


@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UserDTO {
    private String name;
    private String role;
    private ProfileDTO profile;
    private DepartmentDTO department;
    private RoleDTO[] roles;
}