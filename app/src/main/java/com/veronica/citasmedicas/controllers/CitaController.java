package com.veronica.citasmedicas.controllers;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.veronica.citasmedicas.models.Cita;
import com.veronica.citasmedicas.models.MedicoHospital;
import com.veronica.citasmedicas.models.MedicoHospital.DiaSemana;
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
            Map<DayOfWeek, DiaSemana> mapaDias = Map.of(
                DayOfWeek.MONDAY, DiaSemana.lunes,
                DayOfWeek.TUESDAY, DiaSemana.martes,
                DayOfWeek.WEDNESDAY, DiaSemana.miercoles,
                DayOfWeek.THURSDAY, DiaSemana.jueves,
                DayOfWeek.FRIDAY, DiaSemana.viernes,
                DayOfWeek.SATURDAY, DiaSemana.sabado,
                DayOfWeek.SUNDAY, DiaSemana.domingo
            );
            DiaSemana diaSemana = mapaDias.get(fechaHora.getDayOfWeek());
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
     * Busca la próxima fecha/hora disponible de un médico en un hospital
     * @param idMedico ID del médico
     * @param idHospital ID del hospital
     * @param desde Fecha/hora a partir de la cual buscar
     * @return Texto descriptivo de la próxima disponibilidad, o null si no tiene horarios
     */
    public String obtenerProximaFechaDisponible(int idMedico, int idHospital, LocalDateTime desde) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<MedicoHospital> horarios = em.createQuery(
                "SELECT mh FROM MedicoHospital mh " +
                "WHERE mh.medico.idMedico = :idMedico " +
                "AND mh.hospital.idHospital = :idHospital " +
                "ORDER BY mh.horaInicio", MedicoHospital.class)
                .setParameter("idMedico", idMedico)
                .setParameter("idHospital", idHospital)
                .getResultList();

            if (horarios.isEmpty()) {
                return null;
            }

            Map<DayOfWeek, DiaSemana> mapaDias = Map.of(
                DayOfWeek.MONDAY, DiaSemana.lunes,
                DayOfWeek.TUESDAY, DiaSemana.martes,
                DayOfWeek.WEDNESDAY, DiaSemana.miercoles,
                DayOfWeek.THURSDAY, DiaSemana.jueves,
                DayOfWeek.FRIDAY, DiaSemana.viernes,
                DayOfWeek.SATURDAY, DiaSemana.sabado,
                DayOfWeek.SUNDAY, DiaSemana.domingo
            );

            // Agrupar horarios por día de la semana
            Map<DiaSemana, List<MedicoHospital>> porDia = new LinkedHashMap<>();
            for (MedicoHospital mh : horarios) {
                porDia.computeIfAbsent(mh.getDiaSemana(), k -> new ArrayList<>()).add(mh);
            }

            // Buscar desde la fecha indicada hasta 30 días adelante
            LocalDate fecha = desde.toLocalDate();
            for (int i = 0; i < 30; i++) {
                DiaSemana dia = mapaDias.get(fecha.getDayOfWeek());
                if (dia != null && porDia.containsKey(dia)) {
                    for (MedicoHospital mh : porDia.get(dia)) {
                        // Si es el mismo día, el horario debe tener tiempo restante
                        if (fecha.equals(desde.toLocalDate())) {
                            if (!mh.getHoraFin().isAfter(desde.toLocalTime())) {
                                continue;
                            }
                        }
                        String nombre = dia.name().substring(0, 1).toUpperCase() + dia.name().substring(1);
                        return nombre + " " + fecha + " de " + mh.getHoraInicio() + " a " + mh.getHoraFin()
                            + (mh.getConsultorio() != null ? " (Consultorio " + mh.getConsultorio() + ")" : "");
                    }
                }
                fecha = fecha.plusDays(1);
            }
            return null;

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
     * Cuenta citas por día para un mes, con filtros opcionales de médico y hospital
     * @param anio Año
     * @param mes Mes (1-12)
     * @param idMedico ID del médico (null para todos)
     * @param idHospital ID del hospital (null para todos)
     * @return Mapa de fecha → cantidad de citas
     */
    public Map<LocalDate, Long> contarCitasPorMes(int anio, int mes, Integer idMedico, Integer idHospital) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            YearMonth ym = YearMonth.of(anio, mes);
            LocalDate inicio = ym.atDay(1);
            LocalDate fin = ym.atEndOfMonth();

            StringBuilder jpql = new StringBuilder(
                "SELECT DATE(c.fechaHora), COUNT(c) FROM Cita c " +
                "WHERE DATE(c.fechaHora) BETWEEN :inicio AND :fin");
            if (idMedico != null) {
                jpql.append(" AND c.medico.idMedico = :idMedico");
            }
            if (idHospital != null) {
                jpql.append(" AND c.hospital.idHospital = :idHospital");
            }
            jpql.append(" GROUP BY DATE(c.fechaHora)");

            var query = em.createQuery(jpql.toString(), Object[].class)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin);
            if (idMedico != null) {
                query.setParameter("idMedico", idMedico);
            }
            if (idHospital != null) {
                query.setParameter("idHospital", idHospital);
            }

            Map<LocalDate, Long> resultado = new HashMap<>();
            for (Object[] row : query.getResultList()) {
                LocalDate fecha;
                if (row[0] instanceof LocalDate ld) {
                    fecha = ld;
                } else if (row[0] instanceof java.sql.Date sd) {
                    fecha = sd.toLocalDate();
                } else {
                    fecha = LocalDate.parse(row[0].toString());
                }
                resultado.put(fecha, (Long) row[1]);
            }
            return resultado;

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
     * Obtiene todas las citas de una fecha específica
     * @param fecha Fecha a consultar
     * @return Lista de citas en esa fecha
     */
    public List<Cita> obtenerCitasPorFecha(LocalDate fecha) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT c FROM Cita c " +
                "JOIN FETCH c.paciente " +
                "JOIN FETCH c.medico " +
                "JOIN FETCH c.hospital " +
                "JOIN FETCH c.especialidad " +
                "WHERE DATE(c.fechaHora) = :fecha " +
                "ORDER BY c.fechaHora", Cita.class)
                .setParameter("fecha", fecha)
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

    /**
     * Actualiza los datos de una cita existente
     * @param cita Cita con datos actualizados
     * @return Cita actualizada o null si hay conflicto de disponibilidad
     */
    public Cita actualizarCita(Cita cita) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            Cita citaOriginal = em.find(Cita.class, cita.getIdCita());
            if (citaOriginal == null) {
                return null;
            }

            // Si cambió fecha/hora o médico, verificar disponibilidad
            boolean cambioHorario = !citaOriginal.getFechaHora().equals(cita.getFechaHora()) ||
                                    !citaOriginal.getMedico().getIdMedico().equals(cita.getMedico().getIdMedico()) ||
                                    !citaOriginal.getHospital().getIdHospital().equals(cita.getHospital().getIdHospital());

            if (cambioHorario) {
                // Verificar disponibilidad excluyendo la cita actual
                Long countCitas = em.createQuery(
                    "SELECT COUNT(c) FROM Cita c " +
                    "WHERE c.medico.idMedico = :idMedico " +
                    "AND c.hospital.idHospital = :idHospital " +
                    "AND c.fechaHora = :fechaHora " +
                    "AND c.estado IN ('pendiente', 'confirmada') " +
                    "AND c.idCita != :idCita", Long.class)
                    .setParameter("idMedico", cita.getMedico().getIdMedico())
                    .setParameter("idHospital", cita.getHospital().getIdHospital())
                    .setParameter("fechaHora", cita.getFechaHora())
                    .setParameter("idCita", cita.getIdCita())
                    .getSingleResult();

                if (countCitas > 0) {
                    return null;
                }
            }

            Cita citaActualizada = em.merge(cita);
            et.commit();
            return citaActualizada;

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
     * Elimina una cita y su historial
     * @param idCita ID de la cita
     * @return true si se eliminó correctamente, false si está completada
     */
    public boolean eliminarCita(int idCita) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction et = em.getTransaction();

        try {
            et.begin();

            Cita cita = em.find(Cita.class, idCita);
            if (cita == null) {
                return false;
            }

            if (cita.getEstado() == Cita.EstadoCita.completada) {
                return false;
            }

            // Eliminar historial de la cita
            em.createQuery("DELETE FROM HistorialCita hc WHERE hc.cita.idCita = :id")
                .setParameter("id", idCita)
                .executeUpdate();

            em.remove(cita);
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