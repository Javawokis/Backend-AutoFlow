package com.javawokies.AutoFlow.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity @Table(name="resena")
public class Resena {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="usuario_id",nullable=false) private Usuario usuario;
 @Column(name="calificacion",nullable=false) private Integer calificacion;
 @Column(name="comentario",length=500,nullable=false) private String comentario;
 @Column(name="visible",nullable=false) private Boolean visible=true;
 @CreationTimestamp @Column(name="fecha",nullable=false,updatable=false) private LocalDateTime fecha;
 public Resena() {}
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Usuario getUsuario(){return usuario;} public void setUsuario(Usuario v){usuario=v;}
 public Integer getCalificacion(){return calificacion;} public void setCalificacion(Integer v){calificacion=v;}
 public String getComentario(){return comentario;} public void setComentario(String v){comentario=v;}
 public Boolean getVisible(){return visible;} public void setVisible(Boolean v){visible=v;}
 public LocalDateTime getFecha(){return fecha;} public void setFecha(LocalDateTime v){fecha=v;}
}
