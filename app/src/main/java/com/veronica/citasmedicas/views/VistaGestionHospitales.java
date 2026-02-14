package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Hospital;
import com.veronica.citasmedicas.models.Medico;
import com.veronica.citasmedicas.models.MedicoHospital;
import com.veronica.citasmedicas.models.MedicoHospital.DiaSemana;

/**
 * Vista para gestionar hospitales y sus relaciones con médicos
 */
public class VistaGestionHospitales extends JPanel {

    private SistemaCitasApp appPrincipal;

    // Componentes principales
    private JSplitPane splitPane;
    private JTree treeHospitales;
    private DefaultTreeModel treeModel;
    private JPanel panelDetalles;

    // Componentes del panel de detalles
    private JTextField txtNombreHospital;
    private JTextField txtDireccion;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JTextField txtCiudad;
    private JTextField txtEstado;
    private JTextField txtPais;
    private JTable tablaMedicos;
    private DefaultTableModel modeloTablaMedicos;
    private JLabel lblCapacidadDiaria;

    // Botones
    private JButton btnNuevoHospital;
    private JButton btnGuardar;
    private JButton btnEliminar;
    private JButton btnAsignarMedico;
    private JButton btnRemoverMedico;

    // Hospital seleccionado
    private Hospital hospitalSeleccionado;

    public VistaGestionHospitales(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        cargarHospitales();
    }

    /**
     * Inicializa los componentes de la vista
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Título
        JLabel lblTitulo = new JLabel("Gestión de Hospitales", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        // Panel de botones superior
        JPanel panelBotonesSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnNuevoHospital = new JButton("Nuevo Hospital");
        btnNuevoHospital.addActionListener(e -> crearNuevoHospital());
        panelBotonesSuperior.add(btnNuevoHospital);

        add(panelBotonesSuperior, BorderLayout.NORTH);

        // Split pane principal
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(300);
        splitPane.setResizeWeight(0.3);

        // Panel izquierdo: Árbol de hospitales
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setBorder(BorderFactory.createTitledBorder("Hospitales"));

        // Crear árbol
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Hospitales");
        treeModel = new DefaultTreeModel(root);
        treeHospitales = new JTree(treeModel);
        treeHospitales.addTreeSelectionListener(e -> seleccionarHospital());
        treeHospitales.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    // Doble clic podría expandir/colapsar
                }
            }
        });

        JScrollPane scrollTree = new JScrollPane(treeHospitales);
        panelIzquierdo.add(scrollTree, BorderLayout.CENTER);
        splitPane.setLeftComponent(panelIzquierdo);

        // Panel derecho: Detalles del hospital
        panelDetalles = crearPanelDetalles();
        splitPane.setRightComponent(panelDetalles);

        add(splitPane, BorderLayout.CENTER);
    }

    /**
     * Crea el panel de detalles del hospital
     */
    private JPanel crearPanelDetalles() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Detalles del Hospital"));

        // Panel de formulario
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Campos del formulario
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtNombreHospital = new JTextField(20);
        panelFormulario.add(txtNombreHospital, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtDireccion = new JTextField(20);
        panelFormulario.add(txtDireccion, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtTelefono = new JTextField(20);
        panelFormulario.add(txtTelefono, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtEmail = new JTextField(20);
        panelFormulario.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Ciudad:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtCiudad = new JTextField(20);
        panelFormulario.add(txtCiudad, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtEstado = new JTextField(20);
        panelFormulario.add(txtEstado, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("País:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtPais = new JTextField(20);
        txtPais.setText("Colombia"); // Valor por defecto
        panelFormulario.add(txtPais, gbc);

        // Información de capacidad
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2; gbc.weightx = 0.0;
        lblCapacidadDiaria = new JLabel("Capacidad del día: Calculando...");
        lblCapacidadDiaria.setFont(new Font("Arial", Font.ITALIC, 12));
        panelFormulario.add(lblCapacidadDiaria, gbc);

        // Botones de acción
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarHospital());
        btnGuardar.setEnabled(false);

        btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarHospital());
        btnEliminar.setEnabled(false);

        panelBotones.add(btnGuardar);
        panelBotones.add(btnEliminar);

        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.add(panelFormulario, BorderLayout.NORTH);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        panel.add(panelSuperior, BorderLayout.NORTH);

        // Panel inferior: Médicos asignados
        JPanel panelMedicos = new JPanel(new BorderLayout());
        panelMedicos.setBorder(BorderFactory.createTitledBorder("Médicos Asignados"));

        // Tabla de médicos
        String[] columnas = {"ID", "Nombre", "Especialidad Principal", "Horarios"};
        modeloTablaMedicos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaMedicos = new JTable(modeloTablaMedicos);
        tablaMedicos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollMedicos = new JScrollPane(tablaMedicos);
        panelMedicos.add(scrollMedicos, BorderLayout.CENTER);

        // Botones para gestión de médicos
        JPanel panelBotonesMedicos = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnAsignarMedico = new JButton("Asignar Médico");
        btnAsignarMedico.addActionListener(e -> asignarMedico());
        btnAsignarMedico.setEnabled(false);

        btnRemoverMedico = new JButton("Remover Médico");
        btnRemoverMedico.addActionListener(e -> removerMedico());
        btnRemoverMedico.setEnabled(false);

        panelBotonesMedicos.add(btnAsignarMedico);
        panelBotonesMedicos.add(btnRemoverMedico);
        panelMedicos.add(panelBotonesMedicos, BorderLayout.SOUTH);

        // Habilitar botón remover cuando se selecciona un médico
        tablaMedicos.getSelectionModel().addListSelectionListener(e -> {
            btnRemoverMedico.setEnabled(tablaMedicos.getSelectedRow() >= 0 && hospitalSeleccionado != null);
        });

        panel.add(panelMedicos, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Carga la lista de hospitales en el árbol
     */
    private void cargarHospitales() {
        try {
            List<Hospital> hospitales = appPrincipal.getHospitalController().listarHospitales();

            DefaultMutableTreeNode root = (DefaultMutableTreeNode) treeModel.getRoot();
            root.removeAllChildren();

            for (Hospital hospital : hospitales) {
                DefaultMutableTreeNode nodeHospital = new DefaultMutableTreeNode(hospital);
                root.add(nodeHospital);
            }

            treeModel.reload();
            treeHospitales.expandRow(0); // Expandir el nodo raíz

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar hospitales: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Selecciona un hospital del árbol
     */
    private void seleccionarHospital() {
        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) treeHospitales.getLastSelectedPathComponent();

        if (selectedNode != null && selectedNode.getUserObject() instanceof Hospital) {
            hospitalSeleccionado = (Hospital) selectedNode.getUserObject();
            cargarDetallesHospital(hospitalSeleccionado);

            // Habilitar botones
            btnGuardar.setEnabled(true);
            btnEliminar.setEnabled(true);
            btnAsignarMedico.setEnabled(true);
        } else {
            hospitalSeleccionado = null;
            limpiarFormulario();

            // Deshabilitar botones
            btnGuardar.setEnabled(false);
            btnEliminar.setEnabled(false);
            btnAsignarMedico.setEnabled(false);
            btnRemoverMedico.setEnabled(false);
        }
    }

    /**
     * Carga los detalles del hospital seleccionado
     */
    private void cargarDetallesHospital(Hospital hospital) {
        txtNombreHospital.setText(hospital.getNombreHospital());
        txtDireccion.setText(hospital.getDireccion());
        txtTelefono.setText(hospital.getTelefono());
        txtEmail.setText(hospital.getEmail());
        txtCiudad.setText(hospital.getCiudad());
        txtEstado.setText(hospital.getEstado());
        txtPais.setText(hospital.getPais());

        // Calcular capacidad del día actual
        try {
            int capacidad = appPrincipal.getHospitalController().obtenerCapacidadDiaria(
                hospital.getIdHospital(), new Date());
            lblCapacidadDiaria.setText("Citas activas hoy: " + capacidad);
        } catch (Exception e) {
            lblCapacidadDiaria.setText("Error al calcular capacidad");
        }

        // Cargar médicos asignados
        cargarMedicosHospital(hospital.getIdHospital());
    }

    /**
     * Carga los médicos asignados al hospital
     */
    private void cargarMedicosHospital(int idHospital) {
        try {
            List<Medico> medicos = appPrincipal.getHospitalController().obtenerMedicosPorHospital(idHospital);
            modeloTablaMedicos.setRowCount(0);

            for (Medico medico : medicos) {
                // Obtener especialidad principal (simplificada)
                String especialidadPrincipal = "Sin especialidad";
                try {
                    var especialidades = appPrincipal.getMedicoController().obtenerEspecialidadesMedico(medico.getIdMedico());
                    if (!especialidades.isEmpty()) {
                        especialidadPrincipal = especialidades.get(0).getNombreEspecialidad();
                    }
                } catch (Exception e) {
                    // Mantener valor por defecto
                }

                // Contar horarios en este hospital
                int numHorarios = 0;
                try {
                    var horarios = appPrincipal.getMedicoController().obtenerHospitalesDondeTrabaja(medico.getIdMedico());
                    numHorarios = (int) horarios.stream()
                        .filter(h -> h.getHospital().getIdHospital() == idHospital)
                        .count();
                } catch (Exception e) {
                    // Mantener 0
                }

                Object[] fila = {
                    medico.getIdMedico(),
                    medico.getNombre() + " " + medico.getApellido(),
                    especialidadPrincipal,
                    numHorarios + " horarios"
                };

                modeloTablaMedicos.addRow(fila);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar médicos del hospital: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Limpia el formulario
     */
    private void limpiarFormulario() {
        txtNombreHospital.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtCiudad.setText("");
        txtEstado.setText("");
        txtPais.setText("Colombia");
        lblCapacidadDiaria.setText("Capacidad del día: No seleccionado");
        modeloTablaMedicos.setRowCount(0);
    }

    /**
     * Crea un nuevo hospital
     */
    private void crearNuevoHospital() {
        limpiarFormulario();
        hospitalSeleccionado = null;
        txtNombreHospital.requestFocus();

        // Deshabilitar eliminación para nuevo hospital
        btnEliminar.setEnabled(false);
        btnGuardar.setEnabled(true);
        btnAsignarMedico.setEnabled(false);
    }

    /**
     * Guarda el hospital (crea o actualiza)
     */
    private void guardarHospital() {
        if (!validarCampos()) {
            return;
        }

        try {
            Hospital hospital = new Hospital();
            if (hospitalSeleccionado != null) {
                hospital.setIdHospital(hospitalSeleccionado.getIdHospital());
            }

            hospital.setNombreHospital(txtNombreHospital.getText().trim());
            hospital.setDireccion(txtDireccion.getText().trim());
            hospital.setTelefono(txtTelefono.getText().trim());
            hospital.setEmail(txtEmail.getText().trim());
            hospital.setCiudad(txtCiudad.getText().trim());
            hospital.setEstado(txtEstado.getText().trim());
            hospital.setPais(txtPais.getText().trim());

            if (hospitalSeleccionado == null) {
                // Crear nuevo
                Hospital nuevoHospital = appPrincipal.getHospitalController().registrarHospital(hospital);
                JOptionPane.showMessageDialog(this,
                    "Hospital creado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                cargarHospitales(); // Recargar árbol
            } else {
                // Actualizar existente
                Hospital hospitalActualizado = appPrincipal.getHospitalController().actualizarHospital(hospital);
                JOptionPane.showMessageDialog(this,
                    "Hospital actualizado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                // Actualizar el nodo en el árbol
                cargarHospitales();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar hospital: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Elimina el hospital seleccionado
     */
    private void eliminarHospital() {
        if (hospitalSeleccionado == null) {
            return;
        }

        // Verificar si tiene médicos asignados
        try {
            List<Medico> medicos = appPrincipal.getHospitalController()
                .obtenerMedicosPorHospital(hospitalSeleccionado.getIdHospital());

            if (!medicos.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "No se puede eliminar el hospital porque tiene médicos asignados.\n" +
                    "Primero debe remover todos los médicos del hospital.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            int opcion = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de que desea eliminar el hospital:\n" +
                hospitalSeleccionado.getNombreHospital() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

            if (opcion == JOptionPane.YES_OPTION) {
                // Nota: La eliminación de hospitales debería ser cuidadosa
                JOptionPane.showMessageDialog(this,
                    "La eliminación de hospitales requiere implementación adicional.\n" +
                    "Por favor contacte al administrador del sistema.",
                    "Funcionalidad pendiente",
                    JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al verificar médicos del hospital: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Asigna un médico al hospital
     */
    private void asignarMedico() {
        if (hospitalSeleccionado == null) return;

        try {
            // Obtener médicos ya asignados para excluirlos
            List<Medico> medicosAsignados = appPrincipal.getHospitalController()
                .obtenerMedicosPorHospital(hospitalSeleccionado.getIdHospital());
            List<Integer> idsAsignados = new ArrayList<>();
            for (Medico m : medicosAsignados) {
                idsAsignados.add(m.getIdMedico());
            }

            // Obtener todos los médicos y filtrar los no asignados
            List<Medico> todosMedicos = appPrincipal.getMedicoController().listarMedicos();
            List<Medico> medicosDisponibles = new ArrayList<>();
            for (Medico m : todosMedicos) {
                if (!idsAsignados.contains(m.getIdMedico())) {
                    medicosDisponibles.add(m);
                }
            }

            if (medicosDisponibles.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Todos los médicos ya están asignados a este hospital.",
                    "Sin médicos disponibles", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Crear diálogo de asignación
            JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
            JDialog dialogo = new JDialog(parent, "Asignar Médico a " + hospitalSeleccionado.getNombreHospital(), true);
            dialogo.setLayout(new BorderLayout());
            dialogo.setSize(450, 350);
            dialogo.setLocationRelativeTo(this);

            JPanel panelForm = new JPanel(new GridBagLayout());
            panelForm.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            // Médico
            gbc.gridx = 0; gbc.gridy = 0;
            panelForm.add(new JLabel("Médico:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            JComboBox<String> comboMedico = new JComboBox<>();
            for (Medico m : medicosDisponibles) {
                comboMedico.addItem(m.getNombre() + " " + m.getApellido());
            }
            panelForm.add(comboMedico, gbc);

            // Día
            gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
            panelForm.add(new JLabel("Día:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            JComboBox<String> comboDia = new JComboBox<>();
            for (DiaSemana dia : DiaSemana.values()) {
                comboDia.addItem(dia.name());
            }
            panelForm.add(comboDia, gbc);

            // Hora inicio
            gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
            panelForm.add(new JLabel("Hora Inicio:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            JSpinner spinnerInicio = new JSpinner(new SpinnerDateModel());
            JSpinner.DateEditor editorInicio = new JSpinner.DateEditor(spinnerInicio, "HH:mm");
            spinnerInicio.setEditor(editorInicio);
            panelForm.add(spinnerInicio, gbc);

            // Hora fin
            gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
            panelForm.add(new JLabel("Hora Fin:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            JSpinner spinnerFin = new JSpinner(new SpinnerDateModel());
            JSpinner.DateEditor editorFin = new JSpinner.DateEditor(spinnerFin, "HH:mm");
            spinnerFin.setEditor(editorFin);
            panelForm.add(spinnerFin, gbc);

            // Consultorio
            gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
            panelForm.add(new JLabel("Consultorio:"), gbc);
            gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
            JTextField txtConsultorio = new JTextField(15);
            panelForm.add(txtConsultorio, gbc);

            dialogo.add(panelForm, BorderLayout.CENTER);

            JPanel panelBtns = new JPanel(new FlowLayout());
            JButton btnAceptar = new JButton("Asignar");
            btnAceptar.addActionListener(ev -> {
                try {
                    Medico medicoSel = medicosDisponibles.get(comboMedico.getSelectedIndex());
                    DiaSemana dia = DiaSemana.valueOf((String) comboDia.getSelectedItem());

                    java.util.Date dInicio = (java.util.Date) spinnerInicio.getValue();
                    java.util.Date dFin = (java.util.Date) spinnerFin.getValue();
                    @SuppressWarnings("deprecation")
                    LocalTime horaInicio = LocalTime.of(dInicio.getHours(), dInicio.getMinutes());
                    @SuppressWarnings("deprecation")
                    LocalTime horaFin = LocalTime.of(dFin.getHours(), dFin.getMinutes());

                    if (!horaFin.isAfter(horaInicio)) {
                        JOptionPane.showMessageDialog(dialogo,
                            "La hora fin debe ser posterior a la hora inicio.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    String consultorio = txtConsultorio.getText().trim();

                    // Obtener horarios actuales del médico y agregar el nuevo
                    List<MedicoHospital> horariosActuales = appPrincipal.getMedicoController()
                        .obtenerHospitalesDondeTrabaja(medicoSel.getIdMedico());
                    List<MedicoHospital> nuevosHorarios = new ArrayList<>(horariosActuales);
                    MedicoHospital nuevoHorario = new MedicoHospital(
                        null, hospitalSeleccionado, dia, horaInicio, horaFin,
                        consultorio.isEmpty() ? null : consultorio);
                    nuevosHorarios.add(nuevoHorario);

                    boolean exito = appPrincipal.getMedicoController()
                        .actualizarDisponibilidad(medicoSel.getIdMedico(), nuevosHorarios);

                    if (exito) {
                        JOptionPane.showMessageDialog(dialogo,
                            "Médico asignado correctamente.",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                        dialogo.dispose();
                        cargarMedicosHospital(hospitalSeleccionado.getIdHospital());
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialogo,
                        "Error al asignar médico: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            JButton btnCancelar = new JButton("Cancelar");
            btnCancelar.addActionListener(ev -> dialogo.dispose());
            panelBtns.add(btnAceptar);
            panelBtns.add(btnCancelar);
            dialogo.add(panelBtns, BorderLayout.SOUTH);

            dialogo.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al preparar asignación: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Remueve un médico del hospital
     */
    private void removerMedico() {
        int filaSeleccionada = tablaMedicos.getSelectedRow();
        if (filaSeleccionada < 0 || hospitalSeleccionado == null) {
            return;
        }

        int idMedico = (Integer) modeloTablaMedicos.getValueAt(filaSeleccionada, 0);
        String nombreMedico = (String) modeloTablaMedicos.getValueAt(filaSeleccionada, 1);

        int opcion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea remover al médico:\n" + nombreMedico +
            "\ndel hospital " + hospitalSeleccionado.getNombreHospital() + "?",
            "Confirmar remoción",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            try {
                boolean exito = appPrincipal.getHospitalController()
                    .removerMedicoDeHospital(idMedico, hospitalSeleccionado.getIdHospital());

                if (exito) {
                    JOptionPane.showMessageDialog(this,
                        "Médico removido del hospital correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    cargarMedicosHospital(hospitalSeleccionado.getIdHospital());
                } else {
                    JOptionPane.showMessageDialog(this,
                        "No se puede remover al médico porque tiene citas futuras activas en este hospital.\n" +
                        "Cancele o complete las citas antes de remover.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al remover médico: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Valida los campos obligatorios
     */
    private boolean validarCampos() {
        if (txtNombreHospital.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El nombre del hospital es obligatorio.",
                "Campo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtNombreHospital.requestFocus();
            return false;
        }

        if (txtDireccion.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "La dirección es obligatoria.",
                "Campo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtDireccion.requestFocus();
            return false;
        }

        if (txtTelefono.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El teléfono es obligatorio.",
                "Campo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtTelefono.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Refresca los datos de la vista
     */
    public void refrescarDatos() {
        cargarHospitales();
        if (hospitalSeleccionado != null) {
            cargarDetallesHospital(hospitalSeleccionado);
        }
    }
}