package com.javawokies.AutoFlow.entity;
import jakarta.persistence.*;
@Entity @Table(name="producto_caracteristica")
public class ProductoCaracteristica {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="producto_id",nullable=false) private Producto producto;
 @Column(name="texto",length=150,nullable=false) private String texto;
 @Column(name="orden",nullable=false) private Integer orden=0;
 public ProductoCaracteristica() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Producto getProducto(){return producto;} public void setProducto(Producto v){producto=v;}
 public String getTexto(){return texto;} public void setTexto(String v){texto=v;}
 public Integer getOrden(){return orden;} public void setOrden(Integer v){orden=v;}
}
