package com.tp39.controllers;

import com.tp39.DTO.UserCreateDTO;
import com.tp39.DTO.UserDTO;
import com.tp39.moldes.Department;
import com.tp39.moldes.Role;
import com.tp39.moldes.User;
import com.tp39.repository.DepartmentRepository;
import com.tp39.service.UserService;
import com.tp39.repository.RoleRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired private UserService userService;
    @Autowired private ModelMapper modelMapper;
    @Autowired private RoleRepository roleRepository;
    @Autowired private DepartmentRepository departmentRepository;

    private UserDTO convertToDTO(User user) {
        return modelMapper.map(user, UserDTO.class);
    }

    @GetMapping
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers()
                .stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable int id) {
        return ResponseEntity.ok(convertToDTO(userService.getUserById(id)));
    }

    //Une seule méthode POST — ancienne supprimée
    @PostMapping
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserCreateDTO userCreateDTO) {

        // 1. Map DTO → Entity
        User user = modelMapper.map(userCreateDTO, User.class);

        // 2. Lier bidirectionnellement le profile
        if (user.getProfile() != null) {
            user.getProfile().setUser(user);
        }

        // 3. Récupérer le département existant depuis la BD
        if (userCreateDTO.getDepartment() != null) {
            Department department = departmentRepository
                    .findByName(userCreateDTO.getDepartment().getName())
                    .orElseThrow(() -> new RuntimeException(
                            "Department not found: " + userCreateDTO.getDepartment().getName()));
            user.setDepartment(department);
        }

        // 4. Récupérer les rôles existants depuis la BD
        if (userCreateDTO.getRoles() != null) {
            List<Role> persistedRoles = Arrays.stream(userCreateDTO.getRoles())
                    .map(r -> roleRepository.findByName(r.getName())
                            .orElseThrow(() -> new RuntimeException(
                                    "Role not found: " + r.getName())))
                    .collect(Collectors.toList());
            user.setRoles(persistedRoles);
        }

        // 5. Sauvegarder et retourner le DTO
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(created));
    }

    @PostMapping("/with-profile")
    public ResponseEntity<UserDTO> createUserWithProfile(@RequestBody User user) {
        User created = userService.createUserWithProfile(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable int id,
                                              @Valid @RequestBody User user) {
        return ResponseEntity.ok(convertToDTO(userService.updateUser(id, user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/name")
    public ResponseEntity<List<UserDTO>> findUsersByName(@RequestParam String name) {
        List<UserDTO> dtos = userService.findUsersByName(name)
                .stream().map(this::convertToDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/search/role")
    public ResponseEntity<List<UserDTO>> findUsersByRole(@RequestParam String role) {
        List<UserDTO> dtos = userService.findUsersByRole(role)
                .stream().map(this::convertToDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/search/email")
    public ResponseEntity<UserDTO> findUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(convertToDTO(userService.findUserByEmail(email)));
    }
}