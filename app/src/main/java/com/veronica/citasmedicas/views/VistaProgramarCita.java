package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Cita;
import com.veronica.citasmedicas.models.Especialidad;
import com.veronica.citasmedicas.models.Hospital;
import com.veronica.citasmedicas.models.Medico;
import com.veronica.citasmedicas.models.MedicoHospital;
import com.veronica.citasmedicas.models.Paciente;

/**
 * Vista para programar citas médicas con validación de disponibilidad
 * Implementa un wizard paso a paso para seleccionar paciente, especialidad, médico y horario
 */
public class VistaProgramarCita extends JPanel {

    private SistemaCitasApp appPrincipal;

    // Componentes del wizard
    private JTabbedPane tabbedPane;
    private JPanel panelPaso1; // Selección de paciente
    private JPanel panelPaso2; // Selección de especialidad
    private JPanel panelPaso3; // Selección de médico y hospital
    private JPanel panelPaso4; // Confirmación y programación

    // Componentes para cada paso
    private JComboBox<Paciente> comboPacientes;
    private JComboBox<Especialidad> comboEspecialidades;
    private JTable tablaDisponibilidad;
    private DefaultTableModel modeloTablaDisponibilidad;
    private JTextArea txtMotivo;
    private JTextArea txtNotas;
    private JLabel lblCostoEstimado;
    private JButton btnProgramar;
    private JButton btnCancelar;

    // Datos seleccionados
    private Paciente pacienteSeleccionado;
    private Especialidad especialidadSeleccionada;
    private Medico medicoSeleccionado;
    private Hospital hospitalSeleccionado;
    private LocalDateTime fechaHoraSeleccionada;

    public VistaProgramarCita(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        cargarDatosIniciales();
    }

    /**
     * Inicializa los componentes del wizard
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel lblTitulo = new JLabel("Programar Nueva Cita Médica", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // TabbedPane para el wizard
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));

        // Paso 1: Selección de paciente
        panelPaso1 = crearPanelSeleccionPaciente();
        tabbedPane.addTab("1. Seleccionar Paciente", panelPaso1);

        // Paso 2: Selección de especialidad
        panelPaso2 = crearPanelSeleccionEspecialidad();
        tabbedPane.addTab("2. Seleccionar Especialidad", panelPaso2);

        // Paso 3: Selección de médico y horario
        panelPaso3 = crearPanelSeleccionMedicoHorario();
        tabbedPane.addTab("3. Seleccionar Médico y Horario", panelPaso3);

        // Paso 4: Confirmación
        panelPaso4 = crearPanelConfirmacion();
        tabbedPane.addTab("4. Confirmar Cita", panelPaso4);

        // Deshabilitar pestañas inicialmente
        tabbedPane.setEnabledAt(1, false);
        tabbedPane.setEnabledAt(2, false);
        tabbedPane.setEnabledAt(3, false);

        add(tabbedPane, BorderLayout.CENTER);

        // Panel de botones inferior
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAnterior = new JButton("Anterior");
        JButton btnSiguiente = new JButton("Siguiente");
        btnProgramar = new JButton("Programar Cita");
        btnCancelar = new JButton("Cancelar");

        btnAnterior.addActionListener(e -> navegarPaso(-1));
        btnSiguiente.addActionListener(e -> navegarPaso(1));
        btnProgramar.addActionListener(e -> programarCita());
        btnCancelar.addActionListener(e -> cancelarProgramacion());

        panelBotones.add(btnAnterior);
        panelBotones.add(btnSiguiente);
        panelBotones.add(btnProgramar);
        panelBotones.add(btnCancelar);

        // Estado inicial de botones
        btnAnterior.setEnabled(false);
        btnProgramar.setVisible(false);

        add(panelBotones, BorderLayout.SOUTH);
    }

    /**
     * Crea el panel para selección de paciente
     */
    private JPanel crearPanelSeleccionPaciente() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Seleccionar Paciente:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboPacientes = new JComboBox<>();
        comboPacientes.addActionListener(e -> {
            pacienteSeleccionado = (Paciente) comboPacientes.getSelectedItem();
            validarPaso1();
        });
        panel.add(comboPacientes, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        JTextArea infoPaciente = new JTextArea("Información del paciente seleccionado aparecerá aquí.");
        infoPaciente.setEditable(false);
        infoPaciente.setBackground(getBackground());
        infoPaciente.setBorder(BorderFactory.createTitledBorder("Información del Paciente"));
        panel.add(infoPaciente, gbc);

        return panel;
    }

    /**
     * Crea el panel para selección de especialidad
     */
    private JPanel crearPanelSeleccionEspecialidad() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        panel.add(new JLabel("Seleccionar Especialidad Médica:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboEspecialidades = new JComboBox<>();
        comboEspecialidades.addActionListener(e -> {
            especialidadSeleccionada = (Especialidad) comboEspecialidades.getSelectedItem();
            validarPaso2();
        });
        panel.add(comboEspecialidades, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        JTextArea descripcionEspecialidad = new JTextArea("Descripción de la especialidad aparecerá aquí.");
        descripcionEspecialidad.setEditable(false);
        descripcionEspecialidad.setBackground(getBackground());
        descripcionEspecialidad.setBorder(BorderFactory.createTitledBorder("Descripción"));
        descripcionEspecialidad.setLineWrap(true);
        descripcionEspecialidad.setWrapStyleWord(true);
        panel.add(descripcionEspecialidad, gbc);

        return panel;
    }

    /**
     * Crea el panel para selección de médico y horario
     */
    private JPanel crearPanelSeleccionMedicoHorario() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Panel superior con filtros
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.add(new JLabel("Fecha:"));
        JSpinner spinnerFecha = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd");
        spinnerFecha.setEditor(dateEditor);
        panelFiltros.add(spinnerFecha);

        JButton btnBuscarDisponibilidad = new JButton("Buscar Disponibilidad");
        btnBuscarDisponibilidad.addActionListener(e -> buscarDisponibilidad(spinnerFecha));
        panelFiltros.add(btnBuscarDisponibilidad);

        panel.add(panelFiltros, BorderLayout.NORTH);

        // Tabla de disponibilidad
        String[] columnas = {"Médico", "Hospital", "Horario", "Consultorio", "Disponible"};
        modeloTablaDisponibilidad = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaDisponibilidad = new JTable(modeloTablaDisponibilidad);
        tablaDisponibilidad.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaDisponibilidad.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    seleccionarHorario();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaDisponibilidad);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel inferior con información de selección
        JPanel panelSeleccion = new JPanel(new BorderLayout());
        JTextArea infoSeleccion = new JTextArea("Seleccione un horario disponible haciendo doble clic.");
        infoSeleccion.setEditable(false);
        infoSeleccion.setBackground(getBackground());
        infoSeleccion.setBorder(BorderFactory.createTitledBorder("Selección Actual"));
        panelSeleccion.add(infoSeleccion, BorderLayout.CENTER);

        panel.add(panelSeleccion, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panel de confirmación
     */
    private JPanel crearPanelConfirmacion() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Información de la cita
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Paciente:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(new JLabel(""), gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        panel.add(new JLabel("Especialidad:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(new JLabel(""), gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        panel.add(new JLabel("Médico:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(new JLabel(""), gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        panel.add(new JLabel("Hospital:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(new JLabel(""), gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        panel.add(new JLabel("Fecha y Hora:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panel.add(new JLabel(""), gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panel.add(new JLabel("Costo Estimado:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        lblCostoEstimado = new JLabel("$0.00");
        lblCostoEstimado.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(lblCostoEstimado, gbc);

        // Motivo y notas
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        panel.add(new JLabel("Motivo de la consulta:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtMotivo = new JTextArea(2, 20);
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        JScrollPane scrollMotivo = new JScrollPane(txtMotivo);
        panel.add(scrollMotivo, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.0;
        panel.add(new JLabel("Notas adicionales:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        txtNotas = new JTextArea(3, 20);
        txtNotas.setLineWrap(true);
        txtNotas.setWrapStyleWord(true);
        JScrollPane scrollNotas = new JScrollPane(txtNotas);
        panel.add(scrollNotas, gbc);

        return panel;
    }

    /**
     * Carga los datos iniciales
     */
    private void cargarDatosIniciales() {
        try {
            // Cargar pacientes
            List<Paciente> pacientes = appPrincipal.getPacienteController().listarPacientes();
            comboPacientes.removeAllItems();
            for (Paciente paciente : pacientes) {
                comboPacientes.addItem(paciente);
            }

            // Cargar especialidades
            List<Especialidad> especialidades = appPrincipal.getEspecialidadController().listarEspecialidades();
            comboEspecialidades.removeAllItems();
            for (Especialidad especialidad : especialidades) {
                comboEspecialidades.addItem(especialidad);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar datos iniciales: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Navega entre pasos del wizard
     */
    private void navegarPaso(int direccion) {
        int currentIndex = tabbedPane.getSelectedIndex();
        int newIndex = currentIndex + direccion;

        if (newIndex >= 0 && newIndex < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(newIndex);
            actualizarEstadoBotones();
        }
    }

    /**
     * Actualiza el estado de los botones según el paso actual
     */
    private void actualizarEstadoBotones() {
        int currentIndex = tabbedPane.getSelectedIndex();

        // Habilitar pestañas según progreso
        tabbedPane.setEnabledAt(1, pacienteSeleccionado != null);
        tabbedPane.setEnabledAt(2, especialidadSeleccionada != null);
        tabbedPane.setEnabledAt(3, medicoSeleccionado != null && fechaHoraSeleccionada != null);

        // Mostrar/ocultar botones según el paso
        // (Esta lógica se implementaría en el panel de botones)
    }

    /**
     * Valida el paso 1
     */
    private void validarPaso1() {
        tabbedPane.setEnabledAt(1, pacienteSeleccionado != null);
    }

    /**
     * Valida el paso 2
     */
    private void validarPaso2() {
        tabbedPane.setEnabledAt(2, especialidadSeleccionada != null);
    }

    /**
     * Busca disponibilidad de médicos para la fecha seleccionada
     */
    private void buscarDisponibilidad(JSpinner spinnerFecha) {
        if (especialidadSeleccionada == null) {
            JOptionPane.showMessageDialog(this,
                "Primero debe seleccionar una especialidad.",
                "Especialidad requerida",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.util.Date fechaUtil = (java.util.Date) spinnerFecha.getValue();
            LocalDate fecha = new java.sql.Date(fechaUtil.getTime()).toLocalDate();

            // Obtener médicos disponibles para la especialidad
            List<Medico> medicos = appPrincipal.getEspecialidadController().obtenerMedicosPorEspecialidad(
                especialidadSeleccionada.getNombreEspecialidad());

            modeloTablaDisponibilidad.setRowCount(0);

            for (Medico medico : medicos) {
                // Obtener horarios del médico
                List<MedicoHospital> horarios = appPrincipal.getMedicoController().obtenerHospitalesDondeTrabaja(medico.getIdMedico());

                for (MedicoHospital horario : horarios) {
                    // Verificar si el día de la semana coincide
                    String diaSemana = fecha.getDayOfWeek().toString().toLowerCase();
                    if (horario.getDiaSemana().toString().equals(diaSemana)) {

                        // Generar horarios disponibles (cada 30 minutos)
                        LocalTime horaInicio = horario.getHoraInicio();
                        LocalTime horaFin = horario.getHoraFin();

                        LocalTime horaActual = horaInicio;
                        while (horaActual.isBefore(horaFin)) {
                            LocalDateTime fechaHora = LocalDateTime.of(fecha, horaActual);

                            // Verificar disponibilidad
                            boolean disponible = appPrincipal.getCitaController().verificarDisponibilidad(
                                medico.getIdMedico(),
                                horario.getHospital().getIdHospital(),
                                fechaHora);

                            // Agregar fila a la tabla
                            Object[] fila = {
                                medico.getNombre() + " " + medico.getApellido(),
                                horario.getHospital().getNombreHospital(),
                                horaActual.toString(),
                                horario.getConsultorio() != null ? horario.getConsultorio() : "N/A",
                                disponible ? "Sí" : "No"
                            };

                            modeloTablaDisponibilidad.addRow(fila);

                            // Avanzar 30 minutos
                            horaActual = horaActual.plusMinutes(30);
                        }
                    }
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar disponibilidad: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Selecciona un horario de la tabla
     */
    private void seleccionarHorario() {
        int filaSeleccionada = tablaDisponibilidad.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        try {
            String nombreMedico = (String) modeloTablaDisponibilidad.getValueAt(filaSeleccionada, 0);
            String nombreHospital = (String) modeloTablaDisponibilidad.getValueAt(filaSeleccionada, 1);
            String horarioStr = (String) modeloTablaDisponibilidad.getValueAt(filaSeleccionada, 2);
            String disponible = (String) modeloTablaDisponibilidad.getValueAt(filaSeleccionada, 4);

            if (!"Sí".equals(disponible)) {
                JOptionPane.showMessageDialog(this,
                    "Este horario no está disponible.",
                    "Horario no disponible",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Buscar médico y hospital por nombre
            List<Medico> medicos = appPrincipal.getMedicoController().listarMedicos();
            for (Medico medico : medicos) {
                if ((medico.getNombre() + " " + medico.getApellido()).equals(nombreMedico)) {
                    medicoSeleccionado = medico;
                    break;
                }
            }

            List<Hospital> hospitales = appPrincipal.getHospitalController().listarHospitales();
            for (Hospital hospital : hospitales) {
                if (hospital.getNombreHospital().equals(nombreHospital)) {
                    hospitalSeleccionado = hospital;
                    break;
                }
            }

            // Parsear fecha y hora
            LocalTime hora = LocalTime.parse(horarioStr);
            // Obtener fecha del spinner (esto debería mejorarse)
            fechaHoraSeleccionada = LocalDateTime.of(LocalDate.now(), hora); // Temporal

            // Habilitar paso 4
            tabbedPane.setEnabledAt(3, true);
            tabbedPane.setSelectedIndex(3);

            // Actualizar información en el panel de confirmación
            actualizarPanelConfirmacion();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al seleccionar horario: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Actualiza la información en el panel de confirmación
     */
    private void actualizarPanelConfirmacion() {
        if (pacienteSeleccionado == null || especialidadSeleccionada == null ||
            medicoSeleccionado == null || hospitalSeleccionado == null || fechaHoraSeleccionada == null) {
            return;
        }

        // Calcular costo
        java.math.BigDecimal costo = appPrincipal.getCitaController().calcularCostoCita(
            especialidadSeleccionada.getIdEspecialidad(),
            hospitalSeleccionado.getIdHospital());

        lblCostoEstimado.setText("$" + costo.toString());

        // Actualizar labels (esto requiere acceso a los componentes del panel 4)
        // Por simplicidad, esta funcionalidad se implementaría completamente
    }

    /**
     * Programa la cita
     */
    private void programarCita() {
        if (pacienteSeleccionado == null || especialidadSeleccionada == null ||
            medicoSeleccionado == null || hospitalSeleccionado == null || fechaHoraSeleccionada == null) {
            JOptionPane.showMessageDialog(this,
                "Debe completar todos los pasos antes de programar la cita.",
                "Información incompleta",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (txtMotivo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Debe especificar el motivo de la consulta.",
                "Motivo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtMotivo.requestFocus();
            return;
        }

        try {
            // Crear la cita
            Cita nuevaCita = new Cita(
                pacienteSeleccionado,
                medicoSeleccionado,
                hospitalSeleccionado,
                especialidadSeleccionada,
                fechaHoraSeleccionada,
                30, // duración por defecto
                Cita.EstadoCita.pendiente,
                txtMotivo.getText().trim(),
                txtNotas.getText().trim(),
                appPrincipal.getCitaController().calcularCostoCita(
                    especialidadSeleccionada.getIdEspecialidad(),
                    hospitalSeleccionado.getIdHospital())
            );

            Cita citaProgramada = appPrincipal.getCitaController().programarCita(nuevaCita);

            if (citaProgramada != null) {
                JOptionPane.showMessageDialog(this,
                    "Cita programada exitosamente para el " +
                    fechaHoraSeleccionada.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    "Cita Programada",
                    JOptionPane.INFORMATION_MESSAGE);

                // Limpiar formulario y volver al inicio
                limpiarFormulario();
                tabbedPane.setSelectedIndex(0);

            } else {
                JOptionPane.showMessageDialog(this,
                    "No se pudo programar la cita. El horario podría no estar disponible.",
                    "Error al programar",
                    JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al programar la cita: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Cancela la programación y limpia el formulario
     */
    private void cancelarProgramacion() {
        int opcion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea cancelar la programación de la cita?",
            "Cancelar Programación",
            JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            limpiarFormulario();
            appPrincipal.mostrarVista(SistemaCitasApp.VISTA_DASHBOARD);
        }
    }

    /**
     * Limpia el formulario
     */
    private void limpiarFormulario() {
        pacienteSeleccionado = null;
        especialidadSeleccionada = null;
        medicoSeleccionado = null;
        hospitalSeleccionado = null;
        fechaHoraSeleccionada = null;

        comboPacientes.setSelectedIndex(-1);
        comboEspecialidades.setSelectedIndex(-1);
        modeloTablaDisponibilidad.setRowCount(0);
        txtMotivo.setText("");
        txtNotas.setText("");
        lblCostoEstimado.setText("$0.00");

        // Deshabilitar pestañas
        tabbedPane.setEnabledAt(1, false);
        tabbedPane.setEnabledAt(2, false);
        tabbedPane.setEnabledAt(3, false);
        tabbedPane.setSelectedIndex(0);
    }
}