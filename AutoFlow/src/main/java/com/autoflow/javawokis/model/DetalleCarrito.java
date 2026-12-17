package com.autoflow.javawokis.model;

import jakarta.persistence.*;
import lombok.*;

/** Un renglón del carrito: producto y cantidad (1 a 99). Un producto aparece una sola vez por carrito. */
@Entity
@Table(name = "detalle_carrito",
        uniqueConstraints = @UniqueConstraint(columnNames = {"carrito_id", "producto_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleCarrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrito_id", nullable = false)
    private Carrito carrito;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;
}
