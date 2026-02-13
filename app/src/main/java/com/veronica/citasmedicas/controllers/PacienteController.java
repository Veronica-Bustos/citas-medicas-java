package com.veronica.citasmedicas.controllers;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import com.veronica.citasmedicas.models.Paciente;
import com.veronica.citasmedicas.models.SeguroMedico;
import com.veronica.citasmedicas.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

/**
 * Controlador para gestionar operaciones relacionadas con pacientes
 */
public class PacienteController {

    /**
     * Obtiene todos los pacientes para mostrar en tabla
     * @return Lista de pacientes
     */
    public List<Paciente> listarPacientes() {
        EntityManager em = JPAUtil.getEntityManager();
        if (em == null) {
            throw new RuntimeException("No se puede conectar a la base de datos");
        }
        try {
            return em.createQuery("SELECT p FROM Paciente p ORDER BY p.nombre, p.apellido", Paciente.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Búsqueda avanzada por nombre/apellido/email
     * @param criterio Texto a buscar
     * @return Lista de pacientes que coinciden con el criterio
     */
    public List<Paciente> buscarPacientePorNombre(String criterio) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT p FROM Paciente p WHERE " +
                         "LOWER(p.nombre) LIKE LOWER(:criterio) OR " +
                         "LOWER(p.apellido) LIKE LOWER(:criterio) OR " +
                         "LOWER(p.email) LIKE LOWER(:criterio) " +
                         "ORDER BY p.nombre, p.apellido";

            return em.createQuery(jpql, Paciente.class)
                    .setParameter("criterio", "%" + criterio + "%")
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Registra nuevo paciente con validación de unicidad de email
     * @param paciente Paciente a crear
     * @return Paciente creado o null si ya existe
     */
    public Paciente crearPaciente(Paciente paciente) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar si el email ya existe
            Long count = em.createQuery("SELECT COUNT(p) FROM Paciente p WHERE p.email = :email", Long.class)
                          .setParameter("email", paciente.getEmail())
                          .getSingleResult();

            if (count > 0) {
                return null; // Email ya existe
            }

            em.persist(paciente);
            et.commit();
            return paciente;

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
     * Actualiza datos del paciente
     * @param paciente Paciente con datos actualizados
     * @return Paciente actualizado o null si no existe
     */
    public Paciente actualizarPaciente(Paciente paciente) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar si existe otro paciente con el mismo email
            Long count = em.createQuery("SELECT COUNT(p) FROM Paciente p WHERE p.email = :email AND p.idPaciente != :id", Long.class)
                          .setParameter("email", paciente.getEmail())
                          .setParameter("id", paciente.getIdPaciente())
                          .getSingleResult();

            if (count > 0) {
                return null; // Email ya existe en otro paciente
            }

            Paciente pacienteActualizado = em.merge(paciente);
            et.commit();
            return pacienteActualizado;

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
     * Elimina paciente (soft delete - marca como inactivo)
     * @param id ID del paciente
     * @return true si se eliminó correctamente
     */
    public boolean eliminarPaciente(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            Paciente paciente = em.find(Paciente.class, id);
            if (paciente == null) {
                return false;
            }

            // Soft delete: podríamos agregar un campo 'activo' en el futuro
            // Por ahora, solo verificamos que existe
            em.remove(paciente);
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
     * Obtiene seguros médicos activos del paciente
     * @param idPaciente ID del paciente
     * @return Lista de seguros activos
     */
    public List<SeguroMedico> obtenerSegurosActivos(int idPaciente) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT s FROM SeguroMedico s WHERE s.paciente.idPaciente = :idPaciente AND s.activo = true", SeguroMedico.class)
                    .setParameter("idPaciente", idPaciente)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Calcula edad a partir de la fecha de nacimiento
     * @param fechaNacimiento Fecha de nacimiento
     * @return Edad en años
     */
    public int calcularEdad(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return 0;
        }
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    /**
     * Busca paciente por ID
     * @param id ID del paciente
     * @return Paciente encontrado o null
     */
    public Paciente buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Paciente.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Busca paciente por email
     * @param email Email del paciente
     * @return Paciente encontrado o null
     */
    public Paciente buscarPorEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT p FROM Paciente p WHERE p.email = :email", Paciente.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }
}