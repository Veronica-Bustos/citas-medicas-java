package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Collections;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Medico;

/**
 * Diálogo modal para crear/editar médicos
 */
public class VistaFormularioMedico extends JDialog {

    private SistemaCitasApp appPrincipal;
    private Medico medicoEditar;
    private boolean guardadoExitoso = false;

    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtEmail;
    private JTextField txtTelefono;
    private JTextField txtCedulaProfesional;

    private JButton btnGuardar;
    private JButton btnCancelar;

    public VistaFormularioMedico(JFrame parent, SistemaCitasApp app, Medico medico) {
        super(parent, medico == null ? "Nuevo Médico" : "Editar Médico", true);
        this.appPrincipal = app;
        this.medicoEditar = medico;

        initComponents();
        if (medico != null) {
            cargarDatosMedico(medico);
        }

        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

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
        panelFormulario.add(new JLabel("Cédula Profesional:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtCedulaProfesional = new JTextField(20);
        panelFormulario.add(txtCedulaProfesional, gbc);

        add(panelFormulario, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout());
        btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarMedico());
        btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);

        configurarValidacion();
    }

    private void configurarValidacion() {
        txtEmail.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                validarEmail();
            }
        });
    }

    private void cargarDatosMedico(Medico medico) {
        txtNombre.setText(medico.getNombre());
        txtApellido.setText(medico.getApellido());
        txtEmail.setText(medico.getEmail());
        txtTelefono.setText(medico.getTelefono() != null ? medico.getTelefono() : "");
        txtCedulaProfesional.setText(medico.getCedulaProfesional());
    }

    private boolean validarEmail() {
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            return true;
        }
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

    private boolean validarCamposObligatorios() {
        if (txtNombre.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return false;
        }
        if (txtApellido.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El apellido es obligatorio.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtApellido.requestFocus();
            return false;
        }
        if (txtEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El email es obligatorio.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtEmail.requestFocus();
            return false;
        }
        if (txtCedulaProfesional.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La cédula profesional es obligatoria.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtCedulaProfesional.requestFocus();
            return false;
        }
        return true;
    }

    private void guardarMedico() {
        if (!validarCamposObligatorios() || !validarEmail()) {
            return;
        }

        try {
            Medico medico = new Medico();
            medico.setNombre(txtNombre.getText().trim());
            medico.setApellido(txtApellido.getText().trim());
            medico.setEmail(txtEmail.getText().trim());
            medico.setTelefono(txtTelefono.getText().trim());
            medico.setCedulaProfesional(txtCedulaProfesional.getText().trim());

            if (medicoEditar == null) {
                Medico creado = appPrincipal.getMedicoController().crearMedico(
                    medico, Collections.emptyList(), Collections.emptyList());
                if (creado == null) {
                    JOptionPane.showMessageDialog(this,
                        "Ya existe un médico con este email o cédula profesional.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                medico.setIdMedico(medicoEditar.getIdMedico());
                Medico actualizado = appPrincipal.getMedicoController().actualizarMedico(medico);
                if (actualizado == null) {
                    JOptionPane.showMessageDialog(this,
                        "Ya existe otro médico con este email o cédula profesional.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            guardadoExitoso = true;
            JOptionPane.showMessageDialog(this,
                medicoEditar == null ? "Médico creado correctamente." : "Médico actualizado correctamente.",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar médico: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
