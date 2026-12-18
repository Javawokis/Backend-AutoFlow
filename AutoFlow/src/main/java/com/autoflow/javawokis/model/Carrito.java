package com.autoflow.javawokis.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabla carrito. Tiene un solo dueño: usuario_id (cliente con sesión) o session_id (visitante).
 * Sus renglones viven en detalle_carrito y se borran con él.
 */
@Entity
@Table(name = "carrito")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", unique = true)
    private Usuario usuario;

    @Column(name = "session_id", unique = true, length = 100)
    private String sessionId;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "carrito", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DetalleCarrito> detalles = new ArrayList<>();

    public void agregarDetalle(DetalleCarrito detalle) {
        detalle.setCarrito(this);
        detalles.add(detalle);
        actualizarFecha();
    }

    public void quitarDetalle(DetalleCarrito detalle) {
        detalles.remove(detalle);
        detalle.setCarrito(null);
        actualizarFecha();
    }

    public void actualizarFecha() {
        fechaActualizacion = LocalDateTime.now();
    }

    @PrePersist
    @PreUpdate
    void antesDeGuardar() {
        actualizarFecha();
    }
}
