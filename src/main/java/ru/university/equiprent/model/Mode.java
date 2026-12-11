package ru.university.equiprent.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Режим работы салона: целевые значения микроклимата и музыка.
 * Один режим может использоваться несколькими автобусами.
 */
@Entity
@Table(name = "modes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_type", nullable = false, unique = true)
    private ModeType modeType;

    @Enumerated(EnumType.STRING)
    @Column(name = "music_type")
    private MusicType musicType;

    @Column(name = "target_temp")
    private Double targetTemp;

    @Column(name = "target_humidity")
    private Double targetHumidity;

    @Column(name = "target_co2")
    private Double targetCo2;

    @Column(name = "target_light")
    private Double targetLight;
}
