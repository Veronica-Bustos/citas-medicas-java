package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Especialidad;

/**
 * Diálogo para gestionar las especialidades de un médico
 */
public class DialogoGestionEspecialidades extends JDialog {

    private SistemaCitasApp appPrincipal;
    private int idMedico;
    private boolean huboCambios = false;

    private JTable tablaAsignadas;
    private DefaultTableModel modeloAsignadas;
    private JTable tablaDisponibles;
    private DefaultTableModel modeloDisponibles;

    // Listas para mapear filas a IDs
    private List<Integer> idsAsignadas = new ArrayList<>();
    private List<Integer> idsDisponibles = new ArrayList<>();

    public DialogoGestionEspecialidades(JFrame parent, SistemaCitasApp app, int idMedico, String nombreMedico) {
        super(parent, "Especialidades de " + nombreMedico, true);
        this.appPrincipal = app;
        this.idMedico = idMedico;

        initComponents();
        cargarDatos();

        setSize(700, 400);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panelCentral = new JPanel(new GridLayout(1, 3, 10, 0));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel izquierdo: Especialidades asignadas
        JPanel panelAsignadas = new JPanel(new BorderLayout());
        panelAsignadas.setBorder(BorderFactory.createTitledBorder("Asignadas"));

        String[] colAsignadas = {"Especialidad", "Principal"};
        modeloAsignadas = new DefaultTableModel(colAsignadas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaAsignadas = new JTable(modeloAsignadas);
        tablaAsignadas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaAsignadas.getColumnModel().getColumn(1).setPreferredWidth(60);
        panelAsignadas.add(new JScrollPane(tablaAsignadas), BorderLayout.CENTER);

        // Panel central: Botones
        JPanel panelBotones = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.insets = new java.awt.Insets(5, 5, 5, 5);
        gbc.fill = java.awt.GridBagConstraints.HORIZONTAL;

        JButton btnRemover = new JButton(">>");
        btnRemover.addActionListener(e -> removerEspecialidad());
        gbc.gridy = 0;
        panelBotones.add(btnRemover, gbc);

        JButton btnAgregar = new JButton("<<");
        btnAgregar.addActionListener(e -> agregarEspecialidad());
        gbc.gridy = 1;
        panelBotones.add(btnAgregar, gbc);

        JButton btnPrincipal = new JButton("Principal");
        btnPrincipal.setToolTipText("Marcar como especialidad principal");
        btnPrincipal.addActionListener(e -> marcarPrincipal());
        gbc.gridy = 2;
        panelBotones.add(btnPrincipal, gbc);

        // Panel derecho: Especialidades disponibles
        JPanel panelDisponibles = new JPanel(new BorderLayout());
        panelDisponibles.setBorder(BorderFactory.createTitledBorder("Disponibles"));

        String[] colDisponibles = {"Especialidad"};
        modeloDisponibles = new DefaultTableModel(colDisponibles, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaDisponibles = new JTable(modeloDisponibles);
        tablaDisponibles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panelDisponibles.add(new JScrollPane(tablaDisponibles), BorderLayout.CENTER);

        panelCentral.add(panelAsignadas);
        panelCentral.add(panelBotones);
        panelCentral.add(panelDisponibles);

        add(panelCentral, BorderLayout.CENTER);

        // Botón cerrar
        JPanel panelInferior = new JPanel(new FlowLayout());
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelInferior.add(btnCerrar);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private void cargarDatos() {
        try {
            // Cargar especialidades asignadas
            List<Especialidad> asignadas = appPrincipal.getMedicoController()
                .obtenerEspecialidadesMedico(idMedico);

            modeloAsignadas.setRowCount(0);
            idsAsignadas.clear();
            for (Especialidad esp : asignadas) {
                boolean esPrincipal = modeloAsignadas.getRowCount() == 0; // Primera es la principal (viene ordenada)
                modeloAsignadas.addRow(new Object[]{esp.getNombreEspecialidad(), esPrincipal ? "Sí" : "No"});
                idsAsignadas.add(esp.getIdEspecialidad());
            }

            // Cargar especialidades disponibles (no asignadas)
            List<Especialidad> todas = appPrincipal.getEspecialidadController().listarEspecialidades();
            modeloDisponibles.setRowCount(0);
            idsDisponibles.clear();
            for (Especialidad esp : todas) {
                if (!idsAsignadas.contains(esp.getIdEspecialidad())) {
                    modeloDisponibles.addRow(new Object[]{esp.getNombreEspecialidad()});
                    idsDisponibles.add(esp.getIdEspecialidad());
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar especialidades: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarEspecialidad() {
        int fila = tablaDisponibles.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una especialidad disponible.",
                "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idEspecialidad = idsDisponibles.get(fila);
            boolean esPrimera = idsAsignadas.isEmpty();
            boolean exito = appPrincipal.getMedicoController()
                .agregarEspecialidad(idMedico, idEspecialidad, esPrimera);

            if (exito) {
                huboCambios = true;
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this,
                    "No se pudo agregar la especialidad.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al agregar especialidad: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removerEspecialidad() {
        int fila = tablaAsignadas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una especialidad asignada.",
                "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idEspecialidad = idsAsignadas.get(fila);
            boolean exito = appPrincipal.getMedicoController()
                .removerEspecialidad(idMedico, idEspecialidad);

            if (exito) {
                huboCambios = true;
                cargarDatos();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al remover especialidad: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void marcarPrincipal() {
        int fila = tablaAsignadas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una especialidad asignada.",
                "Sin selección", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idEspecialidad = idsAsignadas.get(fila);
            boolean exito = appPrincipal.getMedicoController()
                .establecerEspecialidadPrincipal(idMedico, idEspecialidad);

            if (exito) {
                huboCambios = true;
                cargarDatos();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al establecer especialidad principal: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isHuboCambios() {
        return huboCambios;
    }
}
