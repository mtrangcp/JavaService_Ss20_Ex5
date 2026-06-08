package com.btvn.ss20ex5.mdel.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "auth_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 512, nullable = false)
    private String refreshTokenValue;

    private boolean isRevoked;
    private boolean isExpired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fan_id")
    private FanAccount fanAccount;
}
