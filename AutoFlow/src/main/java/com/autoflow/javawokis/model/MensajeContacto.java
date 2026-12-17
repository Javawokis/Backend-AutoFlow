package com.autoflow.javawokis.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "mensaje_contacto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MensajeContacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(name = "nombre_comercio", length = 120)
    private String nombreComercio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MotivoContacto motivo;

    @Column(nullable = false, length = 1000)
    private String mensaje;

    @Column(nullable = false)
    @Builder.Default
    private boolean atendido = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fecha;

    @PrePersist
    void alCrear() {
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}
