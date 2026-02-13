package com.veronica.citasmedicas.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "historial_citas")
public class HistorialCita {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Integer idHistorial;
    
    @ManyToOne
    @JoinColumn(name = "id_cita", nullable = false)
    private Cita cita;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", columnDefinition = "ENUM('pendiente', 'confirmada', 'cancelada', 'completada', 'no_asistio')")
    private Cita.EstadoCita estadoAnterior;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", columnDefinition = "ENUM('pendiente', 'confirmada', 'cancelada', 'completada', 'no_asistio')")
    private Cita.EstadoCita estadoNuevo;
    
    @Column(name = "notas_cambio", columnDefinition = "TEXT")
    private String notasCambio;
    
    @Column(name = "fecha_modificacion", updatable = false)
    private LocalDateTime fechaModificacion;
    
    // Constructor vacío (requerido por JPA)
    public HistorialCita() {
    }
    
    // Constructor con parámetros
    public HistorialCita(Cita cita, Cita.EstadoCita estadoAnterior, Cita.EstadoCita estadoNuevo, String notasCambio) {
        this.cita = cita;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.notasCambio = notasCambio;
    }
    
    @PrePersist
    protected void onCreate() {
        fechaModificacion = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Integer getIdHistorial() {
        return idHistorial;
    }
    
    public void setIdHistorial(Integer idHistorial) {
        this.idHistorial = idHistorial;
    }
    
    public Cita getCita() {
        return cita;
    }
    
    public void setCita(Cita cita) {
        this.cita = cita;
    }
    
    public Cita.EstadoCita getEstadoAnterior() {
        return estadoAnterior;
    }
    
    public void setEstadoAnterior(Cita.EstadoCita estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }
    
    public Cita.EstadoCita getEstadoNuevo() {
        return estadoNuevo;
    }
    
    public void setEstadoNuevo(Cita.EstadoCita estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }
    
    public String getNotasCambio() {
        return notasCambio;
    }
    
    public void setNotasCambio(String notasCambio) {
        this.notasCambio = notasCambio;
    }
    
    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }
    
    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }
    
    @Override
    public String toString() {
        return "HistorialCita{" +
                "idHistorial=" + idHistorial +
                ", cita=" + cita +
                ", estadoAnterior=" + estadoAnterior +
                ", estadoNuevo=" + estadoNuevo +
                ", notasCambio='" + notasCambio + '\'' +
                ", fechaModificacion=" + fechaModificacion +
                '}';
    }
}