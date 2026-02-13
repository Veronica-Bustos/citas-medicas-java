package com.veronica.citasmedicas.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "medico_especialidad")
public class MedicoEspecialidad {
    
    @Id
    @ManyToOne
    @JoinColumn(name = "id_medico", nullable = false)
    private Medico medico;
    
    @Id
    @ManyToOne
    @JoinColumn(name = "id_especialidad", nullable = false)
    private Especialidad especialidad;
    
    @Column(name = "principal")
    private Boolean principal;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Constructor vacío (requerido por JPA)
    public MedicoEspecialidad() {
    }
    
    // Constructor con parámetros
    public MedicoEspecialidad(Medico medico, Especialidad especialidad, Boolean principal) {
        this.medico = medico;
        this.especialidad = especialidad;
        this.principal = principal;
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (principal == null) {
            principal = false;
        }
    }
    
    // Getters y Setters
    public Medico getMedico() {
        return medico;
    }
    
    public void setMedico(Medico medico) {
        this.medico = medico;
    }
    
    public Especialidad getEspecialidad() {
        return especialidad;
    }
    
    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }
    
    public Boolean getPrincipal() {
        return principal;
    }
    
    public void setPrincipal(Boolean principal) {
        this.principal = principal;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MedicoEspecialidad that = (MedicoEspecialidad) o;
        return medico.equals(that.medico) && especialidad.equals(that.especialidad);
    }

    @Override
    public int hashCode() {
        return medico.hashCode() + especialidad.hashCode();
    }
    
    @Override
    public String toString() {
        return "MedicoEspecialidad{" +
                "medico=" + medico +
                ", especialidad=" + especialidad +
                ", principal=" + principal +
                ", createdAt=" + createdAt +
                '}';
    }
}