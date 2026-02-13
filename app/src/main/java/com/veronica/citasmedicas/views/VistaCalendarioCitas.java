package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;

/**
 * Vista de calendario para visualizar y gestionar citas médicas
 * Incluye calendario mensual y lista de citas del día seleccionado
 */
public class VistaCalendarioCitas extends JPanel {

    private SistemaCitasApp appPrincipal;

    // Componentes principales
    // private JCalendar calendario; // JCalendar no disponible, usar JSpinner con fecha
    private JSpinner spinnerFecha;
    private JTable tablaCitasDia;
    private DefaultTableModel modeloTablaCitas;

    // Paneles
    private JPanel panelCalendario;
    private JPanel panelListaCitas;
    private JPanel panelFiltros;

    // Controles de filtro
    private JComboBox<String> comboFiltroMedico;
    private JComboBox<String> comboFiltroHospital;
    private JButton btnNuevaCita;
    private JButton btnEditarCita;
    private JButton btnEliminarCita;
    private JButton btnRefrescar;

    // Fecha seleccionada
    private LocalDate fechaSeleccionada;

    public VistaCalendarioCitas(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        configurarEventos();
        cargarFiltros();
        // Cargar citas del día actual
        fechaSeleccionada = LocalDate.now();
        cargarCitasDia(fechaSeleccionada);
    }

    /**
     * Inicializa los componentes de la vista
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel lblTitulo = new JLabel("Calendario de Citas Médicas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel principal dividido
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.6);

        // Panel izquierdo: Selector de fecha
        panelCalendario = new JPanel(new BorderLayout());
        panelCalendario.setBorder(BorderFactory.createTitledBorder("Seleccionar Fecha"));

        JPanel panelSelectorFecha = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelSelectorFecha.add(new JLabel("Fecha:"));
        spinnerFecha = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd");
        spinnerFecha.setEditor(dateEditor);
        spinnerFecha.setValue(new Date()); // Fecha actual
        panelSelectorFecha.add(spinnerFecha);

        JButton btnSeleccionarFecha = new JButton("Ver Citas");
        btnSeleccionarFecha.addActionListener(e -> {
            Date fechaSeleccionadaDate = (Date) spinnerFecha.getValue();
            fechaSeleccionada = new java.sql.Date(fechaSeleccionadaDate.getTime()).toLocalDate();
            cargarCitasDia(fechaSeleccionada);
        });
        panelSelectorFecha.add(btnSeleccionarFecha);

        panelCalendario.add(panelSelectorFecha, BorderLayout.CENTER);

        // Información adicional
        JTextArea infoCalendario = new JTextArea(
            "Seleccione una fecha y haga clic en 'Ver Citas' para mostrar las citas programadas.\n\n" +
            "También puede usar los filtros de médico y hospital para refinar los resultados.");
        infoCalendario.setEditable(false);
        infoCalendario.setBackground(getBackground());
        infoCalendario.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelCalendario.add(infoCalendario, BorderLayout.SOUTH);
        splitPane.setLeftComponent(panelCalendario);

        // Panel derecho: Lista de citas del día
        panelListaCitas = new JPanel(new BorderLayout());
        panelListaCitas.setBorder(BorderFactory.createTitledBorder("Citas del Día Seleccionado"));

        // Panel de filtros
        panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.add(new JLabel("Médico:"));
        comboFiltroMedico = new JComboBox<>();
        comboFiltroMedico.addItem("Todos");
        panelFiltros.add(comboFiltroMedico);

        panelFiltros.add(new JLabel("Hospital:"));
        comboFiltroHospital = new JComboBox<>();
        comboFiltroHospital.addItem("Todos");
        panelFiltros.add(comboFiltroHospital);

        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> refrescarVista());
        panelFiltros.add(btnRefrescar);

        panelListaCitas.add(panelFiltros, BorderLayout.NORTH);

        // Tabla de citas
        String[] columnas = {"Hora", "Paciente", "Médico", "Especialidad", "Estado", "Motivo"};
        modeloTablaCitas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCitasDia = new JTable(modeloTablaCitas);
        tablaCitasDia.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCitasDia.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    editarCitaSeleccionada();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaCitasDia);
        panelListaCitas.add(scrollPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));

        btnNuevaCita = new JButton("Nueva Cita");
        btnNuevaCita.addActionListener(e -> abrirProgramarCita());
        panelBotones.add(btnNuevaCita);

        btnEditarCita = new JButton("Editar Cita");
        btnEditarCita.addActionListener(e -> editarCitaSeleccionada());
        btnEditarCita.setEnabled(false);
        panelBotones.add(btnEditarCita);

        btnEliminarCita = new JButton("Eliminar Cita");
        btnEliminarCita.addActionListener(e -> eliminarCitaSeleccionada());
        btnEliminarCita.setEnabled(false);
        panelBotones.add(btnEliminarCita);

        panelListaCitas.add(panelBotones, BorderLayout.SOUTH);

        splitPane.setRightComponent(panelListaCitas);
        add(splitPane, BorderLayout.CENTER);

        // Configurar eventos de selección de tabla
        tablaCitasDia.getSelectionModel().addListSelectionListener(e -> {
            boolean haySeleccion = tablaCitasDia.getSelectedRow() >= 0;
            btnEditarCita.setEnabled(haySeleccion);
            btnEliminarCita.setEnabled(haySeleccion);
        });
    }

    /**
     * Configura los eventos de los componentes
     */
    private void configurarEventos() {
        // Eventos de filtros
        comboFiltroMedico.addActionListener(e -> aplicarFiltros());
        comboFiltroHospital.addActionListener(e -> aplicarFiltros());
    }

    /**
     * Carga los filtros de médico y hospital
     */
    private void cargarFiltros() {
        try {
            // Cargar médicos
            var medicos = appPrincipal.getMedicoController().listarMedicos();
            comboFiltroMedico.removeAllItems();
            comboFiltroMedico.addItem("Todos");
            for (var medico : medicos) {
                comboFiltroMedico.addItem(medico.getNombre() + " " + medico.getApellido());
            }

            // Cargar hospitales
            var hospitales = appPrincipal.getHospitalController().listarHospitales();
            comboFiltroHospital.removeAllItems();
            comboFiltroHospital.addItem("Todos");
            for (var hospital : hospitales) {
                comboFiltroHospital.addItem(hospital.getNombreHospital());
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar filtros: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Carga las citas del día seleccionado
     */
    private void cargarCitasDia(LocalDate fecha) {
        try {
            // Obtener todas las citas del día
            java.sql.Date sqlDate = java.sql.Date.valueOf(fecha);
            var todasCitas = appPrincipal.getCitaController().obtenerCitasPorMedico(0, sqlDate); // ID 0 para obtener todas

            // Aplicar filtros
            String filtroMedico = (String) comboFiltroMedico.getSelectedItem();
            String filtroHospital = (String) comboFiltroHospital.getSelectedItem();

            modeloTablaCitas.setRowCount(0);

            for (var cita : todasCitas) {
                // Aplicar filtros
                boolean mostrarCita = true;

                if (filtroMedico != null && !"Todos".equals(filtroMedico)) {
                    String nombreMedico = cita.getMedico().getNombre() + " " + cita.getMedico().getApellido();
                    if (!filtroMedico.equals(nombreMedico)) {
                        mostrarCita = false;
                    }
                }

                if (filtroHospital != null && !"Todos".equals(filtroHospital)) {
                    if (!filtroHospital.equals(cita.getHospital().getNombreHospital())) {
                        mostrarCita = false;
                    }
                }

                if (mostrarCita) {
                    Object[] fila = {
                        cita.getFechaHora().toLocalTime().toString(),
                        cita.getPaciente().getNombre() + " " + cita.getPaciente().getApellido(),
                        cita.getMedico().getNombre() + " " + cita.getMedico().getApellido(),
                        cita.getEspecialidad().getNombreEspecialidad(),
                        cita.getEstado().toString(),
                        cita.getMotivo()
                    };
                    modeloTablaCitas.addRow(fila);
                }
            }

            // Actualizar título del panel
            ((javax.swing.border.TitledBorder) panelListaCitas.getBorder())
                .setTitle("Citas del " + fecha.toString() + " (" + modeloTablaCitas.getRowCount() + " citas)");
            panelListaCitas.repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar citas del día: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Aplica los filtros seleccionados
     */
    private void aplicarFiltros() {
        if (fechaSeleccionada != null) {
            cargarCitasDia(fechaSeleccionada);
        }
    }

    /**
     * Abre la vista para programar una nueva cita
     */
    private void abrirProgramarCita() {
        // Cambiar a la vista de programación de citas
        appPrincipal.mostrarVista(SistemaCitasApp.VISTA_CALENDARIO); // Por ahora queda en la misma vista

        JOptionPane.showMessageDialog(this,
            "Funcionalidad de programar cita próximamente disponible.\n" +
            "Use el menú Gestión > Pacientes para gestionar pacientes,\n" +
            "y Gestión > Médicos para gestionar médicos.",
            "Próximamente",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Edita la cita seleccionada
     */
    private void editarCitaSeleccionada() {
        int filaSeleccionada = tablaCitasDia.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        JOptionPane.showMessageDialog(this,
            "Funcionalidad de editar cita próximamente disponible.",
            "Próximamente",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Elimina la cita seleccionada
     */
    private void eliminarCitaSeleccionada() {
        int filaSeleccionada = tablaCitasDia.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        String hora = (String) modeloTablaCitas.getValueAt(filaSeleccionada, 0);
        String paciente = (String) modeloTablaCitas.getValueAt(filaSeleccionada, 1);
        String medico = (String) modeloTablaCitas.getValueAt(filaSeleccionada, 2);

        int opcion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea eliminar la cita?\n\n" +
            "Hora: " + hora + "\n" +
            "Paciente: " + paciente + "\n" +
            "Médico: " + medico,
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(this,
                "Funcionalidad de eliminar cita próximamente disponible.",
                "Próximamente",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Refresca la vista completa
     */
    private void refrescarVista() {
        cargarFiltros();
        if (fechaSeleccionada != null) {
            cargarCitasDia(fechaSeleccionada);
        }
    }

    /**
     * Método para actualizar la vista cuando se cambia de fecha programáticamente
     */
    public void setFechaSeleccionada(LocalDate fecha) {
        this.fechaSeleccionada = fecha;
        spinnerFecha.setValue(java.sql.Date.valueOf(fecha));
        cargarCitasDia(fecha);
    }

    /**
     * Refresca los datos de la vista
     */
    public void refrescarDatos() {
        refrescarVista();
    }
}