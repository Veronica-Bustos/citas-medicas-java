package com.veronica.citasmedicas.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import com.veronica.citasmedicas.models.HistorialCita;
import com.veronica.citasmedicas.utils.JPAUtil;

import jakarta.persistence.EntityManager;

/**
 * Controlador para generar reportes y estadísticas del sistema
 */
public class ReporteController {

    /**
     * Reporte de citas completadas por médico en un período
     * @param inicio Fecha inicial
     * @param fin Fecha final
     * @return Lista de arrays con [idMedico, nombreMedico, totalCitas, citasCompletadas, citasNoAsistidas, promedioCosto, totalIngresos]
     */
    public List<Object[]> generarReporteProductividadMedicos(Date inicio, Date fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate fechaInicio = new java.sql.Date(inicio.getTime()).toLocalDate();
            LocalDate fechaFin = new java.sql.Date(fin.getTime()).toLocalDate();

            return em.createQuery(
                "SELECT m.idMedico, " +
                "CONCAT(m.nombre, ' ', m.apellido), " +
                "COUNT(c), " +
                "SUM(CASE WHEN c.estado = 'completada' THEN 1 ELSE 0 END), " +
                "SUM(CASE WHEN c.estado = 'no_asistio' THEN 1 ELSE 0 END), " +
                "AVG(c.costo), " +
                "SUM(c.costo) " +
                "FROM Medico m " +
                "LEFT JOIN m.citas c ON DATE(c.fechaHora) BETWEEN :inicio AND :fin " +
                "GROUP BY m.idMedico, m.nombre, m.apellido " +
                "ORDER BY SUM(c.costo) DESC NULLS LAST", Object[].class)
                .setParameter("inicio", fechaInicio)
                .setParameter("fin", fechaFin)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Reporte de ocupación por hospital en una fecha específica
     * @param fecha Fecha para el reporte
     * @return Lista de arrays con [idHospital, nombreHospital, citasHoy, citasActivas, citasCompletadas, porcentajeOcupacion]
     */
    public List<Object[]> generarReporteOcupacionHospitales(Date fecha) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate localFecha = new java.sql.Date(fecha.getTime()).toLocalDate();

            return em.createQuery(
                "SELECT h.idHospital, " +
                "h.nombreHospital, " +
                "COUNT(c), " +
                "SUM(CASE WHEN c.estado IN ('pendiente', 'confirmada') THEN 1 ELSE 0 END), " +
                "SUM(CASE WHEN c.estado = 'completada' THEN 1 ELSE 0 END), " +
                "CASE WHEN COUNT(c) > 0 THEN " +
                "  ROUND((SUM(CASE WHEN c.estado IN ('pendiente', 'confirmada') THEN 1 ELSE 0 END) * 100.0) / COUNT(c), 2) " +
                "ELSE 0 END " +
                "FROM Hospital h " +
                "LEFT JOIN h.citas c ON DATE(c.fechaHora) = :fecha " +
                "GROUP BY h.idHospital, h.nombreHospital " +
                "ORDER BY COUNT(c) DESC", Object[].class)
                .setParameter("fecha", localFecha)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Reporte de pacientes con seguros activos
     * @return Lista de arrays con [idPaciente, nombrePaciente, segurosActivos, ultimaCita]
     */
    public List<Object[]> generarReportePacientesConSeguros() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p.idPaciente, " +
                "CONCAT(p.nombre, ' ', p.apellido), " +
                "COUNT(DISTINCT s), " +
                "MAX(c.fechaHora) " +
                "FROM Paciente p " +
                "LEFT JOIN p.segurosMedicos s ON s.activo = true " +
                "LEFT JOIN p.citas c " +
                "WHERE EXISTS (SELECT 1 FROM p.segurosMedicos s2 WHERE s2.activo = true) " +
                "GROUP BY p.idPaciente, p.nombre, p.apellido " +
                "ORDER BY COUNT(DISTINCT s) DESC, p.nombre", Object[].class)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Historial detallado de cambios de una cita específica
     * @param idCita ID de la cita
     * @return Lista del historial de cambios
     */
    public List<HistorialCita> obtenerHistorialCambiosCita(int idCita) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT h FROM HistorialCita h " +
                "JOIN FETCH h.cita c " +
                "JOIN FETCH c.paciente " +
                "JOIN FETCH c.medico " +
                "WHERE h.cita.idCita = :idCita " +
                "ORDER BY h.fechaModificacion DESC", HistorialCita.class)
                .setParameter("idCita", idCita)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Reporte de ingresos por especialidad en un período
     * @param inicio Fecha inicial
     * @param fin Fecha final
     * @return Lista de arrays con [especialidad, totalCitas, totalIngresos, promedioCosto]
     */
    public List<Object[]> generarReporteIngresosPorEspecialidad(Date inicio, Date fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate fechaInicio = new java.sql.Date(inicio.getTime()).toLocalDate();
            LocalDate fechaFin = new java.sql.Date(fin.getTime()).toLocalDate();

            return em.createQuery(
                "SELECT e.nombreEspecialidad, " +
                "COUNT(c), " +
                "SUM(c.costo), " +
                "AVG(c.costo) " +
                "FROM Especialidad e " +
                "LEFT JOIN e.citas c ON DATE(c.fechaHora) BETWEEN :inicio AND :fin AND c.estado = 'completada' " +
                "GROUP BY e.idEspecialidad, e.nombreEspecialidad " +
                "ORDER BY SUM(c.costo) DESC NULLS LAST", Object[].class)
                .setParameter("inicio", fechaInicio)
                .setParameter("fin", fechaFin)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Reporte de citas canceladas o no asistidas
     * @param inicio Fecha inicial
     * @param fin Fecha final
     * @return Lista de arrays con detalles de citas problemáticas
     */
    public List<Object[]> generarReporteCitasCanceladas(Date inicio, Date fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate fechaInicio = new java.sql.Date(inicio.getTime()).toLocalDate();
            LocalDate fechaFin = new java.sql.Date(fin.getTime()).toLocalDate();

            return em.createQuery(
                "SELECT c.idCita, " +
                "CONCAT(p.nombre, ' ', p.apellido), " +
                "CONCAT(m.nombre, ' ', m.apellido), " +
                "c.fechaHora, " +
                "c.estado, " +
                "c.motivo, " +
                "c.notas " +
                "FROM Cita c " +
                "JOIN c.paciente p " +
                "JOIN c.medico m " +
                "WHERE DATE(c.fechaHora) BETWEEN :inicio AND :fin " +
                "AND c.estado IN ('cancelada', 'no_asistio') " +
                "ORDER BY c.fechaHora DESC", Object[].class)
                .setParameter("inicio", fechaInicio)
                .setParameter("fin", fechaFin)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Estadísticas generales del sistema
     * @return Array con estadísticas: [totalPacientes, totalMedicos, totalCitasHoy, totalIngresosMes]
     */
    public Object[] generarEstadisticasGenerales() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate hoy = LocalDate.now();
            LocalDate inicioMes = hoy.withDayOfMonth(1);

            // Total de pacientes
            Long totalPacientes = em.createQuery("SELECT COUNT(p) FROM Paciente p", Long.class).getSingleResult();

            // Total de médicos
            Long totalMedicos = em.createQuery("SELECT COUNT(m) FROM Medico m", Long.class).getSingleResult();

            // Citas para hoy
            Long citasHoy = em.createQuery("SELECT COUNT(c) FROM Cita c WHERE DATE(c.fechaHora) = :hoy AND c.estado IN ('pendiente', 'confirmada')", Long.class)
                             .setParameter("hoy", hoy).getSingleResult();

            // Ingresos del mes
            BigDecimal ingresosMes = em.createQuery("SELECT COALESCE(SUM(c.costo), 0) FROM Cita c WHERE DATE(c.fechaHora) >= :inicioMes AND c.estado = 'completada'", BigDecimal.class)
                                      .setParameter("inicioMes", inicioMes).getSingleResult();

            return new Object[]{totalPacientes, totalMedicos, citasHoy, ingresosMes};

        } finally {
            em.close();
        }
    }

    /**
     * Reporte de pacientes más activos (más citas)
     * @param limite Número máximo de resultados
     * @return Lista de pacientes más activos
     */
    public List<Object[]> generarReportePacientesMasActivos(int limite) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p.idPaciente, " +
                "CONCAT(p.nombre, ' ', p.apellido), " +
                "COUNT(c), " +
                "MAX(c.fechaHora), " +
                "SUM(c.costo) " +
                "FROM Paciente p " +
                "LEFT JOIN p.citas c " +
                "GROUP BY p.idPaciente, p.nombre, p.apellido " +
                "ORDER BY COUNT(c) DESC", Object[].class)
                .setMaxResults(limite)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Reporte de utilización de especialidades
     * @param inicio Fecha inicial
     * @param fin Fecha final
     * @return Lista con estadísticas por especialidad
     */
    public List<Object[]> generarReporteUtilizacionEspecialidades(Date inicio, Date fin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate fechaInicio = new java.sql.Date(inicio.getTime()).toLocalDate();
            LocalDate fechaFin = new java.sql.Date(fin.getTime()).toLocalDate();

            return em.createQuery(
                "SELECT e.nombreEspecialidad, " +
                "COUNT(DISTINCT m), " +
                "COUNT(c), " +
                "AVG(c.costo), " +
                "SUM(c.costo) " +
                "FROM Especialidad e " +
                "LEFT JOIN e.medicoEspecialidades me " +
                "LEFT JOIN me.medico m " +
                "LEFT JOIN e.citas c ON DATE(c.fechaHora) BETWEEN :inicio AND :fin " +
                "GROUP BY e.idEspecialidad, e.nombreEspecialidad " +
                "ORDER BY COUNT(c) DESC", Object[].class)
                .setParameter("inicio", fechaInicio)
                .setParameter("fin", fechaFin)
                .getResultList();
        } finally {
            em.close();
        }
    }
}