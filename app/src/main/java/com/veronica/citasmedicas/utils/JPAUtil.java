package com.veronica.citasmedicas.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Clase utilitaria para gestionar el EntityManagerFactory de JPA
 */
public class JPAUtil {

    private static final String PERSISTENCE_UNIT_NAME = "citasmedicasPU";
    private static EntityManagerFactory entityManagerFactory;
    private static boolean initialized = false;
    private static Exception lastConnectionError = null;

    /**
     * Inicializa el EntityManagerFactory de forma lazy
     */
    private static void initializeEntityManagerFactory() {
        if (!initialized) {
            try {
                entityManagerFactory = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
                initialized = true;
                lastConnectionError = null;
            } catch (Throwable ex) {
                System.err.println("Error al crear EntityManagerFactory: " + ex.getMessage());
                lastConnectionError = (Exception) ex;
                entityManagerFactory = null;
                initialized = true; // Marcar como intentado
            }
        }
    }

    /**
     * Obtiene el EntityManagerFactory
     * @return EntityManagerFactory o null si no se pudo inicializar
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        initializeEntityManagerFactory();
        return entityManagerFactory;
    }

    /**
     * Crea un nuevo EntityManager
     * @return EntityManager o null si no hay conexión
     */
    public static EntityManager getEntityManager() {
        EntityManagerFactory emf = getEntityManagerFactory();
        return emf != null ? emf.createEntityManager() : null;
    }

    /**
     * Verifica si hay conexión a la base de datos
     * @return true si está conectado, false en caso contrario
     */
    public static boolean isConnected() {
        EntityManagerFactory emf = getEntityManagerFactory();
        if (emf == null) {
            return false;
        }
        try {
            EntityManager em = emf.createEntityManager();
            em.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obtiene la última excepción de conexión
     * @return Exception o null si no hay error
     */
    public static Exception getLastConnectionError() {
        return lastConnectionError;
    }

    /**
     * Obtiene información de la base de datos configurada
     * @return String con información de conexión
     */
    public static String getDatabaseInfo() {
        return "MySQL - Host: 127.0.0.1:3306, Database: citas_medicas_db, User: app";
    }

    /**
     * Cierra el EntityManagerFactory
     */
    public static void close() {
        if (entityManagerFactory != null && entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
