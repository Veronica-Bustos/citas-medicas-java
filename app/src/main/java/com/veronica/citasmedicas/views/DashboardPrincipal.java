package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.utils.JPAUtil;

/**
 * Vista principal del dashboard con estadísticas y resumen
 */
public class DashboardPrincipal extends JPanel {

    private SistemaCitasApp appPrincipal;

    // Componentes del dashboard
    private JPanel panelEstadisticas;
    private JPanel panelCitasHoy;
    private JPanel panelAccesosRapidos;
    private JPanel panelInfo;

    public DashboardPrincipal(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        cargarDatos();
    }

    /**
     * Inicializa los componentes del dashboard
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel lblTitulo = new JLabel("Dashboard - Sistema de Citas Médicas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel central con estadísticas
        JPanel panelCentral = new JPanel(new GridLayout(2, 2, 20, 20));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Estadísticas generales
        panelEstadisticas = crearPanelEstadisticas();
        panelCentral.add(panelEstadisticas);

        // Citas para hoy
        panelCitasHoy = crearPanelCitasHoy();
        panelCentral.add(panelCitasHoy);

        // Accesos rápidos
        panelAccesosRapidos = crearPanelAccesosRapidos();
        panelCentral.add(panelAccesosRapidos);

        // Panel informativo
        JPanel panelInfo = crearPanelInformacion();
        panelCentral.add(panelInfo);

        add(panelCentral, BorderLayout.CENTER);
    }

    /**
     * Crea el panel de estadísticas generales
     */
    private JPanel crearPanelEstadisticas() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Estadísticas Generales"));
        panel.setPreferredSize(new Dimension(300, 200));

        // Labels para estadísticas
        panel.add(new JLabel("Total Pacientes:"));
        panel.add(new JLabel("0", SwingConstants.RIGHT));

        panel.add(new JLabel("Total Médicos:"));
        panel.add(new JLabel("0", SwingConstants.RIGHT));

        panel.add(new JLabel("Citas para Hoy:"));
        panel.add(new JLabel("0", SwingConstants.RIGHT));

        panel.add(new JLabel("Ingresos del Mes:"));
        panel.add(new JLabel("$0.00", SwingConstants.RIGHT));

        return panel;
    }

    /**
     * Crea el panel de citas para hoy
     */
    private JPanel crearPanelCitasHoy() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Citas Programadas para Hoy"));

        // Lista de citas (placeholder)
        JTextArea txtCitas = new JTextArea(8, 20);
        txtCitas.setEditable(false);
        txtCitas.setText("No hay citas programadas para hoy.\n\nPróximas citas:\n- Ninguna");
        txtCitas.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(txtCitas);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crea el panel de accesos rápidos
     */
    private JPanel crearPanelAccesosRapidos() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Accesos Rápidos"));

        // Botones de acceso rápido
        JButton btnNuevoPaciente = new JButton("Nuevo Paciente");
        JButton btnProgramarCita = new JButton("Programar Cita");
        JButton btnVerCalendario = new JButton("Ver Calendario");
        JButton btnReportes = new JButton("Ver Reportes");

        // Configurar acciones
        btnNuevoPaciente.addActionListener(e -> appPrincipal.mostrarVista(SistemaCitasApp.VISTA_PACIENTES));
        btnProgramarCita.addActionListener(e -> appPrincipal.mostrarVista(SistemaCitasApp.VISTA_CALENDARIO));
        btnVerCalendario.addActionListener(e -> appPrincipal.mostrarVista(SistemaCitasApp.VISTA_CALENDARIO));
        btnReportes.addActionListener(e -> appPrincipal.mostrarVista(SistemaCitasApp.VISTA_REPORTES));

        panel.add(btnNuevoPaciente);
        panel.add(btnProgramarCita);
        panel.add(btnVerCalendario);
        panel.add(btnReportes);

        return panel;
    }

    /**
     * Crea el panel de información del sistema
     */
    private JPanel crearPanelInformacion() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Información del Sistema"));

        JTextArea txtInfo = new JTextArea();
        txtInfo.setEditable(false);

        // Verificar conexión a base de datos
        boolean dbConnected = JPAUtil.isConnected();
        String estadoBD = dbConnected ? "Conectada" : "No conectada";
        String estadoSistema = dbConnected ? "Operativo" : "Limitado (sin conexión a BD)";

        StringBuilder infoText = new StringBuilder();
        infoText.append("Sistema de Citas Médicas v1.0\n\n");
        infoText.append("Estado: ").append(estadoSistema).append("\n");
        infoText.append("Base de datos: ").append(estadoBD).append("\n");
        infoText.append("Última actualización: ").append(java.time.LocalDate.now()).append("\n\n");

        if (!dbConnected) {
            infoText.append("⚠️ ATENCIÓN: No se puede conectar a la base de datos\n\n");
            infoText.append("Información de conexión:\n");
            infoText.append(JPAUtil.getDatabaseInfo()).append("\n\n");
            infoText.append("Verifique que:\n");
            infoText.append("• El servidor MySQL esté ejecutándose\n");
            infoText.append("• La base de datos 'citas_medicas_db' exista\n");
            infoText.append("• Las credenciales sean correctas\n\n");
            infoText.append("La aplicación puede continuar, pero algunas\n");
            infoText.append("funcionalidades estarán limitadas.\n\n");
        }

        infoText.append("Funcionalidades disponibles:\n");
        infoText.append("• Gestión de pacientes\n");
        infoText.append("• Gestión de médicos\n");
        infoText.append("• Programación de citas\n");
        infoText.append("• Reportes y estadísticas");

        txtInfo.setText(infoText.toString());
        txtInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        txtInfo.setBackground(getBackground());

        panel.add(new JScrollPane(txtInfo), BorderLayout.CENTER);

        return panel;
    }

    /**
     * Carga los datos para mostrar en el dashboard
     */
    private void cargarDatos() {
        // Verificar conexión a base de datos antes de intentar cargar datos
        if (!JPAUtil.isConnected()) {
            // Mostrar mensaje de error en estadísticas
            actualizarEstadisticas(0L, 0L, 0L, BigDecimal.ZERO);

            // Mostrar mensaje en citas de hoy
            mostrarMensajeSinConexion();

            // Actualizar panel de información
            actualizarPanelInformacion();

            return;
        }

        try {
            // Obtener estadísticas del controlador de reportes
            Object[] estadisticas = appPrincipal.getReporteController().generarEstadisticasGenerales();

            if (estadisticas != null && estadisticas.length >= 4) {
                actualizarEstadisticas(
                    (Long) estadisticas[0],  // totalPacientes
                    (Long) estadisticas[1],  // totalMedicos
                    (Long) estadisticas[2],  // citasHoy
                    estadisticas[3]         // ingresosMes
                );
            }

            // Cargar citas de hoy
            cargarCitasHoy();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar datos del dashboard: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Actualiza las estadísticas mostradas
     */
    private void actualizarEstadisticas(Long totalPacientes, Long totalMedicos, Long citasHoy, Object ingresosMes) {
        Component[] components = panelEstadisticas.getComponents();

        if (components.length >= 8) {
            ((JLabel) components[1]).setText(totalPacientes.toString());     // Total Pacientes
            ((JLabel) components[3]).setText(totalMedicos.toString());       // Total Médicos
            ((JLabel) components[5]).setText(citasHoy.toString());           // Citas para Hoy

            String ingresosStr = ingresosMes instanceof BigDecimal ?
                "$" + ((BigDecimal) ingresosMes).toString() : "$0.00";
            ((JLabel) components[7]).setText(ingresosStr);                   // Ingresos del Mes
        }
    }

    /**
     * Carga y muestra las citas programadas para hoy
     */
    private void cargarCitasHoy() {
        try {
            var citasHoy = appPrincipal.getCitaController().obtenerCitasParaHoy();

            StringBuilder sb = new StringBuilder();
            sb.append("Citas programadas para hoy:\n\n");

            if (citasHoy.isEmpty()) {
                sb.append("No hay citas programadas para hoy.");
            } else {
                for (var cita : citasHoy) {
                    sb.append(String.format("%s - %s %s\n",
                        cita.getFechaHora().toLocalTime(),
                        cita.getPaciente().getNombre(),
                        cita.getPaciente().getApellido()));
                }
            }

            // Actualizar el área de texto de citas
            Component[] components = panelCitasHoy.getComponents();
            for (Component comp : components) {
                if (comp instanceof JScrollPane) {
                    JScrollPane scroll = (JScrollPane) comp;
                    Component view = scroll.getViewport().getView();
                    if (view instanceof JTextArea) {
                        ((JTextArea) view).setText(sb.toString());
                        break;
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error al cargar citas de hoy: " + e.getMessage());
        }
    }

    /**
     * Muestra mensaje cuando no hay conexión a la base de datos
     */
    private void mostrarMensajeSinConexion() {
        String mensaje = "⚠️ No se puede conectar a la base de datos\n\n" +
                        "No es posible cargar las citas programadas para hoy.\n" +
                        "Verifique la conexión a la base de datos para\n" +
                        "acceder a esta información.";

        // Actualizar el área de texto de citas
        Component[] components = panelCitasHoy.getComponents();
        for (Component comp : components) {
            if (comp instanceof JScrollPane) {
                JScrollPane scroll = (JScrollPane) comp;
                Component view = scroll.getViewport().getView();
                if (view instanceof JTextArea) {
                    ((JTextArea) view).setText(mensaje);
                    break;
                }
            }
        }
    }

    /**
     * Actualiza el panel de información del sistema
     */
    private void actualizarPanelInformacion() {
        // Recrear el panel de información para mostrar el estado actual
        Component[] components = getComponents();
        for (int i = 0; i < components.length; i++) {
            if (components[i] instanceof JPanel) {
                JPanel panel = (JPanel) components[i];
                if (panel.getBorder() != null &&
                    panel.getBorder() instanceof javax.swing.border.TitledBorder) {
                    javax.swing.border.TitledBorder titledBorder = (javax.swing.border.TitledBorder) panel.getBorder();
                    if ("Información del Sistema".equals(titledBorder.getTitle())) {
                        // Encontramos el panel de información, lo recreamos
                        JPanel nuevoPanelInfo = crearPanelInformacion();
                        remove(panel);
                        add(nuevoPanelInfo, BorderLayout.CENTER, i);
                        revalidate();
                        repaint();
                        break;
                    }
                }
            }
        }
    }

    /**
     * Actualiza los datos del dashboard
     */
    public void actualizarDatos() {
        cargarDatos();
    }
}
