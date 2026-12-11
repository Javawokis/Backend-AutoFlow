package com.javawokies.AutoFlow.entity;

import com.javawokies.AutoFlow.model.entity.Rol;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity @Table(name = "usuario")
public class Usuario {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @Column(name="nombre_completo",length=120,nullable=false) private String nombreCompleto;
 @Column(name="telefono",length=15,nullable=false) private String telefono;
 @Column(name="email",length=150,nullable=false,unique=true) private String email;
 @Column(name="password_hash",length=255,nullable=false) private String passwordHash;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="rol_id",nullable=false) private Rol rol;
 @Column(name="activo",nullable=false) private Boolean activo=true;
 @CreationTimestamp @Column(name="fecha_registro",nullable=false,updatable=false) private LocalDateTime fechaRegistro;
 public Usuario() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getNombreCompleto(){return nombreCompleto;} public void setNombreCompleto(String v){nombreCompleto=v;}
 public String getTelefono(){return telefono;} public void setTelefono(String v){telefono=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public Rol getRol(){return rol;} public void setRol(Rol v){rol=v;}
 public Boolean getActivo(){return activo;} public void setActivo(Boolean v){activo=v;}
 public LocalDateTime getFechaRegistro(){return fechaRegistro;} public void setFechaRegistro(LocalDateTime v){fechaRegistro=v;}
}
