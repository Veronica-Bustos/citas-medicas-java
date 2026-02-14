package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Hospital;
import com.veronica.citasmedicas.models.MedicoHospital;
import com.veronica.citasmedicas.models.MedicoHospital.DiaSemana;

/**
 * Diálogo para gestionar los horarios de un médico en hospitales
 */
public class DialogoGestionHorarios extends JDialog {

    private SistemaCitasApp appPrincipal;
    private int idMedico;
    private boolean huboCambios = false;

    private JTable tablaHorarios;
    private DefaultTableModel modeloTabla;
    private List<Hospital> hospitales;

    public DialogoGestionHorarios(JFrame parent, SistemaCitasApp app, int idMedico, String nombreMedico) {
        super(parent, "Horarios de " + nombreMedico, true);
        this.appPrincipal = app;
        this.idMedico = idMedico;

        cargarHospitales();
        initComponents();
        cargarHorarios();

        setSize(800, 450);
        setLocationRelativeTo(parent);
    }

    private void cargarHospitales() {
        try {
            hospitales = appPrincipal.getHospitalController().listarHospitales();
        } catch (Exception e) {
            hospitales = new ArrayList<>();
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Tabla de horarios
        String[] columnas = {"Hospital", "Día", "Hora Inicio", "Hora Fin", "Consultorio"};
        modeloTabla = new DefaultTableModel(columnas, 0);

        tablaHorarios = new JTable(modeloTabla);
        tablaHorarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHorarios.setRowHeight(25);

        // Editor de Hospital (ComboBox)
        JComboBox<String> comboHospitales = new JComboBox<>();
        for (Hospital h : hospitales) {
            comboHospitales.addItem(h.getNombreHospital());
        }
        tablaHorarios.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(comboHospitales));

        // Editor de Día (ComboBox)
        JComboBox<String> comboDias = new JComboBox<>();
        for (DiaSemana dia : DiaSemana.values()) {
            comboDias.addItem(dia.name());
        }
        tablaHorarios.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(comboDias));

        // Anchos de columna
        tablaHorarios.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaHorarios.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaHorarios.getColumnModel().getColumn(2).setPreferredWidth(100);
        tablaHorarios.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaHorarios.getColumnModel().getColumn(4).setPreferredWidth(120);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelTabla.add(new JScrollPane(tablaHorarios), BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout());

        JButton btnAgregar = new JButton("Agregar Horario");
        btnAgregar.addActionListener(e -> agregarFila());

        JButton btnEliminar = new JButton("Eliminar Horario");
        btnEliminar.addActionListener(e -> eliminarFila());

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarHorarios());

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnAgregar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cargarHorarios() {
        try {
            List<MedicoHospital> horarios = appPrincipal.getMedicoController()
                .obtenerHospitalesDondeTrabaja(idMedico);

            modeloTabla.setRowCount(0);
            for (MedicoHospital mh : horarios) {
                modeloTabla.addRow(new Object[]{
                    mh.getHospital().getNombreHospital(),
                    mh.getDiaSemana().name(),
                    mh.getHoraInicio().toString(),
                    mh.getHoraFin().toString(),
                    mh.getConsultorio() != null ? mh.getConsultorio() : ""
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar horarios: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarFila() {
        String hospitalDefault = hospitales.isEmpty() ? "" : hospitales.get(0).getNombreHospital();
        modeloTabla.addRow(new Object[]{hospitalDefault, "lunes", "08:00", "12:00", ""});
    }

    private void eliminarFila() {
        int fila = tablaHorarios.getSelectedRow();
        if (fila >= 0) {
            modeloTabla.removeRow(fila);
        }
    }

    private void guardarHorarios() {
        // Detener edición si está activa
        if (tablaHorarios.isEditing()) {
            tablaHorarios.getCellEditor().stopCellEditing();
        }

        try {
            List<MedicoHospital> nuevosHorarios = new ArrayList<>();

            for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                String nombreHospital = (String) modeloTabla.getValueAt(i, 0);
                String diaStr = (String) modeloTabla.getValueAt(i, 1);
                String horaInicioStr = (String) modeloTabla.getValueAt(i, 2);
                String horaFinStr = (String) modeloTabla.getValueAt(i, 3);
                String consultorio = (String) modeloTabla.getValueAt(i, 4);

                // Buscar hospital por nombre
                Hospital hospital = null;
                for (Hospital h : hospitales) {
                    if (h.getNombreHospital().equals(nombreHospital)) {
                        hospital = h;
                        break;
                    }
                }
                if (hospital == null) {
                    JOptionPane.showMessageDialog(this,
                        "Hospital no encontrado en la fila " + (i + 1),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                DiaSemana dia;
                try {
                    dia = DiaSemana.valueOf(diaStr);
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(this,
                        "Día inválido en la fila " + (i + 1),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                LocalTime horaInicio;
                LocalTime horaFin;
                try {
                    horaInicio = LocalTime.parse(horaInicioStr);
                    horaFin = LocalTime.parse(horaFinStr);
                } catch (DateTimeParseException e) {
                    JOptionPane.showMessageDialog(this,
                        "Formato de hora inválido en la fila " + (i + 1) + ". Use HH:mm (ej: 08:00)",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!horaFin.isAfter(horaInicio)) {
                    JOptionPane.showMessageDialog(this,
                        "La hora fin debe ser posterior a la hora inicio en la fila " + (i + 1),
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                MedicoHospital mh = new MedicoHospital(null, hospital, dia, horaInicio, horaFin,
                    consultorio != null && !consultorio.trim().isEmpty() ? consultorio.trim() : null);
                nuevosHorarios.add(mh);
            }

            boolean exito = appPrincipal.getMedicoController()
                .actualizarDisponibilidad(idMedico, nuevosHorarios);

            if (exito) {
                huboCambios = true;
                JOptionPane.showMessageDialog(this,
                    "Horarios actualizados correctamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se pudieron actualizar los horarios.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar horarios: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isHuboCambios() {
        return huboCambios;
    }
}
