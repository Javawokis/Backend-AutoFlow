package com.javawokies.AutoFlow.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity @Table(name="mensaje_contacto")
public class MensajeContacto {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="nombre",length=120,nullable=false) private String nombre;
 @Column(name="email",length=150,nullable=false) private String email;
 @Column(name="nombre_comercio",length=120) private String nombreComercio;
 @Column(name="motivo",length=80,nullable=false) private String motivo;
 @Column(name="mensaje",length=1000,nullable=false) private String mensaje;
 @Column(name="acepta_privacidad",nullable=false) private Boolean aceptaPrivacidad=false;
 @Column(name="atendido",nullable=false) private Boolean atendido=false;
 @CreationTimestamp @Column(name="fecha",nullable=false,updatable=false) private LocalDateTime fecha;
 public MensajeContacto() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getNombre(){return nombre;} public void setNombre(String v){nombre=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getNombreComercio(){return nombreComercio;} public void setNombreComercio(String v){nombreComercio=v;}
 public String getMotivo(){return motivo;} public void setMotivo(String v){motivo=v;}
 public String getMensaje(){return mensaje;} public void setMensaje(String v){mensaje=v;}
 public Boolean getAceptaPrivacidad(){return aceptaPrivacidad;} public void setAceptaPrivacidad(Boolean v){aceptaPrivacidad=v;}
 public Boolean getAtendido(){return atendido;} public void setAtendido(Boolean v){atendido=v;}
 public LocalDateTime getFecha(){return fecha;} public void setFecha(LocalDateTime v){fecha=v;}
}
