package com.veronica.citasmedicas.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "seguros_medicos")
public class SeguroMedico {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_seguro")
    private Integer idSeguro;
    
    @ManyToOne
    @JoinColumn(name = "id_paciente", nullable = false)
    private Paciente paciente;
    
    @Column(name = "nombre_seguro", nullable = false, length = 100)
    private String nombreSeguro;
    
    @Column(name = "numero_poliza", nullable = false, length = 50)
    private String numeroPoliza;
    
    @Column(name = "vigencia_desde", nullable = false)
    private LocalDate vigenciaDesde;
    
    @Column(name = "vigencia_hasta", nullable = false)
    private LocalDate vigenciaHasta;
    
    @Column(name = "cobertura", columnDefinition = "TEXT")
    private String cobertura;
    
    @Column(name = "activo")
    private Boolean activo;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructor vacío (requerido por JPA)
    public SeguroMedico() {
    }
    
    // Constructor con parámetros
    public SeguroMedico(Paciente paciente, String nombreSeguro, String numeroPoliza, LocalDate vigenciaDesde, LocalDate vigenciaHasta, String cobertura, Boolean activo) {
        this.paciente = paciente;
        this.nombreSeguro = nombreSeguro;
        this.numeroPoliza = numeroPoliza;
        this.vigenciaDesde = vigenciaDesde;
        this.vigenciaHasta = vigenciaHasta;
        this.cobertura = cobertura;
        this.activo = activo;
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (activo == null) {
            activo = true;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters y Setters
    public Integer getIdSeguro() {
        return idSeguro;
    }
    
    public void setIdSeguro(Integer idSeguro) {
        this.idSeguro = idSeguro;
    }
    
    public Paciente getPaciente() {
        return paciente;
    }
    
    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
    
    public String getNombreSeguro() {
        return nombreSeguro;
    }
    
    public void setNombreSeguro(String nombreSeguro) {
        this.nombreSeguro = nombreSeguro;
    }
    
    public String getNumeroPoliza() {
        return numeroPoliza;
    }
    
    public void setNumeroPoliza(String numeroPoliza) {
        this.numeroPoliza = numeroPoliza;
    }
    
    public LocalDate getVigenciaDesde() {
        return vigenciaDesde;
    }
    
    public void setVigenciaDesde(LocalDate vigenciaDesde) {
        this.vigenciaDesde = vigenciaDesde;
    }
    
    public LocalDate getVigenciaHasta() {
        return vigenciaHasta;
    }
    
    public void setVigenciaHasta(LocalDate vigenciaHasta) {
        this.vigenciaHasta = vigenciaHasta;
    }
    
    public String getCobertura() {
        return cobertura;
    }
    
    public void setCobertura(String cobertura) {
        this.cobertura = cobertura;
    }
    
    public Boolean getActivo() {
        return activo;
    }
    
    public void setActivo(Boolean activo) {
        this.activo = activo;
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
    
    @Override
    public String toString() {
        return "SeguroMedico{" +
                "idSeguro=" + idSeguro +
                ", paciente=" + paciente +
                ", nombreSeguro='" + nombreSeguro + '\'' +
                ", numeroPoliza='" + numeroPoliza + '\'' +
                ", vigenciaDesde=" + vigenciaDesde +
                ", vigenciaHasta=" + vigenciaHasta +
                ", cobertura='" + cobertura + '\'' +
                ", activo=" + activo +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}