package com.javawokies.AutoFlow.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity @Table(name="comercio")
public class Comercio {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @Column(name="nombre",length=120,nullable=false) private String nombre;
 @Column(name="giro",length=80) private String giro;
 @Column(name="plataforma_ecommerce",length=50) private String plataformaEcommerce;
 @Column(name="pais",length=2,nullable=false) private String pais="MX";
 @Column(name="ciudad",length=80) private String ciudad;
 @CreationTimestamp @Column(name="fecha_creacion",nullable=false,updatable=false) private LocalDateTime fechaCreacion;
 public Comercio() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
 public String getGiro(){return giro;} public void setGiro(String v){giro=v;}
 public String getPlataformaEcommerce(){return plataformaEcommerce;} public void setPlataformaEcommerce(String v){plataformaEcommerce=v;}
 public String getPais(){return pais;} public void setPais(String v){pais=v;}
 public String getCiudad(){return ciudad;} public void setCiudad(String v){ciudad=v;}
 public LocalDateTime getFechaCreacion(){return fechaCreacion;} public void setFechaCreacion(LocalDateTime v){fechaCreacion=v;}
}
