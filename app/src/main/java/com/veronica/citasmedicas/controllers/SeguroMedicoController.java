package com.veronica.citasmedicas.controllers;

import com.veronica.citasmedicas.models.SeguroMedico;
import com.veronica.citasmedicas.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador para gestionar operaciones relacionadas con seguros médicos
 */
public class SeguroMedicoController {

    /**
     * Crea nuevo seguro para paciente
     * @param seguro Seguro médico a crear
     * @return Seguro creado
     */
    public SeguroMedico registrarSeguro(SeguroMedico seguro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();
            em.persist(seguro);
            et.commit();
            return seguro;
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
     * Actualiza fechas de vigencia
     * @param idSeguro ID del seguro
     * @param nuevaVigencia Nueva fecha de vigencia hasta
     * @return true si se actualizó correctamente
     */
    public boolean actualizarVigencia(int idSeguro, LocalDate nuevaVigencia) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            SeguroMedico seguro = em.find(SeguroMedico.class, idSeguro);
            if (seguro == null) {
                return false;
            }

            seguro.setVigenciaHasta(nuevaVigencia);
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
     * Marca seguro como inactivo
     * @param idSeguro ID del seguro
     * @return true si se desactivó correctamente
     */
    public boolean desactivarSeguro(int idSeguro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            SeguroMedico seguro = em.find(SeguroMedico.class, idSeguro);
            if (seguro == null) {
                return false;
            }

            seguro.setActivo(false);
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
     * Obtiene seguros próximos a vencer (dentro de 30 días)
     * @return Lista de seguros próximos a vencer
     */
    public List<SeguroMedico> obtenerSegurosVencidos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDate fechaLimite = LocalDate.now().plusDays(30);

            return em.createQuery(
                "SELECT s FROM SeguroMedico s " +
                "JOIN FETCH s.paciente " +
                "WHERE s.activo = true " +
                "AND s.vigenciaHasta <= :fechaLimite " +
                "ORDER BY s.vigenciaHasta", SeguroMedico.class)
                .setParameter("fechaLimite", fechaLimite)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene seguros activos de un paciente
     * @param idPaciente ID del paciente
     * @return Lista de seguros activos
     */
    public List<SeguroMedico> obtenerSegurosActivosPaciente(int idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT s FROM SeguroMedico s " +
                "WHERE s.paciente.idPaciente = :idPaciente " +
                "AND s.activo = true " +
                "ORDER BY s.vigenciaHasta DESC", SeguroMedico.class)
                .setParameter("idPaciente", idPaciente)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Busca seguro por ID
     * @param id ID del seguro
     * @return Seguro encontrado o null
     */
    public SeguroMedico buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(SeguroMedico.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza información completa del seguro
     * @param seguro Seguro con datos actualizados
     * @return Seguro actualizado
     */
    public SeguroMedico actualizarSeguro(SeguroMedico seguro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();
            SeguroMedico seguroActualizado = em.merge(seguro);
            et.commit();
            return seguroActualizado;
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
     * Obtiene todos los seguros de un paciente (activos e inactivos)
     * @param idPaciente ID del paciente
     * @return Lista completa de seguros del paciente
     */
    public List<SeguroMedico> obtenerTodosSegurosPaciente(int idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT s FROM SeguroMedico s " +
                "WHERE s.paciente.idPaciente = :idPaciente " +
                "ORDER BY s.activo DESC, s.vigenciaHasta DESC", SeguroMedico.class)
                .setParameter("idPaciente", idPaciente)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Verifica si un paciente tiene seguros activos
     * @param idPaciente ID del paciente
     * @return true si tiene al menos un seguro activo
     */
    public boolean pacienteTieneSegurosActivos(int idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                "SELECT COUNT(s) FROM SeguroMedico s " +
                "WHERE s.paciente.idPaciente = :idPaciente AND s.activo = true", Long.class)
                .setParameter("idPaciente", idPaciente)
                .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene estadísticas de seguros (por compañía)
     * @return Lista de arrays con [nombreSeguro, cantidadActivos, cantidadTotal]
     */
    public List<Object[]> obtenerEstadisticasSeguros() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT s.nombreSeguro, " +
                "SUM(CASE WHEN s.activo = true THEN 1 ELSE 0 END), " +
                "COUNT(s) " +
                "FROM SeguroMedico s " +
                "GROUP BY s.nombreSeguro " +
                "ORDER BY COUNT(s) DESC", Object[].class)
                .getResultList();
        } finally {
            em.close();
        }
    }
}