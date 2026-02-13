package com.veronica.citasmedicas.controllers;

import java.util.List;

import com.veronica.citasmedicas.models.Especialidad;
import com.veronica.citasmedicas.models.Medico;
import com.veronica.citasmedicas.models.MedicoEspecialidad;
import com.veronica.citasmedicas.models.MedicoHospital;
import com.veronica.citasmedicas.utils.JPAUtil;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

/**
 * Controlador para gestionar operaciones relacionadas con médicos
 */
public class MedicoController {

    /**
     * Obtiene lista completa de médicos con especialidades principales
     * @return Lista de médicos
     */
    public List<Medico> listarMedicos() {
        EntityManager em = JPAUtil.getEntityManager();
        if (em == null) {
            throw new RuntimeException("No se puede conectar a la base de datos");
        }
        try {
            return em.createQuery(
                "SELECT DISTINCT m FROM Medico m " +
                "LEFT JOIN FETCH m.medicoEspecialidades me " +
                "LEFT JOIN FETCH me.especialidad " +
                "ORDER BY m.nombre, m.apellido", Medico.class)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Registro completo con relaciones
     * @param medico Médico a crear
     * @param especialidades Lista de especialidades
     * @param horarios Lista de horarios por hospital
     * @return Médico creado
     */
    public Medico crearMedico(Medico medico, List<Especialidad> especialidades, List<MedicoHospital> horarios) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Verificar unicidad de email y cédula
            Long emailCount = em.createQuery("SELECT COUNT(m) FROM Medico m WHERE m.email = :email", Long.class)
                               .setParameter("email", medico.getEmail())
                               .getSingleResult();

            Long cedulaCount = em.createQuery("SELECT COUNT(m) FROM Medico m WHERE m.cedulaProfesional = :cedula", Long.class)
                                .setParameter("cedula", medico.getCedulaProfesional())
                                .getSingleResult();

            if (emailCount > 0 || cedulaCount > 0) {
                return null; // Ya existe
            }

            em.persist(medico);

            // Crear relaciones con especialidades
            if (especialidades != null) {
                for (int i = 0; i < especialidades.size(); i++) {
                    Especialidad esp = especialidades.get(i);
                    MedicoEspecialidad me = new MedicoEspecialidad(medico, esp, i == 0); // Primera es principal
                    em.persist(me);
                }
            }

            // Crear horarios por hospital
            if (horarios != null) {
                for (MedicoHospital mh : horarios) {
                    mh.setMedico(medico);
                    em.persist(mh);
                }
            }

            et.commit();
            return medico;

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
     * Gestiona horarios por hospital y día
     * @param idMedico ID del médico
     * @param nuevosHorarios Lista de nuevos horarios
     * @return true si se actualizó correctamente
     */
    public boolean actualizarDisponibilidad(int idMedico, List<MedicoHospital> nuevosHorarios) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            Medico medico = em.find(Medico.class, idMedico);
            if (medico == null) {
                return false;
            }

            // Eliminar horarios existentes
            em.createQuery("DELETE FROM MedicoHospital mh WHERE mh.medico.idMedico = :idMedico")
              .setParameter("idMedico", idMedico)
              .executeUpdate();

            // Crear nuevos horarios
            if (nuevosHorarios != null) {
                for (MedicoHospital mh : nuevosHorarios) {
                    mh.setMedico(medico);
                    em.persist(mh);
                }
            }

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
     * Obtiene todas las especialidades del médico
     * @param idMedico ID del médico
     * @return Lista de especialidades
     */
    public List<Especialidad> obtenerEspecialidadesMedico(int idMedico) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT e FROM Especialidad e " +
                "JOIN MedicoEspecialidad me ON e.idEspecialidad = me.especialidad.idEspecialidad " +
                "WHERE me.medico.idMedico = :idMedico " +
                "ORDER BY me.principal DESC, e.nombreEspecialidad", Especialidad.class)
                .setParameter("idMedico", idMedico)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Marca especialidad principal
     * @param idMedico ID del médico
     * @param idEspecialidad ID de la especialidad principal
     * @return true si se actualizó correctamente
     */
    public boolean establecerEspecialidadPrincipal(int idMedico, int idEspecialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            // Quitar marca de principal a todas las especialidades del médico
            em.createQuery("UPDATE MedicoEspecialidad me SET me.principal = false WHERE me.medico.idMedico = :idMedico")
              .setParameter("idMedico", idMedico)
              .executeUpdate();

            // Establecer nueva especialidad principal
            int updated = em.createQuery(
                "UPDATE MedicoEspecialidad me SET me.principal = true " +
                "WHERE me.medico.idMedico = :idMedico AND me.especialidad.idEspecialidad = :idEspecialidad")
                .setParameter("idMedico", idMedico)
                .setParameter("idEspecialidad", idEspecialidad)
                .executeUpdate();

            et.commit();
            return updated > 0;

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
     * Obtiene hospitales y horarios del médico
     * @param idMedico ID del médico
     * @return Lista de relaciones médico-hospital
     */
    public List<MedicoHospital> obtenerHospitalesDondeTrabaja(int idMedico) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT mh FROM MedicoHospital mh " +
                "JOIN FETCH mh.hospital " +
                "WHERE mh.medico.idMedico = :idMedico " +
                "ORDER BY mh.diaSemana, mh.horaInicio", MedicoHospital.class)
                .setParameter("idMedico", idMedico)
                .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Busca médico por ID
     * @param id ID del médico
     * @return Médico encontrado o null
     */
    public Medico buscarPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Medico.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Busca médico por email
     * @param email Email del médico
     * @return Médico encontrado o null
     */
    public Medico buscarPorEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT m FROM Medico m WHERE m.email = :email", Medico.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    /**
     * Busca médicos por especialidad
     * @param idEspecialidad ID de la especialidad
     * @return Lista de médicos con esa especialidad
     */
    public List<Medico> buscarPorEspecialidad(int idEspecialidad) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT DISTINCT m FROM Medico m " +
                "JOIN m.medicoEspecialidades me " +
                "WHERE me.especialidad.idEspecialidad = :idEspecialidad " +
                "ORDER BY m.nombre, m.apellido", Medico.class)
                .setParameter("idEspecialidad", idEspecialidad)
                .getResultList();
        } finally {
            em.close();
        }
    }
}