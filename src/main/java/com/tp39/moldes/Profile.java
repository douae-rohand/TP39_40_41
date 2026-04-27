package com.tp39.moldes;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String address;
    private String phone;

    @OneToOne(mappedBy = "profile")
    @JsonIgnore  // évite la boucle infinie User → Profile → User → ...
    private User user;
}
