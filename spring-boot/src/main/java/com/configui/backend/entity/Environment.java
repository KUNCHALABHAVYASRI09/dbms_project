package com.configui.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "environment")
@Getter @Setter
public class Environment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "environment_id")
    private Long environmentId;

    @Column(name = "environment_code", nullable = false, unique = true, length = 20)
    private String environmentCode;

    @Column(name = "environment_name", nullable = false, length = 80)
    private String environmentName;

    @Column(name = "risk_level", nullable = false, length = 20)
    private String riskLevel;
}
