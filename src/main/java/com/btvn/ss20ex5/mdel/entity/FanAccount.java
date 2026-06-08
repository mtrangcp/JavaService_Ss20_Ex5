package com.btvn.ss20ex5.mdel.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fan_accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FanAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;
    private String password;
    private String fullName;
    private String role; // "ROLE_FAN"
}
