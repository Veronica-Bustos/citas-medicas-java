package com.veronica.citasmedicas.controllers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import com.veronica.citasmedicas.models.Cita;
import com.veronica.citasmedicas.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

/**
 * Controlador para gestionar operaciones relacionadas con citas médicas
 */
public class CitaController {

    /**
     * Crea nueva cita con validación de disponibilidad
     * @param cita Cita a programar
     * @return Cita creada o null si hay conflicto de horario
     */
    public Cita programarCita(Cita cita) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar disponibilidad
            if (!verificarDisponibilidad(cita.getMedico().getIdMedico(),
                                       cita.getHospital().getIdHospital(),
                                       cita.getFechaHora())) {
                return null; // No disponible
            }

            // Calcular costo si no está establecido
            if (cita.getCosto() == null || cita.getCosto().compareTo(BigDecimal.ZERO) == 0) {
                cita.setCosto(calcularCostoCita(cita.getEspecialidad().getIdEspecialidad(),
                                               cita.getHospital().getIdHospital()));
            }

            em.persist(cita);
            et.commit();
            return cita;

        } catch (Exception e) {
            if (et.isActive()) {
                et.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Verifica si el médico está disponible en fecha y hora específicas
     * @param idMedico ID del médico
     * @param idHospital ID del hospital
     * @param fechaHora Fecha y hora de la cita
     * @return true si está disponible
     */
    public boolean verificarDisponibilidad(int idMedico, int idHospital, LocalDateTime fechaHora) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Verificar que el médico trabaje en ese hospital ese día
            String diaSemana = fechaHora.getDayOfWeek().toString().toLowerCase();
            Long countHorarios = em.createQuery(
                "SELECT COUNT(mh) FROM MedicoHospital mh " +
                "WHERE mh.medico.idMedico = :idMedico " +
                "AND mh.hospital.idHospital = :idHospital " +
                "AND mh.diaSemana = :diaSemana " +
                "AND mh.horaInicio <= :hora AND mh.horaFin >= :hora", Long.class)
                .setParameter("idMedico", idMedico)
                .setParameter("idHospital", idHospital)
                .setParameter("diaSemana", diaSemana)
                .setParameter("hora", fechaHora.toLocalTime())
                .getSingleResult();

            if (countHorarios == 0) {
                return false; // Médico no trabaja en ese horario
            }

            // Verificar que no haya otra cita programada en el mismo horario
            Long countCitas = em.createQuery(
                "SELECT COUNT(c) FROM Cita c " +
                "WHERE c.medico.idMedico = :idMedico " +
                "AND c.hospital.idHospital = :idHospital " +
                "AND c.fechaHora = :fechaHora " +
                "AND c.estado IN ('pendiente', 'confirmada')", Long.class)
                .setParameter("idMedico", idMedico)
                .setParameter("idHospital", idHospital)
                .setParameter("fechaHora", fechaHora)
                .getSingleResult();

            return countCitas == 0;

        } finally {
            em.close();
        }
    }

    /**
     * Actualiza estado con auditoría automática
     * @param idCita ID de la cita
     * @param nuevoEstado Nuevo estado
     * @param notas Notas del cambio
     * @return true si se actualizó correctamente
     */
    public boolean actualizarEstadoCita(int idCita, Cita.EstadoCita nuevoEstado, String notas) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            Cita cita = em.find(Cita.class, idCita);
            if (cita == null) {
                return false;
            }

            Cita.EstadoCita estadoAnterior = cita.getEstado();
            cita.setEstado(nuevoEstado);
            cita.setNotas(notas != null ? notas : cita.getNotas());
            cita.setUpdatedAt(LocalDateTime.now());

            // El trigger en la base de datos se encargará de crear el historial
            et.commit();
            return true;

        } catch (Exception e) {
            if (et.isActive()) {
                et.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene historial de citas del paciente
     * @param idPaciente ID del paciente
     * @return Lista de citas del paciente
     */
    public List<Cita> obtenerCitasPorPaciente(int idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Cita c " +
                "JOIN FETCH c.medico " +
                "JOIN FETCH c.hospital " +
                "JOIN FETCH c.especialidad " +
                "WHERE c.paciente.idPaciente = :idPaciente " +
                "ORDER BY c.fechaHora DESC", Cita.class)
                .setParameter("idPaciente", idPaciente)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene citas del médico para un día específico
     * @param idMedico ID del médico
     * @param fecha Fecha de las citas
     * @return Lista de citas del médico en esa fecha
     */
    public List<Cita> obtenerCitasPorMedico(int idMedico, Date fecha) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate localFecha = new java.sql.Date(fecha.getTime()).toLocalDate();

            return em.createQuery(
                "SELECT c FROM Cita c " +
                "JOIN FETCH c.paciente " +
                "JOIN FETCH c.hospital " +
                "JOIN FETCH c.especialidad " +
                "WHERE c.medico.idMedico = :idMedico " +
                "AND DATE(c.fechaHora) = :fecha " +
                "ORDER BY c.fechaHora", Cita.class)
                .setParameter("idMedico", idMedico)
                .setParameter("fecha", localFecha)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene todas las citas programadas para el día actual
     * @return Lista de citas para hoy
     */
    public List<Cita> obtenerCitasParaHoy() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate hoy = LocalDate.now();

            return em.createQuery(
                "SELECT c FROM Cita c " +
                "JOIN FETCH c.paciente " +
                "JOIN FETCH c.medico " +
                "JOIN FETCH c.hospital " +
                "JOIN FETCH c.especialidad " +
                "WHERE DATE(c.fechaHora) = :hoy " +
                "AND c.estado IN ('pendiente', 'confirmada') " +
                "ORDER BY c.fechaHora", Cita.class)
                .setParameter("hoy", hoy)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Calcula costo basado en especialidad y hospital
     * @param idEspecialidad ID de la especialidad
     * @param idHospital ID del hospital
     * @return Costo calculado
     */
    public BigDecimal calcularCostoCita(int idEspecialidad, int idHospital) {
        // Lógica simplificada - en un sistema real esto podría ser más complejo
        // con tablas de precios por especialidad, hospital, etc.

        // Costos base por especialidad (ejemplo)
        BigDecimal costoBase;
        switch (idEspecialidad) {
            case 1: // Cardiología
                costoBase = new BigDecimal("150000");
                break;
            case 2: // Pediatría
                costoBase = new BigDecimal("80000");
                break;
            case 3: // Dermatología
                costoBase = new BigDecimal("100000");
                break;
            default:
                costoBase = new BigDecimal("120000");
        }

        // Ajuste por hospital (ejemplo)
        BigDecimal factorHospital;
        switch (idHospital) {
            case 1: // Hospital principal
                factorHospital = new BigDecimal("1.2");
                break;
            case 2: // Clínica privada
                factorHospital = new BigDecimal("1.5");
                break;
            default:
                factorHospital = BigDecimal.ONE;
        }

        return costoBase.multiply(factorHospital);
    }

    /**
     * Busca cita por ID
     * @param id ID de la cita
     * @return Cita encontrada o null
     */
    public Cita buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Cita c " +
                "JOIN FETCH c.paciente " +
                "JOIN FETCH c.medico " +
                "JOIN FETCH c.hospital " +
                "JOIN FETCH c.especialidad " +
                "WHERE c.idCita = :id", Cita.class)
                .setParameter("id", id)
                .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene citas por rango de fechas
     * @param fechaInicio Fecha inicial
     * @param fechaFin Fecha final
     * @return Lista de citas en el rango
     */
    public List<Cita> obtenerCitasPorRangoFechas(LocalDate fechaInicio, LocalDate fechaFin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Cita c " +
                "JOIN FETCH c.paciente " +
                "JOIN FETCH c.medico " +
                "JOIN FETCH c.hospital " +
                "JOIN FETCH c.especialidad " +
                "WHERE DATE(c.fechaHora) BETWEEN :inicio AND :fin " +
                "ORDER BY c.fechaHora", Cita.class)
                .setParameter("inicio", fechaInicio)
                .setParameter("fin", fechaFin)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Cancela una cita
     * @param idCita ID de la cita
     * @param motivoCancelacion Motivo de la cancelación
     * @return true si se canceló correctamente
     */
    public boolean cancelarCita(int idCita, String motivoCancelacion) {
        return actualizarEstadoCita(idCita, Cita.EstadoCita.cancelada, motivoCancelacion);
    }

    /**
     * Completa una cita
     * @param idCita ID de la cita
     * @param notasAdicionales Notas adicionales
     * @return true si se completó correctamente
     */
    public boolean completarCita(int idCita, String notasAdicionales) {
        return actualizarEstadoCita(idCita, Cita.EstadoCita.completada, notasAdicionales);
    }
}