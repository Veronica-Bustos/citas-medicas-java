package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Paciente;

/**
 * Diálogo modal para crear/editar pacientes
 */
public class VistaFormularioPaciente extends JDialog {

    private SistemaCitasApp appPrincipal;
    private Paciente pacienteEditar;
    private boolean guardadoExitoso = false;

    // Campos del formulario
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtEmail;
    private JTextField txtTelefono;
    private JFormattedTextField txtFechaNacimiento;
    private JTextArea txtDireccion;
    private JComboBox<Paciente.Genero> comboGenero;

    // Botones
    private JButton btnGuardar;
    private JButton btnCancelar;

    public VistaFormularioPaciente(JFrame parent, SistemaCitasApp app, Paciente paciente) {
        super(parent, paciente == null ? "Nuevo Paciente" : "Editar Paciente", true);
        this.appPrincipal = app;
        this.pacienteEditar = paciente;

        initComponents();
        if (paciente != null) {
            cargarDatosPaciente(paciente);
        }

        pack();
        setLocationRelativeTo(parent);
    }

    /**
     * Inicializa los componentes del formulario
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        // Panel principal del formulario
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Campos del formulario
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtNombre = new JTextField(20);
        panelFormulario.add(txtNombre, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Apellido:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtApellido = new JTextField(20);
        panelFormulario.add(txtApellido, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtEmail = new JTextField(20);
        panelFormulario.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtTelefono = new JTextField(20);
        panelFormulario.add(txtTelefono, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Fecha Nacimiento (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtFechaNacimiento = new JFormattedTextField();
        txtFechaNacimiento.setColumns(20);
        panelFormulario.add(txtFechaNacimiento, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Género:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboGenero = new JComboBox<>(Paciente.Genero.values());
        comboGenero.setSelectedItem(null);
        panelFormulario.add(comboGenero, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        txtDireccion = new JTextArea(3, 20);
        txtDireccion.setLineWrap(true);
        txtDireccion.setWrapStyleWord(true);
        JScrollPane scrollDireccion = new JScrollPane(txtDireccion);
        panelFormulario.add(scrollDireccion, gbc);

        add(panelFormulario, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout());

        btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarPaciente());

        btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);

        add(panelBotones, BorderLayout.SOUTH);

        // Configurar validación en tiempo real
        configurarValidacionTiempoReal();
    }

    /**
     * Configura validación en tiempo real de campos
     */
    private void configurarValidacionTiempoReal() {
        // Validar email cuando pierde foco
        txtEmail.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarEmail();
            }
        });

        // Validar fecha cuando pierde foco
        txtFechaNacimiento.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarFechaNacimiento();
            }
        });
    }

    /**
     * Carga los datos del paciente en el formulario
     */
    private void cargarDatosPaciente(Paciente paciente) {
        txtNombre.setText(paciente.getNombre());
        txtApellido.setText(paciente.getApellido());
        txtEmail.setText(paciente.getEmail());
        txtTelefono.setText(paciente.getTelefono());

        if (paciente.getFechaNacimiento() != null) {
            txtFechaNacimiento.setText(paciente.getFechaNacimiento().toString());
        }

        comboGenero.setSelectedItem(paciente.getGenero());
        txtDireccion.setText(paciente.getDireccion());
    }

    /**
     * Valida el formato del email
     */
    private boolean validarEmail() {
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            return true; // Permitir vacío por ahora
        }

        // Validación básica de email
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this,
                "El email debe tener un formato válido.",
                "Email inválido",
                JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Valida la fecha de nacimiento
     */
    private boolean validarFechaNacimiento() {
        String fechaStr = txtFechaNacimiento.getText().trim();
        if (fechaStr.isEmpty()) {
            return true; // Permitir vacío
        }

        try {
            LocalDate fecha = LocalDate.parse(fechaStr);
            LocalDate hoy = LocalDate.now();

            if (fecha.isAfter(hoy)) {
                JOptionPane.showMessageDialog(this,
                    "La fecha de nacimiento no puede ser futura.",
                    "Fecha inválida",
                    JOptionPane.WARNING_MESSAGE);
                txtFechaNacimiento.requestFocus();
                return false;
            }

            if (fecha.isBefore(hoy.minusYears(150))) {
                JOptionPane.showMessageDialog(this,
                    "La fecha de nacimiento parece ser muy antigua.",
                    "Fecha sospechosa",
                    JOptionPane.WARNING_MESSAGE);
                // No es error crítico, continuar
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "El formato de fecha debe ser YYYY-MM-DD (ejemplo: 1990-05-15).",
                "Formato de fecha inválido",
                JOptionPane.WARNING_MESSAGE);
            txtFechaNacimiento.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Guarda el paciente (crea o actualiza)
     */
    private void guardarPaciente() {
        // Validaciones
        if (!validarCamposObligatorios()) {
            return;
        }

        if (!validarEmail() || !validarFechaNacimiento()) {
            return;
        }

        try {
            Paciente paciente = crearPacienteDesdeFormulario();

            boolean exito;
            if (pacienteEditar == null) {
                // Crear nuevo paciente
                Paciente pacienteCreado = appPrincipal.getPacienteController().crearPaciente(paciente);
                exito = (pacienteCreado != null);
                if (!exito) {
                    JOptionPane.showMessageDialog(this,
                        "Ya existe un paciente con este email.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                // Actualizar paciente existente
                paciente.setIdPaciente(pacienteEditar.getIdPaciente());
                Paciente pacienteActualizado = appPrincipal.getPacienteController().actualizarPaciente(paciente);
                exito = (pacienteActualizado != null);
                if (!exito) {
                    JOptionPane.showMessageDialog(this,
                        "Ya existe otro paciente con este email.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            if (exito) {
                guardadoExitoso = true;
                JOptionPane.showMessageDialog(this,
                    pacienteEditar == null ? "Paciente creado correctamente." : "Paciente actualizado correctamente.",
                    "Éxito",
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar paciente: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Valida que los campos obligatorios estén completos
     */
    private boolean validarCamposObligatorios() {
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El nombre es obligatorio.",
                "Campo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return false;
        }

        if (txtApellido.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El apellido es obligatorio.",
                "Campo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtApellido.requestFocus();
            return false;
        }

        if (txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "El email es obligatorio.",
                "Campo requerido",
                JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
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
     * Crea un objeto Paciente desde los datos del formulario
     */
    private Paciente crearPacienteDesdeFormulario() {
        Paciente paciente = new Paciente();

        paciente.setNombre(txtNombre.getText().trim());
        paciente.setApellido(txtApellido.getText().trim());
        paciente.setEmail(txtEmail.getText().trim());
        paciente.setTelefono(txtTelefono.getText().trim());
        paciente.setGenero((Paciente.Genero) comboGenero.getSelectedItem());
        paciente.setDireccion(txtDireccion.getText().trim());

        // Parsear fecha de nacimiento
        String fechaStr = txtFechaNacimiento.getText().trim();
        if (!fechaStr.isEmpty()) {
            try {
                paciente.setFechaNacimiento(LocalDate.parse(fechaStr));
            } catch (Exception e) {
                // Si hay error, dejar null
            }
        }

        return paciente;
    }

    /**
     * Indica si el guardado fue exitoso
     */
    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}