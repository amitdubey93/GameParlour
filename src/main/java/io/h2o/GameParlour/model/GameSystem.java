package io.h2o.GameParlour.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Entity
@Table(name = "game_systems")
public class GameSystem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String systemName;

    @Column(nullable = false)
    private String type; // XBOX, PS, ARCADE

    @Transient
    private String typeName;

    private String currentCustomer;
    private LocalDateTime lastStartTime;

    @Column(nullable = false)
    private Double ratePerHour;

    @Column(name = "is_available", columnDefinition = "TINYINT(1)")
    private Boolean isAvailable = true;

    @Column(name = "is_enabled", columnDefinition = "TINYINT(1)")
    private Boolean isEnabled = false;

}