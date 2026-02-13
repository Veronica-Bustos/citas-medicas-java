package com.veronica.citasmedicas.models;

import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "medico_hospital")
public class MedicoHospital {
    
    @Id
    @ManyToOne
    @JoinColumn(name = "id_medico", nullable = false)
    private Medico medico;
    
    @Id
    @ManyToOne
    @JoinColumn(name = "id_hospital", nullable = false)
    private Hospital hospital;
    
    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, columnDefinition = "ENUM('lunes', 'martes', 'miercoles', 'jueves', 'viernes', 'sabado', 'domingo')")
    private DiaSemana diaSemana;
    
    @Id
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;
    
    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;
    
    @Column(name = "consultorio", length = 50)
    private String consultorio;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    public enum DiaSemana {
        lunes, martes, miercoles, jueves, viernes, sabado, domingo
    }
    
    // Constructor vacío (requerido por JPA)
    public MedicoHospital() {
    }
    
    // Constructor con parámetros
    public MedicoHospital(Medico medico, Hospital hospital, DiaSemana diaSemana, LocalTime horaInicio, LocalTime horaFin, String consultorio) {
        this.medico = medico;
        this.hospital = hospital;
        this.diaSemana = diaSemana;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.consultorio = consultorio;
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Medico getMedico() {
        return medico;
    }
    
    public void setMedico(Medico medico) {
        this.medico = medico;
    }
    
    public Hospital getHospital() {
        return hospital;
    }
    
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }
    
    public DiaSemana getDiaSemana() {
        return diaSemana;
    }
    
    public void setDiaSemana(DiaSemana diaSemana) {
        this.diaSemana = diaSemana;
    }
    
    public LocalTime getHoraInicio() {
        return horaInicio;
    }
    
    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }
    
    public LocalTime getHoraFin() {
        return horaFin;
    }
    
    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }
    
    public String getConsultorio() {
        return consultorio;
    }
    
    public void setConsultorio(String consultorio) {
        this.consultorio = consultorio;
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
        MedicoHospital that = (MedicoHospital) o;
        return medico.equals(that.medico) && 
               hospital.equals(that.hospital) && 
               diaSemana == that.diaSemana && 
               horaInicio.equals(that.horaInicio);
    }

    @Override
    public int hashCode() {
        return medico.hashCode() + hospital.hashCode() + diaSemana.hashCode() + horaInicio.hashCode();
    }
    
    @Override
    public String toString() {
        return "MedicoHospital{" +
                "medico=" + medico +
                ", hospital=" + hospital +
                ", diaSemana=" + diaSemana +
                ", horaInicio=" + horaInicio +
                ", horaFin=" + horaFin +
                ", consultorio='" + consultorio + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}