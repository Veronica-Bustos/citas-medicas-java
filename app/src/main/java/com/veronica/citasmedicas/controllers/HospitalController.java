package com.veronica.citasmedicas.controllers;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import com.veronica.citasmedicas.models.Hospital;
import com.veronica.citasmedicas.models.Medico;
import com.veronica.citasmedicas.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

/**
 * Controlador para gestionar operaciones relacionadas con hospitales
 */
public class HospitalController {

    /**
     * Obtiene todos los hospitales
     * @return Lista de hospitales
     */
    public List<Hospital> listarHospitales() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT h FROM Hospital h ORDER BY h.nombreHospital", Hospital.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene médicos que trabajan en el hospital
     * @param idHospital ID del hospital
     * @return Lista de médicos
     */
    public List<Medico> obtenerMedicosPorHospital(int idHospital) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT DISTINCT m FROM Medico m " +
                "JOIN m.medicoHospitales mh " +
                "WHERE mh.hospital.idHospital = :idHospital " +
                "ORDER BY m.nombre, m.apellido", Medico.class)
                .setParameter("idHospital", idHospital)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Calcula ocupación del hospital para una fecha
     * @param idHospital ID del hospital
     * @param fecha Fecha para calcular ocupación
     * @return Número de citas activas en esa fecha
     */
    public int obtenerCapacidadDiaria(int idHospital, Date fecha) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            java.sql.Date sqlDate = new java.sql.Date(fecha.getTime());

            Long count = em.createQuery(
                "SELECT COUNT(c) FROM Cita c " +
                "WHERE c.hospital.idHospital = :idHospital " +
                "AND DATE(c.fechaHora) = :fecha " +
                "AND c.estado IN ('pendiente', 'confirmada')", Long.class)
                .setParameter("idHospital", idHospital)
                .setParameter("fecha", sqlDate.toLocalDate())
                .getSingleResult();

            return count.intValue();
        } finally {
            em.close();
        }
    }

    /**
     * Crea nuevo registro de hospital
     * @param hospital Hospital a crear
     * @return Hospital creado
     */
    public Hospital registrarHospital(Hospital hospital) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();
            em.persist(hospital);
            et.commit();
            return hospital;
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
     * Busca hospital por ID
     * @param id ID del hospital
     * @return Hospital encontrado o null
     */
    public Hospital buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Hospital.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza información del hospital
     * @param hospital Hospital con datos actualizados
     * @return Hospital actualizado
     */
    public Hospital actualizarHospital(Hospital hospital) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();
            Hospital hospitalActualizado = em.merge(hospital);
            et.commit();
            return hospitalActualizado;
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
     * Obtiene estadísticas de ocupación por hospital
     * @param fecha Fecha para las estadísticas
     * @return Lista de objetos con estadísticas por hospital
     */
    public List<Object[]> obtenerEstadisticasOcupacion(Date fecha) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            java.sql.Date sqlDate = new java.sql.Date(fecha.getTime());

            return em.createQuery(
                "SELECT h.nombreHospital, COUNT(c), " +
                "SUM(CASE WHEN c.estado = 'completada' THEN 1 ELSE 0 END), " +
                "SUM(CASE WHEN c.estado = 'no_asistio' THEN 1 ELSE 0 END) " +
                "FROM Hospital h " +
                "LEFT JOIN h.citas c ON DATE(c.fechaHora) = :fecha " +
                "GROUP BY h.idHospital, h.nombreHospital " +
                "ORDER BY h.nombreHospital", Object[].class)
                .setParameter("fecha", sqlDate.toLocalDate())
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Remueve un médico del hospital eliminando todos sus horarios
     * @param idMedico ID del médico
     * @param idHospital ID del hospital
     * @return true si se removió, false si tiene citas futuras activas
     */
    public boolean removerMedicoDeHospital(int idMedico, int idHospital) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar que no haya citas futuras activas
            Long citasFuturas = em.createQuery(
                "SELECT COUNT(c) FROM Cita c " +
                "WHERE c.medico.idMedico = :idMedico " +
                "AND c.hospital.idHospital = :idHospital " +
                "AND c.fechaHora > :ahora " +
                "AND c.estado IN ('pendiente', 'confirmada')", Long.class)
                .setParameter("idMedico", idMedico)
                .setParameter("idHospital", idHospital)
                .setParameter("ahora", LocalDateTime.now())
                .getSingleResult();

            if (citasFuturas > 0) {
                return false;
            }

            em.createQuery(
                "DELETE FROM MedicoHospital mh " +
                "WHERE mh.medico.idMedico = :idMedico AND mh.hospital.idHospital = :idHospital")
                .setParameter("idMedico", idMedico)
                .setParameter("idHospital", idHospital)
                .executeUpdate();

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
}
