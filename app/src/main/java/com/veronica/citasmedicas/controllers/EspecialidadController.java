package com.veronica.citasmedicas.controllers;

import java.util.List;

import com.veronica.citasmedicas.models.Especialidad;
import com.veronica.citasmedicas.models.Medico;
import com.veronica.citasmedicas.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

/**
 * Controlador para gestionar operaciones relacionadas con especialidades médicas
 */
public class EspecialidadController {

    /**
     * Obtiene todas las especialidades médicas
     * @return Lista de especialidades
     */
    public List<Especialidad> listarEspecialidades() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT e FROM Especialidad e ORDER BY e.nombreEspecialidad", Especialidad.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Obtiene médicos disponibles para una especialidad
     * @param nombreEspecialidad Nombre de la especialidad
     * @return Lista de médicos con esa especialidad
     */
    public List<Medico> obtenerMedicosPorEspecialidad(String nombreEspecialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT DISTINCT m FROM Medico m " +
                "JOIN m.medicoEspecialidades me " +
                "JOIN me.especialidad e " +
                "WHERE e.nombreEspecialidad = :nombre " +
                "ORDER BY m.nombre, m.apellido", Medico.class)
                .setParameter("nombre", nombreEspecialidad)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Registra nueva especialidad con validación de unicidad
     * @param especialidad Especialidad a crear
     * @return Especialidad creada o null si ya existe
     */
    public Especialidad crearEspecialidad(Especialidad especialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar unicidad del nombre
            Long count = em.createQuery("SELECT COUNT(e) FROM Especialidad e WHERE e.nombreEspecialidad = :nombre", Long.class)
                          .setParameter("nombre", especialidad.getNombreEspecialidad())
                          .getSingleResult();

            if (count > 0) {
                return null; // Ya existe
            }

            em.persist(especialidad);
            et.commit();
            return especialidad;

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
     * Busca especialidad por ID
     * @param id ID de la especialidad
     * @return Especialidad encontrada o null
     */
    public Especialidad buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Especialidad.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Busca especialidad por nombre
     * @param nombre Nombre de la especialidad
     * @return Especialidad encontrada o null
     */
    public Especialidad buscarPorNombre(String nombre) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Especialidad> resultados = em.createQuery("SELECT e FROM Especialidad e WHERE e.nombreEspecialidad = :nombre", Especialidad.class)
                    .setParameter("nombre", nombre)
                    .getResultList();
            return resultados.isEmpty() ? null : resultados.get(0);
        } finally {
            em.close();
        }
    }

    /**
     * Actualiza información de la especialidad
     * @param especialidad Especialidad con datos actualizados
     * @return Especialidad actualizada o null si el nombre ya existe
     */
    public Especialidad actualizarEspecialidad(Especialidad especialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar unicidad del nombre (excluyendo la especialidad actual)
            Long count = em.createQuery("SELECT COUNT(e) FROM Especialidad e WHERE e.nombreEspecialidad = :nombre AND e.idEspecialidad != :id", Long.class)
                          .setParameter("nombre", especialidad.getNombreEspecialidad())
                          .setParameter("id", especialidad.getIdEspecialidad())
                          .getSingleResult();

            if (count > 0) {
                return null; // Nombre ya existe en otra especialidad
            }

            Especialidad especialidadActualizada = em.merge(especialidad);
            et.commit();
            return especialidadActualizada;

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
     * Obtiene estadísticas de especialidades (número de médicos por especialidad)
     * @return Lista de arrays con [nombreEspecialidad, cantidadMedicos]
     */
    public List<Object[]> obtenerEstadisticasEspecialidades() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT e.nombreEspecialidad, COUNT(me) " +
                "FROM Especialidad e " +
                "LEFT JOIN e.medicoEspecialidades me " +
                "GROUP BY e.idEspecialidad, e.nombreEspecialidad " +
                "ORDER BY COUNT(me) DESC, e.nombreEspecialidad", Object[].class)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Verifica si una especialidad tiene médicos asociados
     * @param idEspecialidad ID de la especialidad
     * @return true si tiene médicos asociados
     */
    public boolean tieneMedicosAsociados(int idEspecialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(me) FROM MedicoEspecialidad me WHERE me.especialidad.idEspecialidad = :id", Long.class)
                          .setParameter("id", idEspecialidad)
                          .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    /**
     * Verifica si una especialidad tiene citas programadas
     * @param idEspecialidad ID de la especialidad
     * @return true si tiene citas programadas
     */
    public boolean tieneCitasProgramadas(int idEspecialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery("SELECT COUNT(c) FROM Cita c WHERE c.especialidad.idEspecialidad = :id", Long.class)
                          .setParameter("id", idEspecialidad)
                          .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}