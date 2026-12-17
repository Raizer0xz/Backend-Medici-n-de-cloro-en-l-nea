package com.example.medicion_cloro_api.medicion;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/** Registro de cambios de solo inserción desde la aplicación. */
@Entity
@Immutable
@Table(name = "medicion_revisiones", indexes = @Index(name = "idx_revision_medicion", columnList = "medicion_id, id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MedicionRevision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "medicion_id", nullable = false, updatable = false)
    private Long medicionId;
    @Column(name = "punto_anterior_id", nullable = false, updatable = false)
    private Long puntoAnteriorId;
    @Column(name = "punto_posterior_id", updatable = false)
    private Long puntoPosteriorId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private Tipo tipo;
    @Column(nullable = false, length = 180, updatable = false)
    private String actor;
    @Column(name = "fecha_utc", nullable = false, updatable = false)
    private LocalDateTime fechaUtc;
    @Column(name = "anterior_json", nullable = false, columnDefinition = "TEXT", updatable = false)
    private String anteriorJson;
    @Column(name = "posterior_json", columnDefinition = "TEXT", updatable = false)
    private String posteriorJson;

    public enum Tipo { EDICION, ELIMINACION }

    MedicionRevision(Long medicionId, Long puntoAnteriorId, Long puntoPosteriorId, Tipo tipo,
                     String actor, String anteriorJson, String posteriorJson) {
        this.medicionId = medicionId;
        this.puntoAnteriorId = puntoAnteriorId;
        this.puntoPosteriorId = puntoPosteriorId;
        this.tipo = tipo;
        this.actor = actor;
        this.fechaUtc = LocalDateTime.now(java.time.ZoneOffset.UTC);
        this.anteriorJson = anteriorJson;
        this.posteriorJson = posteriorJson;
    }
}
