package com.javawokies.AutoFlow.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity @Table(name="detalle_pedido")
public class DetallePedido {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="pedido_id",nullable=false) private Pedido pedido;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="producto_id",nullable=false) private Producto producto;
 @Column(name="cantidad",nullable=false) private Integer cantidad=1;
 @Column(name="precio_unitario",precision=10,scale=2,nullable=false) private BigDecimal precioUnitario;
 public DetallePedido() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Pedido getPedido(){return pedido;} public void setPedido(Pedido v){pedido=v;}
 public Producto getProducto(){return producto;} public void setProducto(Producto v){producto=v;}
 public Integer getCantidad(){return cantidad;} public void setCantidad(Integer v){cantidad=v;}
 public BigDecimal getPrecioUnitario(){return precioUnitario;} public void setPrecioUnitario(BigDecimal v){precioUnitario=v;}
}
