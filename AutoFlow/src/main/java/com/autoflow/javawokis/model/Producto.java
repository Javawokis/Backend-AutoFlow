package com.autoflow.javawokis.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 70)
    private String nombre;

    @Column(nullable = false, length = 180)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoProducto tipo;

    /** Precio sin IVA (D2). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    /** Clase de Bootstrap Icons, por ejemplo bi-rocket. */
    @Column(length = 50)
    private String icono;

    /** Texto de la etiqueta de la tarjeta, por ejemplo "Más popular". */
    @Column(length = 40)
    private String etiqueta;

    @Column(nullable = false)
    @Builder.Default
    private boolean destacado = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "producto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orden ASC")
    @Builder.Default
    private List<ProductoCaracteristica> caracteristicas = new ArrayList<>();

    /** Reemplaza las características conservando el orden recibido. */
    public void reemplazarCaracteristicas(List<String> textos) {
        caracteristicas.clear();
        if (textos == null) {
            return;
        }
        int orden = 0;
        for (String texto : textos) {
            if (texto != null && !texto.isBlank()) {
                caracteristicas.add(ProductoCaracteristica.builder()
                        .producto(this)
                        .texto(texto.trim())
                        .orden(orden++)
                        .build());
            }
        }
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
