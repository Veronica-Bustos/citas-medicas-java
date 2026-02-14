package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Cita;
import com.veronica.citasmedicas.models.Hospital;
import com.veronica.citasmedicas.models.Medico;

/**
 * Vista de calendario para visualizar y gestionar citas médicas
 * Incluye calendario mensual y lista de citas del día seleccionado
 */
public class VistaCalendarioCitas extends JPanel {

    private SistemaCitasApp appPrincipal;

    // Componentes principales
    private PanelCalendarioMes calendarioMes;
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

    // Lista de citas cargadas para poder obtener el objeto Cita por índice de fila
    private List<Cita> citasCargadas = new ArrayList<>();

    // Listas de respaldo para mapeo index → ID en los combos
    private List<Medico> listaMedicos = new ArrayList<>();
    private List<Hospital> listaHospitales = new ArrayList<>();

    public VistaCalendarioCitas(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        configurarEventos();
        cargarFiltros();
        // Cargar citas del día actual
        fechaSeleccionada = LocalDate.now();
        calendarioMes.setFechaSeleccionada(fechaSeleccionada);
        actualizarConteosCitas();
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

        // Panel izquierdo: Calendario mensual
        panelCalendario = new JPanel(new BorderLayout());
        panelCalendario.setBorder(BorderFactory.createTitledBorder("Calendario"));
        calendarioMes = new PanelCalendarioMes();
        panelCalendario.add(calendarioMes, BorderLayout.CENTER);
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
        // Eventos del calendario
        calendarioMes.setOnFechaSeleccionada(fecha -> {
            fechaSeleccionada = fecha;
            cargarCitasDia(fecha);
        });
        calendarioMes.setOnMesCambiado(mes -> actualizarConteosCitas());

        // Eventos de filtros
        comboFiltroMedico.addActionListener(e -> {
            aplicarFiltros();
            actualizarConteosCitas();
        });
        comboFiltroHospital.addActionListener(e -> {
            aplicarFiltros();
            actualizarConteosCitas();
        });
    }

    /**
     * Carga los filtros de médico y hospital
     */
    private void cargarFiltros() {
        try {
            // Cargar médicos
            listaMedicos = appPrincipal.getMedicoController().listarMedicos();
            comboFiltroMedico.removeAllItems();
            comboFiltroMedico.addItem("Todos");
            for (var medico : listaMedicos) {
                comboFiltroMedico.addItem(medico.getNombre() + " " + medico.getApellido());
            }

            // Cargar hospitales
            listaHospitales = appPrincipal.getHospitalController().listarHospitales();
            comboFiltroHospital.removeAllItems();
            comboFiltroHospital.addItem("Todos");
            for (var hospital : listaHospitales) {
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
     * Actualiza los badges de conteo de citas en el calendario mensual
     */
    private void actualizarConteosCitas() {
        try {
            YearMonth mes = calendarioMes.getMesActual();
            Integer idMedico = obtenerIdMedicoFiltro();
            Integer idHospital = obtenerIdHospitalFiltro();

            Map<LocalDate, Long> conteos = appPrincipal.getCitaController()
                .contarCitasPorMes(mes.getYear(), mes.getMonthValue(), idMedico, idHospital);
            calendarioMes.setConteosCitas(conteos);
        } catch (Exception e) {
            calendarioMes.setConteosCitas(Collections.emptyMap());
        }
    }

    /**
     * Obtiene el ID del médico seleccionado en el filtro, o null si es "Todos"
     */
    private Integer obtenerIdMedicoFiltro() {
        int idx = comboFiltroMedico.getSelectedIndex();
        if (idx > 0 && idx - 1 < listaMedicos.size()) {
            return listaMedicos.get(idx - 1).getIdMedico();
        }
        return null;
    }

    /**
     * Obtiene el ID del hospital seleccionado en el filtro, o null si es "Todos"
     */
    private Integer obtenerIdHospitalFiltro() {
        int idx = comboFiltroHospital.getSelectedIndex();
        if (idx > 0 && idx - 1 < listaHospitales.size()) {
            return listaHospitales.get(idx - 1).getIdHospital();
        }
        return null;
    }

    /**
     * Carga las citas del día seleccionado
     */
    private void cargarCitasDia(LocalDate fecha) {
        try {
            // Obtener todas las citas del día
            var todasCitas = appPrincipal.getCitaController().obtenerCitasPorFecha(fecha);

            // Aplicar filtros
            String filtroMedico = (String) comboFiltroMedico.getSelectedItem();
            String filtroHospital = (String) comboFiltroHospital.getSelectedItem();

            modeloTablaCitas.setRowCount(0);
            citasCargadas.clear();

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
                    citasCargadas.add(cita);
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
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        VistaFormularioCita dialogo = new VistaFormularioCita(parent, appPrincipal, null);
        dialogo.setVisible(true);
        if (dialogo.isGuardadoExitoso()) {
            cargarCitasDia(fechaSeleccionada);
            actualizarConteosCitas();
        }
    }

    /**
     * Edita la cita seleccionada
     */
    private void editarCitaSeleccionada() {
        int filaSeleccionada = tablaCitasDia.getSelectedRow();
        if (filaSeleccionada < 0 || filaSeleccionada >= citasCargadas.size()) {
            return;
        }

        try {
            Cita cita = citasCargadas.get(filaSeleccionada);
            // Recargar desde BD para tener datos completos
            Cita citaCompleta = appPrincipal.getCitaController().buscarPorId(cita.getIdCita());
            if (citaCompleta == null) {
                JOptionPane.showMessageDialog(this, "Cita no encontrada.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
            VistaFormularioCita dialogo = new VistaFormularioCita(parent, appPrincipal, citaCompleta);
            dialogo.setVisible(true);
            if (dialogo.isGuardadoExitoso()) {
                cargarCitasDia(fechaSeleccionada);
                actualizarConteosCitas();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al editar cita: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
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
            try {
                Cita cita = citasCargadas.get(filaSeleccionada);
                boolean eliminada = appPrincipal.getCitaController().eliminarCita(cita.getIdCita());
                if (eliminada) {
                    JOptionPane.showMessageDialog(this,
                        "Cita eliminada correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    cargarCitasDia(fechaSeleccionada);
                    actualizarConteosCitas();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "No se puede eliminar una cita completada.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar cita: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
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
        actualizarConteosCitas();
    }

    /**
     * Método para actualizar la vista cuando se cambia de fecha programáticamente
     */
    public void setFechaSeleccionada(LocalDate fecha) {
        this.fechaSeleccionada = fecha;
        calendarioMes.setMes(YearMonth.from(fecha));
        calendarioMes.setFechaSeleccionada(fecha);
        actualizarConteosCitas();
        cargarCitasDia(fecha);
    }

    /**
     * Refresca los datos de la vista
     */
    public void refrescarDatos() {
        refrescarVista();
    }
}
