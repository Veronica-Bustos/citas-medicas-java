package com.veronica.citasmedicas.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "citas")
public class Cita {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cita")
    private Integer idCita;
    
    @ManyToOne
    @JoinColumn(name = "id_paciente", nullable = false)
    private Paciente paciente;
    
    @ManyToOne
    @JoinColumn(name = "id_medico", nullable = false)
    private Medico medico;
    
    @ManyToOne
    @JoinColumn(name = "id_hospital", nullable = false)
    private Hospital hospital;
    
    @ManyToOne
    @JoinColumn(name = "id_especialidad", nullable = false)
    private Especialidad especialidad;
    
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
    
    @Column(name = "duracion_minutos")
    private Integer duracionMinutos;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", columnDefinition = "ENUM('pendiente', 'confirmada', 'cancelada', 'completada', 'no_asistio')")
    private EstadoCita estado;
    
    @Column(name = "motivo", nullable = false, length = 255)
    private String motivo;
    
    @Column(name = "notas", columnDefinition = "TEXT")
    private String notas;
    
    @Column(name = "costo", precision = 10, scale = 2)
    private BigDecimal costo;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "cita")
    private List<HistorialCita> historialCitas;
    
    public enum EstadoCita {
        pendiente, confirmada, cancelada, completada, no_asistio
    }
    
    // Constructor vacío (requerido por JPA)
    public Cita() {
    }
    
    // Constructor con parámetros
    public Cita(Paciente paciente, Medico medico, Hospital hospital, Especialidad especialidad, LocalDateTime fechaHora, Integer duracionMinutos, EstadoCita estado, String motivo, String notas, BigDecimal costo) {
        this.paciente = paciente;
        this.medico = medico;
        this.hospital = hospital;
        this.especialidad = especialidad;
        this.fechaHora = fechaHora;
        this.duracionMinutos = duracionMinutos;
        this.estado = estado;
        this.motivo = motivo;
        this.notas = notas;
        this.costo = costo;
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (duracionMinutos == null) {
            duracionMinutos = 30;
        }
        if (estado == null) {
            estado = EstadoCita.pendiente;
        }
        if (costo == null) {
            costo = BigDecimal.ZERO;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Integer getIdCita() {
        return idCita;
    }
    
    public void setIdCita(Integer idCita) {
        this.idCita = idCita;
    }
    
    public Paciente getPaciente() {
        return paciente;
    }
    
    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
    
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
    
    public Especialidad getEspecialidad() {
        return especialidad;
    }
    
    public void setEspecialidad(Especialidad especialidad) {
        this.especialidad = especialidad;
    }
    
    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
    
    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }
    
    public Integer getDuracionMinutos() {
        return duracionMinutos;
    }
    
    public void setDuracionMinutos(Integer duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }
    
    public EstadoCita getEstado() {
        return estado;
    }
    
    public void setEstado(EstadoCita estado) {
        this.estado = estado;
    }
    
    public String getMotivo() {
        return motivo;
    }
    
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    
    public String getNotas() {
        return notas;
    }
    
    public void setNotas(String notas) {
        this.notas = notas;
    }
    
    public BigDecimal getCosto() {
        return costo;
    }
    
    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public List<HistorialCita> getHistorialCitas() {
        return historialCitas;
    }
    
    public void setHistorialCitas(List<HistorialCita> historialCitas) {
        this.historialCitas = historialCitas;
    }
    
    @Override
    public String toString() {
        return "Cita{" +
                "idCita=" + idCita +
                ", paciente=" + paciente +
                ", medico=" + medico +
                ", hospital=" + hospital +
                ", especialidad=" + especialidad +
                ", fechaHora=" + fechaHora +
                ", duracionMinutos=" + duracionMinutos +
                ", estado=" + estado +
                ", motivo='" + motivo + '\'' +
                ", notas='" + notas + '\'' +
                ", costo=" + costo +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}