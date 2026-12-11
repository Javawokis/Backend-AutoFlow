package com.javawokies.AutoFlow.entity;

import com.javawokies.AutoFlow.model.entity.Usuario;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity @Table(name="datos_facturacion")
public class DatosFacturacion {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @Column(name="nombre_completo",length=120,nullable=false) private String nombreCompleto;
 @Column(name="email",length=150,nullable=false) private String email;
 @Column(name="uso_cfdi",length=60,nullable=false) private String usoCfdi;
 @Column(name="calle",length=150,nullable=false) private String calle;
 @Column(name="ciudad",length=80,nullable=false) private String ciudad;
 @Column(name="codigo_postal",length=5,nullable=false) private String codigoPostal;
 @CreationTimestamp @Column(name="fecha_creacion",nullable=false,updatable=false) private LocalDateTime fechaCreacion;
 public DatosFacturacion() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public String getNombreCompleto(){return nombreCompleto;} public void setNombreCompleto(String v){nombreCompleto=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getUsoCfdi(){return usoCfdi;} public void setUsoCfdi(String v){usoCfdi=v;}
 public String getCalle(){return calle;} public void setCalle(String v){calle=v;}
 public String getCiudad(){return ciudad;} public void setCiudad(String v){ciudad=v;}
 public String getCodigoPostal(){return codigoPostal;} public void setCodigoPostal(String v){codigoPostal=v;}
 public LocalDateTime getFechaCreacion(){return fechaCreacion;} public void setFechaCreacion(LocalDateTime v){fechaCreacion=v;}
}
