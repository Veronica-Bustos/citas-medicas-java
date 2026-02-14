package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Cita;
import com.veronica.citasmedicas.models.Especialidad;
import com.veronica.citasmedicas.models.Hospital;
import com.veronica.citasmedicas.models.Medico;
import com.veronica.citasmedicas.models.MedicoHospital;
import com.veronica.citasmedicas.models.Paciente;

/**
 * Diálogo modal para crear/editar citas médicas
 */
public class VistaFormularioCita extends JDialog {

    private SistemaCitasApp appPrincipal;
    private Cita citaEditar;
    private boolean guardadoExitoso = false;

    private JComboBox<String> comboPaciente;
    private JComboBox<String> comboEspecialidad;
    private JComboBox<String> comboMedico;
    private JComboBox<String> comboHospital;
    private JSpinner spinnerFechaHora;
    private JSpinner spinnerDuracion;
    private JTextField txtMotivo;
    private JTextArea txtNotas;

    private List<Paciente> pacientes = new ArrayList<>();
    private List<Especialidad> especialidades = new ArrayList<>();
    private List<Medico> medicosFiltrados = new ArrayList<>();
    private List<Hospital> hospitalesFiltrados = new ArrayList<>();

    public VistaFormularioCita(JFrame parent, SistemaCitasApp app, Cita cita) {
        super(parent, cita == null ? "Nueva Cita" : "Editar Cita", true);
        this.appPrincipal = app;
        this.citaEditar = cita;

        initComponents();
        cargarDatosIniciales();
        if (cita != null) {
            cargarDatosCita(cita);
        }

        pack();
        setSize(500, getHeight());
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

        // Paciente
        gbc.gridx = 0; gbc.gridy = 0;
        panelFormulario.add(new JLabel("Paciente:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboPaciente = new JComboBox<>();
        panelFormulario.add(comboPaciente, gbc);

        // Especialidad
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Especialidad:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboEspecialidad = new JComboBox<>();
        comboEspecialidad.addActionListener(e -> filtrarMedicos());
        panelFormulario.add(comboEspecialidad, gbc);

        // Médico
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Médico:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboMedico = new JComboBox<>();
        comboMedico.addActionListener(e -> filtrarHospitales());
        panelFormulario.add(comboMedico, gbc);

        // Hospital
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Hospital:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        comboHospital = new JComboBox<>();
        panelFormulario.add(comboHospital, gbc);

        // Fecha y hora
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Fecha y Hora:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        spinnerFechaHora = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinnerFechaHora, "yyyy-MM-dd HH:mm");
        spinnerFechaHora.setEditor(dateEditor);
        spinnerFechaHora.setValue(new Date());
        panelFormulario.add(spinnerFechaHora, gbc);

        // Duración
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Duración (min):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        spinnerDuracion = new JSpinner(new SpinnerNumberModel(30, 15, 120, 15));
        panelFormulario.add(spinnerDuracion, gbc);

        // Motivo
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Motivo:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        txtMotivo = new JTextField(20);
        panelFormulario.add(txtMotivo, gbc);

        // Notas
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.0;
        panelFormulario.add(new JLabel("Notas:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        txtNotas = new JTextArea(3, 20);
        txtNotas.setLineWrap(true);
        txtNotas.setWrapStyleWord(true);
        panelFormulario.add(new JScrollPane(txtNotas), gbc);

        add(panelFormulario, BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout());
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardarCita());
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void cargarDatosIniciales() {
        try {
            // Cargar pacientes
            pacientes = appPrincipal.getPacienteController().listarPacientes();
            comboPaciente.removeAllItems();
            for (Paciente p : pacientes) {
                comboPaciente.addItem(p.getNombre() + " " + p.getApellido());
            }

            // Cargar especialidades
            especialidades = appPrincipal.getEspecialidadController().listarEspecialidades();
            comboEspecialidad.removeAllItems();
            for (Especialidad e : especialidades) {
                comboEspecialidad.addItem(e.getNombreEspecialidad());
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar datos: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrarMedicos() {
        int idx = comboEspecialidad.getSelectedIndex();
        if (idx < 0) return;

        try {
            String nombreEspecialidad = especialidades.get(idx).getNombreEspecialidad();
            medicosFiltrados = appPrincipal.getEspecialidadController()
                .obtenerMedicosPorEspecialidad(nombreEspecialidad);

            comboMedico.removeAllItems();
            for (Medico m : medicosFiltrados) {
                comboMedico.addItem(m.getNombre() + " " + m.getApellido());
            }
        } catch (Exception e) {
            // Mantener combo vacío
        }
    }

    private void filtrarHospitales() {
        int idx = comboMedico.getSelectedIndex();
        if (idx < 0) return;

        try {
            Medico medico = medicosFiltrados.get(idx);
            List<MedicoHospital> horarios = appPrincipal.getMedicoController()
                .obtenerHospitalesDondeTrabaja(medico.getIdMedico());

            // Obtener hospitales únicos
            hospitalesFiltrados = horarios.stream()
                .map(MedicoHospital::getHospital)
                .collect(Collectors.toMap(Hospital::getIdHospital, h -> h, (a, b) -> a))
                .values().stream().collect(Collectors.toList());

            comboHospital.removeAllItems();
            for (Hospital h : hospitalesFiltrados) {
                comboHospital.addItem(h.getNombreHospital());
            }
        } catch (Exception e) {
            // Mantener combo vacío
        }
    }

    private void cargarDatosCita(Cita cita) {
        // Seleccionar paciente
        for (int i = 0; i < pacientes.size(); i++) {
            if (pacientes.get(i).getIdPaciente().equals(cita.getPaciente().getIdPaciente())) {
                comboPaciente.setSelectedIndex(i);
                break;
            }
        }

        // Seleccionar especialidad
        for (int i = 0; i < especialidades.size(); i++) {
            if (especialidades.get(i).getIdEspecialidad().equals(cita.getEspecialidad().getIdEspecialidad())) {
                comboEspecialidad.setSelectedIndex(i);
                break;
            }
        }

        // Seleccionar médico (después del filtro por especialidad)
        for (int i = 0; i < medicosFiltrados.size(); i++) {
            if (medicosFiltrados.get(i).getIdMedico().equals(cita.getMedico().getIdMedico())) {
                comboMedico.setSelectedIndex(i);
                break;
            }
        }

        // Seleccionar hospital (después del filtro por médico)
        for (int i = 0; i < hospitalesFiltrados.size(); i++) {
            if (hospitalesFiltrados.get(i).getIdHospital().equals(cita.getHospital().getIdHospital())) {
                comboHospital.setSelectedIndex(i);
                break;
            }
        }

        // Fecha y hora
        LocalDateTime ldt = cita.getFechaHora();
        Date date = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        spinnerFechaHora.setValue(date);

        // Duración
        spinnerDuracion.setValue(cita.getDuracionMinutos() != null ? cita.getDuracionMinutos() : 30);

        // Motivo y notas
        txtMotivo.setText(cita.getMotivo());
        txtNotas.setText(cita.getNotas() != null ? cita.getNotas() : "");
    }

    private void guardarCita() {
        // Validaciones
        if (comboPaciente.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un paciente.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (comboMedico.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un médico.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (comboHospital.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un hospital.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtMotivo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El motivo es obligatorio.",
                "Campo requerido", JOptionPane.WARNING_MESSAGE);
            txtMotivo.requestFocus();
            return;
        }

        try {
            Paciente paciente = pacientes.get(comboPaciente.getSelectedIndex());
            Especialidad especialidad = especialidades.get(comboEspecialidad.getSelectedIndex());
            Medico medico = medicosFiltrados.get(comboMedico.getSelectedIndex());
            Hospital hospital = hospitalesFiltrados.get(comboHospital.getSelectedIndex());

            Date fechaDate = (Date) spinnerFechaHora.getValue();
            LocalDateTime fechaHora = fechaDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();

            int duracion = (Integer) spinnerDuracion.getValue();

            Cita cita = new Cita();
            cita.setPaciente(paciente);
            cita.setEspecialidad(especialidad);
            cita.setMedico(medico);
            cita.setHospital(hospital);
            cita.setFechaHora(fechaHora);
            cita.setDuracionMinutos(duracion);
            cita.setMotivo(txtMotivo.getText().trim());
            cita.setNotas(txtNotas.getText().trim().isEmpty() ? null : txtNotas.getText().trim());

            if (citaEditar == null) {
                Cita creada = appPrincipal.getCitaController().programarCita(cita);
                if (creada == null) {
                    String sugerencia = appPrincipal.getCitaController()
                        .obtenerProximaFechaDisponible(medico.getIdMedico(), hospital.getIdHospital(), fechaHora);
                    String mensaje = "El médico no está disponible en ese horario.\n" +
                        "Verifique que el médico trabaje en ese hospital, día y hora.";
                    if (sugerencia != null) {
                        mensaje += "\n\nPróxima disponibilidad:\n" + sugerencia;
                    }
                    JOptionPane.showMessageDialog(this, mensaje,
                        "Conflicto de horario", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                cita.setIdCita(citaEditar.getIdCita());
                cita.setEstado(citaEditar.getEstado());
                Cita actualizada = appPrincipal.getCitaController().actualizarCita(cita);
                if (actualizada == null) {
                    String sugerencia = appPrincipal.getCitaController()
                        .obtenerProximaFechaDisponible(medico.getIdMedico(), hospital.getIdHospital(), fechaHora);
                    String mensaje = "No se pudo actualizar: conflicto de horario con otra cita.";
                    if (sugerencia != null) {
                        mensaje += "\n\nPróxima disponibilidad:\n" + sugerencia;
                    }
                    JOptionPane.showMessageDialog(this, mensaje,
                        "Conflicto de horario", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            guardadoExitoso = true;
            JOptionPane.showMessageDialog(this,
                citaEditar == null ? "Cita programada correctamente." : "Cita actualizada correctamente.",
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al guardar cita: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
