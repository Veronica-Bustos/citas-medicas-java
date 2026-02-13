package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;

/**
 * Vista para generar y visualizar reportes del sistema
 */
public class VistaReportes extends JPanel {

    private SistemaCitasApp appPrincipal;

    // Componentes principales
    private JTabbedPane tabbedPane;
    private JPanel panelProductividad;
    private JPanel panelOcupacionHospitales;
    private JPanel panelPacientesSeguros;
    private JPanel panelHistorialCitas;

    // Componentes para filtros
    private JSpinner spinnerFechaInicio;
    private JSpinner spinnerFechaFin;
    private JButton btnGenerarReporte;

    // Tablas para resultados
    private JTable tablaProductividad;
    private DefaultTableModel modeloProductividad;
    private JTable tablaOcupacion;
    private DefaultTableModel modeloOcupacion;
    private JTable tablaPacientesSeguros;
    private DefaultTableModel modeloPacientesSeguros;
    private JTable tablaHistorial;
    private DefaultTableModel modeloHistorial;

    public VistaReportes(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
    }

    /**
     * Inicializa los componentes de la vista
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título
        JLabel lblTitulo = new JLabel("Reportes y Estadísticas", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel de filtros superior
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.setBorder(BorderFactory.createTitledBorder("Filtros de Fecha"));

        panelFiltros.add(new JLabel("Fecha Inicio:"));
        spinnerFechaInicio = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditorInicio = new JSpinner.DateEditor(spinnerFechaInicio, "yyyy-MM-dd");
        spinnerFechaInicio.setEditor(dateEditorInicio);
        // Establecer fecha por defecto: primer día del mes actual
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1);
        spinnerFechaInicio.setValue(cal.getTime());
        panelFiltros.add(spinnerFechaInicio);

        panelFiltros.add(new JLabel("Fecha Fin:"));
        spinnerFechaFin = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditorFin = new JSpinner.DateEditor(spinnerFechaFin, "yyyy-MM-dd");
        spinnerFechaFin.setEditor(dateEditorFin);
        // Establecer fecha por defecto: hoy
        spinnerFechaFin.setValue(new Date());
        panelFiltros.add(spinnerFechaFin);

        btnGenerarReporte = new JButton("Generar Reportes");
        btnGenerarReporte.addActionListener(e -> generarTodosReportes());
        panelFiltros.add(btnGenerarReporte);

        add(panelFiltros, BorderLayout.NORTH);

        // TabbedPane con diferentes reportes
        tabbedPane = new JTabbedPane();

        // Pestaña 1: Productividad de Médicos
        panelProductividad = crearPanelProductividad();
        tabbedPane.addTab("Productividad Médicos", panelProductividad);

        // Pestaña 2: Ocupación de Hospitales
        panelOcupacionHospitales = crearPanelOcupacionHospitales();
        tabbedPane.addTab("Ocupación Hospitales", panelOcupacionHospitales);

        // Pestaña 3: Pacientes con Seguros
        panelPacientesSeguros = crearPanelPacientesSeguros();
        tabbedPane.addTab("Pacientes con Seguros", panelPacientesSeguros);

        // Pestaña 4: Historial de Cambios de Citas
        panelHistorialCitas = crearPanelHistorialCitas();
        tabbedPane.addTab("Historial de Citas", panelHistorialCitas);

        add(tabbedPane, BorderLayout.CENTER);

        // Panel inferior con estadísticas generales
        JPanel panelEstadisticas = crearPanelEstadisticasGenerales();
        add(panelEstadisticas, BorderLayout.SOUTH);
    }

    /**
     * Crea el panel de productividad de médicos
     */
    private JPanel crearPanelProductividad() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tabla de productividad
        String[] columnas = {"Médico", "Total Citas", "Citas Completadas", "Citas No Asistidas", "Promedio Costo", "Total Ingresos"};
        modeloProductividad = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaProductividad = new JTable(modeloProductividad);
        JScrollPane scrollPane = new JScrollPane(tablaProductividad);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel de resumen
        JPanel panelResumen = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelResumen.setBorder(BorderFactory.createTitledBorder("Resumen del Período"));
        panelResumen.add(new JLabel("Total Médicos: 0 | Total Ingresos: $0.00 | Promedio por Médico: $0.00"));
        panel.add(panelResumen, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panel de ocupación de hospitales
     */
    private JPanel crearPanelOcupacionHospitales() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tabla de ocupación
        String[] columnas = {"Hospital", "Citas Hoy", "Citas Activas", "Citas Completadas", "Porcentaje Ocupación"};
        modeloOcupacion = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOcupacion = new JTable(modeloOcupacion);
        JScrollPane scrollPane = new JScrollPane(tablaOcupacion);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel de resumen
        JPanel panelResumen = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelResumen.setBorder(BorderFactory.createTitledBorder("Resumen del Día"));
        panelResumen.add(new JLabel("Total Hospitales: 0 | Total Citas: 0 | Ocupación Promedio: 0%"));
        panel.add(panelResumen, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panel de pacientes con seguros
     */
    private JPanel crearPanelPacientesSeguros() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Tabla de pacientes con seguros
        String[] columnas = {"Paciente", "Seguros Activos", "Última Cita"};
        modeloPacientesSeguros = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaPacientesSeguros = new JTable(modeloPacientesSeguros);
        JScrollPane scrollPane = new JScrollPane(tablaPacientesSeguros);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panel de resumen
        JPanel panelResumen = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelResumen.setBorder(BorderFactory.createTitledBorder("Estadísticas de Seguros"));
        panelResumen.add(new JLabel("Pacientes con Seguros: 0 | Total Seguros Activos: 0"));
        panel.add(panelResumen, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panel de historial de citas
     */
    private JPanel crearPanelHistorialCitas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel de selección de cita
        JPanel panelSeleccion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSeleccion.add(new JLabel("Seleccionar Cita ID:"));
        JTextField txtIdCita = new JTextField(10);
        panelSeleccion.add(txtIdCita);

        JButton btnBuscarHistorial = new JButton("Buscar Historial");
        btnBuscarHistorial.addActionListener(e -> {
            try {
                int idCita = Integer.parseInt(txtIdCita.getText().trim());
                cargarHistorialCita(idCita);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "ID de cita inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        panelSeleccion.add(btnBuscarHistorial);

        panel.add(panelSeleccion, BorderLayout.NORTH);

        // Tabla de historial
        String[] columnas = {"Fecha Modificación", "Estado Anterior", "Estado Nuevo", "Notas"};
        modeloHistorial = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaHistorial = new JTable(modeloHistorial);
        JScrollPane scrollPane = new JScrollPane(tablaHistorial);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crea el panel de estadísticas generales
     */
    private JPanel crearPanelEstadisticasGenerales() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.setBorder(BorderFactory.createTitledBorder("Estadísticas Generales del Sistema"));

        // Labels que se actualizarán
        panel.add(new JLabel("Pacientes: "));
        panel.add(new JLabel("Médicos: "));
        panel.add(new JLabel("Citas Hoy: "));
        panel.add(new JLabel("Ingresos Mes: "));

        return panel;
    }

    /**
     * Genera todos los reportes
     */
    private void generarTodosReportes() {
        Date fechaInicio = (Date) spinnerFechaInicio.getValue();
        Date fechaFin = (Date) spinnerFechaFin.getValue();

        if (fechaInicio.after(fechaFin)) {
            JOptionPane.showMessageDialog(this,
                "La fecha de inicio no puede ser posterior a la fecha fin.",
                "Fechas inválidas",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Generar reporte de productividad
            generarReporteProductividad(fechaInicio, fechaFin);

            // Generar reporte de ocupación (usar fecha fin como fecha de referencia)
            generarReporteOcupacion(fechaFin);

            // Generar reporte de pacientes con seguros
            generarReportePacientesSeguros();

            // Actualizar estadísticas generales
            actualizarEstadisticasGenerales();

            JOptionPane.showMessageDialog(this,
                "Reportes generados correctamente.",
                "Éxito",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al generar reportes: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Genera el reporte de productividad de médicos
     */
    private void generarReporteProductividad(Date fechaInicio, Date fechaFin) {
        try {
            List<Object[]> datos = appPrincipal.getReporteController()
                .generarReporteProductividadMedicos(fechaInicio, fechaFin);

            modeloProductividad.setRowCount(0);

            BigDecimal totalIngresos = BigDecimal.ZERO;
            for (Object[] fila : datos) {
                modeloProductividad.addRow(new Object[]{
                    fila[1], // Nombre médico
                    fila[2], // Total citas
                    fila[3], // Citas completadas
                    fila[4], // Citas no asistidas
                    fila[5] != null ? "$" + fila[5].toString() : "$0.00", // Promedio costo
                    fila[6] != null ? "$" + fila[6].toString() : "$0.00"  // Total ingresos
                });

                if (fila[6] != null) {
                    totalIngresos = totalIngresos.add((BigDecimal) fila[6]);
                }
            }

            // Actualizar resumen
            int numMedicos = datos.size();
            String promedioPorMedico = numMedicos > 0 ?
                "$" + totalIngresos.divide(BigDecimal.valueOf(numMedicos), 2, BigDecimal.ROUND_HALF_UP) :
                "$0.00";

            // Actualizar el label de resumen en el panel de productividad
            Component[] components = panelProductividad.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel panelResumen = (JPanel) comp;
                    Component[] resumenComponents = panelResumen.getComponents();
                    for (Component resumenComp : resumenComponents) {
                        if (resumenComp instanceof JLabel) {
                            ((JLabel) resumenComp).setText(
                                "Total Médicos: " + numMedicos +
                                " | Total Ingresos: $" + totalIngresos +
                                " | Promedio por Médico: " + promedioPorMedico);
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error generando reporte de productividad: " + e.getMessage());
        }
    }

    /**
     * Genera el reporte de ocupación de hospitales
     */
    private void generarReporteOcupacion(Date fecha) {
        try {
            List<Object[]> datos = appPrincipal.getReporteController()
                .generarReporteOcupacionHospitales(fecha);

            modeloOcupacion.setRowCount(0);

            int totalCitas = 0;
            double sumaPorcentajes = 0.0;

            for (Object[] fila : datos) {
                modeloOcupacion.addRow(new Object[]{
                    fila[1], // Nombre hospital
                    fila[2], // Citas hoy
                    fila[3], // Citas activas
                    fila[4], // Citas completadas
                    fila[5] != null ? fila[5] + "%" : "0%" // Porcentaje ocupación
                });

                totalCitas += ((Long) fila[2]).intValue();
                if (fila[5] != null) {
                    sumaPorcentajes += ((BigDecimal) fila[5]).doubleValue();
                }
            }

            // Actualizar resumen
            int numHospitales = datos.size();
            double promedioOcupacion = numHospitales > 0 ? sumaPorcentajes / numHospitales : 0.0;

            // Actualizar el label de resumen en el panel de ocupación
            Component[] components = panelOcupacionHospitales.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel panelResumen = (JPanel) comp;
                    Component[] resumenComponents = panelResumen.getComponents();
                    for (Component resumenComp : resumenComponents) {
                        if (resumenComp instanceof JLabel) {
                            ((JLabel) resumenComp).setText(
                                "Total Hospitales: " + numHospitales +
                                " | Total Citas: " + totalCitas +
                                " | Ocupación Promedio: " + String.format("%.1f", promedioOcupacion) + "%");
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error generando reporte de ocupación: " + e.getMessage());
        }
    }

    /**
     * Genera el reporte de pacientes con seguros
     */
    private void generarReportePacientesSeguros() {
        try {
            List<Object[]> datos = appPrincipal.getReporteController()
                .generarReportePacientesConSeguros();

            modeloPacientesSeguros.setRowCount(0);

            int totalSeguros = 0;
            for (Object[] fila : datos) {
                modeloPacientesSeguros.addRow(new Object[]{
                    fila[1], // Nombre paciente
                    fila[2], // Seguros activos
                    fila[3] != null ? fila[3].toString() : "Sin citas" // Última cita
                });

                totalSeguros += ((Long) fila[2]).intValue();
            }

            // Actualizar resumen
            int numPacientes = datos.size();

            // Actualizar el label de resumen en el panel de pacientes con seguros
            Component[] components = panelPacientesSeguros.getComponents();
            for (Component comp : components) {
                if (comp instanceof JPanel) {
                    JPanel panelResumen = (JPanel) comp;
                    Component[] resumenComponents = panelResumen.getComponents();
                    for (Component resumenComp : resumenComponents) {
                        if (resumenComp instanceof JLabel) {
                            ((JLabel) resumenComp).setText(
                                "Pacientes con Seguros: " + numPacientes +
                                " | Total Seguros Activos: " + totalSeguros);
                            break;
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error generando reporte de pacientes con seguros: " + e.getMessage());
        }
    }

    /**
     * Carga el historial de una cita específica
     */
    private void cargarHistorialCita(int idCita) {
        try {
            var historial = appPrincipal.getReporteController()
                .obtenerHistorialCambiosCita(idCita);

            modeloHistorial.setRowCount(0);

            for (var cambio : historial) {
                modeloHistorial.addRow(new Object[]{
                    cambio.getFechaModificacion(),
                    cambio.getEstadoAnterior(),
                    cambio.getEstadoNuevo(),
                    cambio.getNotasCambio()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar historial de la cita: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Actualiza las estadísticas generales del sistema
     */
    private void actualizarEstadisticasGenerales() {
        try {
            Object[] estadisticas = appPrincipal.getReporteController().generarEstadisticasGenerales();

            if (estadisticas != null && estadisticas.length >= 4) {
                // Buscar el panel de estadísticas y actualizar los labels
                Component[] components = getComponents();
                for (Component comp : components) {
                    if (comp instanceof JPanel) {
                        JPanel panelEst = (JPanel) comp;
                        if (panelEst.getBorder() != null &&
                            panelEst.getBorder() instanceof javax.swing.border.TitledBorder) {
                            javax.swing.border.TitledBorder border =
                                (javax.swing.border.TitledBorder) panelEst.getBorder();
                            if ("Estadísticas Generales del Sistema".equals(border.getTitle())) {
                                // Actualizar los labels
                                Component[] labels = panelEst.getComponents();
                                if (labels.length >= 8) {
                                    ((JLabel) labels[1]).setText("Pacientes: " + estadisticas[0]);
                                    ((JLabel) labels[3]).setText("Médicos: " + estadisticas[1]);
                                    ((JLabel) labels[5]).setText("Citas Hoy: " + estadisticas[2]);
                                    ((JLabel) labels[7]).setText("Ingresos Mes: $" + estadisticas[3]);
                                }
                                break;
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Error actualizando estadísticas generales: " + e.getMessage());
        }
    }
}