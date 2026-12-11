package ru.university.equiprent.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ручная команда для устройства салона. Пока она есть, устройство не управляется автоматически.
 * У одного автобуса — не больше одной команды на устройство.
 */
@Entity
@Table(name = "manual_overrides", uniqueConstraints = @UniqueConstraint(columnNames = { "bus_id", "actuator" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManualOverride {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActuatorType actuator;

    @Column(nullable = false)
    private boolean enabled;

    // Только для MUSIC: какой жанр включить вручную
    @Enumerated(EnumType.STRING)
    @Column(name = "music_type")
    private MusicType musicType;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
