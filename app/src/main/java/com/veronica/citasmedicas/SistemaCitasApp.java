package com.veronica.citasmedicas;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.veronica.citasmedicas.controllers.CitaController;
import com.veronica.citasmedicas.controllers.EspecialidadController;
import com.veronica.citasmedicas.controllers.HospitalController;
import com.veronica.citasmedicas.controllers.MedicoController;
import com.veronica.citasmedicas.controllers.PacienteController;
import com.veronica.citasmedicas.controllers.ReporteController;
import com.veronica.citasmedicas.controllers.SeguroMedicoController;
import com.veronica.citasmedicas.views.DashboardPrincipal;
import com.veronica.citasmedicas.views.VistaCalendarioCitas;
import com.veronica.citasmedicas.views.VistaListaMedicos;
import com.veronica.citasmedicas.views.VistaListaPacientes;
import com.veronica.citasmedicas.views.VistaReportes;

/**
 * Aplicación principal del Sistema de Citas Médicas
 * Implementa navegación con CardLayout y menú principal
 */
public class SistemaCitasApp extends JFrame {

    // Controladores
    private PacienteController pacienteController;
    private MedicoController medicoController;
    private CitaController citaController;
    private HospitalController hospitalController;
    private EspecialidadController especialidadController;
    private SeguroMedicoController seguroController;
    private ReporteController reporteController;

    // Componentes de navegación
    private JPanel panelContenido;
    private CardLayout cardLayout;
    private JMenuBar menuBar;

    // Vistas
    private DashboardPrincipal dashboardView;
    private VistaListaPacientes listaPacientesView;
    private VistaListaMedicos listaMedicosView;
    private VistaCalendarioCitas calendarioCitasView;
    private VistaReportes reportesView;

    // Constantes para nombres de vistas
    public static final String VISTA_DASHBOARD = "dashboard";
    public static final String VISTA_PACIENTES = "pacientes";
    public static final String VISTA_MEDICOS = "medicos";
    public static final String VISTA_CALENDARIO = "calendario";
    public static final String VISTA_REPORTES = "reportes";

    public SistemaCitasApp() {
        initControllers();
        initComponents();
        initViews();
        setupNavigation();
        mostrarVista(VISTA_DASHBOARD);
    }

    /**
     * Inicializa los controladores
     */
    private void initControllers() {
        pacienteController = new PacienteController();
        medicoController = new MedicoController();
        citaController = new CitaController();
        hospitalController = new HospitalController();
        especialidadController = new EspecialidadController();
        seguroController = new SeguroMedicoController();
        reporteController = new ReporteController();
    }

    /**
     * Inicializa componentes básicos de la interfaz
     */
    private void initComponents() {
        setTitle("Sistema de Citas Médicas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Layout principal
        setLayout(new BorderLayout());

        // Panel de contenido con CardLayout
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        add(panelContenido, BorderLayout.CENTER);

        // Barra de menú
        menuBar = crearMenuBar();
        setJMenuBar(menuBar);

        // Panel de estado inferior
        JPanel statusBar = crearStatusBar();
        add(statusBar, BorderLayout.SOUTH);
    }

    /**
     * Inicializa las vistas
     */
    private void initViews() {
        // Crear vistas implementadas
        dashboardView = new DashboardPrincipal(this);
        listaPacientesView = new VistaListaPacientes(this);
        listaMedicosView = new VistaListaMedicos(this);
        calendarioCitasView = new VistaCalendarioCitas(this);
        reportesView = new VistaReportes(this);

        // Registrar vistas en el CardLayout
        panelContenido.add(dashboardView, VISTA_DASHBOARD);
        panelContenido.add(listaPacientesView, VISTA_PACIENTES);
        panelContenido.add(listaMedicosView, VISTA_MEDICOS);
        panelContenido.add(calendarioCitasView, VISTA_CALENDARIO);
        panelContenido.add(reportesView, VISTA_REPORTES);
    }

    /**
     * Crea un panel básico con mensaje
     */
    private JPanel crearPanelBasico(String mensaje) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel(mensaje, SwingConstants.CENTER);
        label.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Configura la navegación entre vistas
     */
    private void setupNavigation() {
        // Los eventos de navegación se manejan desde las vistas individuales
        // y desde los items del menú
    }

    /**
     * Crea la barra de menú principal
     */
    private JMenuBar crearMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Menú Archivo
        JMenu menuArchivo = new JMenu("Archivo");
        menuArchivo.setMnemonic(KeyEvent.VK_A);

        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.setMnemonic(KeyEvent.VK_S);
        itemSalir.addActionListener(e -> System.exit(0));
        menuArchivo.add(itemSalir);

        // Menú Gestión
        JMenu menuGestion = new JMenu("Gestión");
        menuGestion.setMnemonic(KeyEvent.VK_G);

        JMenuItem itemPacientes = new JMenuItem("Pacientes");
        itemPacientes.setMnemonic(KeyEvent.VK_P);
        itemPacientes.addActionListener(e -> mostrarVista(VISTA_PACIENTES));
        menuGestion.add(itemPacientes);

        JMenuItem itemMedicos = new JMenuItem("Médicos");
        itemMedicos.setMnemonic(KeyEvent.VK_M);
        itemMedicos.addActionListener(e -> mostrarVista(VISTA_MEDICOS));
        menuGestion.add(itemMedicos);

        // Menú Citas
        JMenu menuCitas = new JMenu("Citas");
        menuCitas.setMnemonic(KeyEvent.VK_C);

        JMenuItem itemCalendario = new JMenuItem("Calendario de Citas");
        itemCalendario.setMnemonic(KeyEvent.VK_L);
        itemCalendario.addActionListener(e -> mostrarVista(VISTA_CALENDARIO));
        menuCitas.add(itemCalendario);

        // Menú Reportes
        JMenu menuReportes = new JMenu("Reportes");
        menuReportes.setMnemonic(KeyEvent.VK_R);

        JMenuItem itemVerReportes = new JMenuItem("Ver Reportes");
        itemVerReportes.setMnemonic(KeyEvent.VK_V);
        itemVerReportes.addActionListener(e -> mostrarVista(VISTA_REPORTES));
        menuReportes.add(itemVerReportes);

        // Menú Ayuda
        JMenu menuAyuda = new JMenu("Ayuda");
        menuAyuda.setMnemonic(KeyEvent.VK_Y);

        JMenuItem itemAcerca = new JMenuItem("Acerca de");
        itemAcerca.setMnemonic(KeyEvent.VK_A);
        itemAcerca.addActionListener(e -> mostrarDialogoAcerca());
        menuAyuda.add(itemAcerca);

        // Agregar menús a la barra
        menuBar.add(menuArchivo);
        menuBar.add(menuGestion);
        menuBar.add(menuCitas);
        menuBar.add(menuReportes);
        menuBar.add(menuAyuda);

        return menuBar;
    }

    /**
     * Crea la barra de estado inferior
     */
    private JPanel crearStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());

        JLabel statusLabel = new JLabel("Sistema de Citas Médicas v1.0 - Listo");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        statusBar.add(statusLabel, BorderLayout.WEST);

        // Espacio para información adicional (hora, usuario, etc.)
        JLabel infoLabel = new JLabel("Usuario: Admin");
        infoLabel.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        statusBar.add(infoLabel, BorderLayout.EAST);

        return statusBar;
    }

    /**
     * Muestra una vista específica
     */
    public void mostrarVista(String nombreVista) {
        cardLayout.show(panelContenido, nombreVista);

        // Actualizar título de la ventana según la vista
        switch (nombreVista) {
            case VISTA_DASHBOARD:
                setTitle("Sistema de Citas Médicas - Dashboard");
                break;
            case VISTA_PACIENTES:
                setTitle("Sistema de Citas Médicas - Gestión de Pacientes");
                break;
            case VISTA_MEDICOS:
                setTitle("Sistema de Citas Médicas - Gestión de Médicos");
                break;
            case VISTA_CALENDARIO:
                setTitle("Sistema de Citas Médicas - Calendario de Citas");
                break;
            case VISTA_REPORTES:
                setTitle("Sistema de Citas Médicas - Reportes");
                break;
        }
    }

    /**
     * Muestra el diálogo "Acerca de"
     */
    private void mostrarDialogoAcerca() {
        JOptionPane.showMessageDialog(this,
            "Sistema de Citas Médicas v1.0\n\n" +
            "Desarrollado como proyecto de aprendizaje Java\n" +
            "Tecnologías: Java Swing, JPA/Hibernate, MySQL\n\n" +
            "© 2025 - Proyecto de Aprendizaje",
            "Acerca de",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // Getters para controladores (accesibles desde las vistas)
    public PacienteController getPacienteController() {
        return pacienteController;
    }

    public MedicoController getMedicoController() {
        return medicoController;
    }

    public CitaController getCitaController() {
        return citaController;
    }

    public HospitalController getHospitalController() {
        return hospitalController;
    }

    public EspecialidadController getEspecialidadController() {
        return especialidadController;
    }

    public SeguroMedicoController getSeguroController() {
        return seguroController;
    }

    public ReporteController getReporteController() {
        return reporteController;
    }

    /**
     * Método principal para iniciar la aplicación
     */
    public static void main(String[] args) {
        // Iniciar aplicación en EDT
        SwingUtilities.invokeLater(() -> {
            new SistemaCitasApp().setVisible(true);
        });
    }
}
