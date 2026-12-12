package com.javawokies.AutoFlow.entity;

import com.javawokies.AutoFlow.enums.EstadoPedido;
import com.javawokies.AutoFlow.enums.MetodoPago;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="pedido")
public class Pedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="comercio_id") private Comercio comercio;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="datos_facturacion_id") private DatosFacturacion datosFacturacion;
 @Enumerated(EnumType.STRING) @Column(name="estado",nullable=false) private EstadoPedido estado=EstadoPedido.CARRITO;
 @Enumerated(EnumType.STRING) @Column(name="metodo_pago") private MetodoPago metodoPago;
 @Column(name="total",precision=10,scale=2,nullable=false) private BigDecimal total=BigDecimal.ZERO;
 @CreationTimestamp @Column(name="fecha_creacion",nullable=false,updatable=false) private LocalDateTime fechaCreacion;
 @Column(name="fecha_confirmacion") private LocalDateTime fechaConfirmacion;
 public Pedido() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public Comercio getComercio(){return comercio;} public void setComercio(Comercio v){comercio=v;}
 public DatosFacturacion getDatosFacturacion(){return datosFacturacion;} public void setDatosFacturacion(DatosFacturacion v){datosFacturacion=v;}
 public EstadoPedido getEstado(){return estado;} public void setEstado(EstadoPedido v){estado=v;}
 public MetodoPago getMetodoPago(){return metodoPago;} public void setMetodoPago(MetodoPago v){metodoPago=v;}
 public BigDecimal getTotal(){return total;} public void setTotal(BigDecimal v){total=v;}
 public LocalDateTime getFechaCreacion(){return fechaCreacion;} public void setFechaCreacion(LocalDateTime v){fechaCreacion=v;}
 public LocalDateTime getFechaConfirmacion(){return fechaConfirmacion;} public void setFechaConfirmacion(LocalDateTime v){fechaConfirmacion=v;}
}
