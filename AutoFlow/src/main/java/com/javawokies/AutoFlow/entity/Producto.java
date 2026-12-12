package com.javawokies.AutoFlow.entity;

import com.javawokies.AutoFlow.enums.Periodicidad;
import com.javawokies.AutoFlow.enums.TipoProducto;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="producto")
public class Producto {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="codigo",length=10,nullable=false,unique=true) private String codigo;
 @Enumerated(EnumType.STRING) @Column(name="tipo",nullable=false) private TipoProducto tipo;
 @Column(name="nombre",length=80,nullable=false,unique=true) private String nombre;
 @Column(name="descripcion",length=255,nullable=false) private String descripcion;
 @Column(name="precio",precision=10,scale=2,nullable=false) private BigDecimal precio;
 @Column(name="moneda",length=3,nullable=false) private String moneda="MXN";
 @Enumerated(EnumType.STRING) @Column(name="periodicidad",nullable=false) private Periodicidad periodicidad=Periodicidad.MENSUAL;
 @Column(name="icono",length=50) private String icono;
 @Column(name="destacado",nullable=false) private Boolean destacado=false;
 @Column(name="etiqueta",length=40) private String etiqueta;
 @Column(name="activo",nullable=false) private Boolean activo=true;
 @CreationTimestamp @Column(name="fecha_creacion",nullable=false,updatable=false) private LocalDateTime fechaCreacion;
 public Producto() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=v;}
 public TipoProducto getTipo(){return tipo;} public void setTipo(TipoProducto v){tipo=v;}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
 public String getDescripcion(){return descripcion;} public void setDescripcion(String v){descripcion=v;}
 public BigDecimal getPrecio(){return precio;} public void setPrecio(BigDecimal v){precio=v;}
 public String getMoneda(){return moneda;} public void setMoneda(String v){moneda=v;}
 public Periodicidad getPeriodicidad(){return periodicidad;} public void setPeriodicidad(Periodicidad v){periodicidad=v;}
 public String getIcono(){return icono;} public void setIcono(String v){icono=v;}
 public Boolean getDestacado(){return destacado;} public void setDestacado(Boolean v){destacado=v;}
 public String getEtiqueta(){return etiqueta;} public void setEtiqueta(String v){etiqueta=v;}
 public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
 public LocalDateTime getFechaCreacion(){return fechaCreacion;} public void setFechaCreacion(LocalDateTime v){fechaCreacion=v;}
}
