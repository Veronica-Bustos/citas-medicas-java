package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Paciente;

/**
 * Vista para listar y gestionar pacientes
 */
public class VistaListaPacientes extends JPanel {

    private SistemaCitasApp appPrincipal;
    private JTable tablaPacientes;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnNuevo;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnVerDetalles;
    private JButton btnRefrescar;

    public VistaListaPacientes(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        cargarPacientes();
    }

    /**
     * Inicializa los componentes de la vista
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior con título y búsqueda
        JPanel panelSuperior = new JPanel(new BorderLayout());

        JLabel lblTitulo = new JLabel("Gestión de Pacientes", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarPacientes());
        panelBusqueda.add(btnBuscar);

        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarPacientes());
        panelBusqueda.add(btnRefrescar);

        panelSuperior.add(panelBusqueda, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        // Tabla de pacientes
        crearTablaPacientes();
        JScrollPane scrollPane = new JScrollPane(tablaPacientes);
        add(scrollPane, BorderLayout.CENTER);

        // Panel de botones inferior
        JPanel panelBotones = new JPanel(new FlowLayout());

        btnNuevo = new JButton("Nuevo Paciente");
        btnNuevo.addActionListener(e -> abrirFormularioNuevoPaciente());

        btnEditar = new JButton("Editar");
        btnEditar.addActionListener(e -> editarPacienteSeleccionado());
        btnEditar.setEnabled(false);

        btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarPacienteSeleccionado());
        btnEliminar.setEnabled(false);

        btnVerDetalles = new JButton("Ver Detalles");
        btnVerDetalles.addActionListener(e -> verDetallesPacienteSeleccionado());
        btnVerDetalles.setEnabled(false);

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVerDetalles);

        add(panelBotones, BorderLayout.SOUTH);

        // Configurar eventos de la tabla
        configurarEventosTabla();
    }

    /**
     * Crea la tabla de pacientes
     */
    private void crearTablaPacientes() {
        String[] columnas = {"ID", "Nombre", "Apellido", "Email", "Teléfono", "Fecha Nacimiento", "Edad", "Género"};

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // No editable
            }
        };

        tablaPacientes = new JTable(modeloTabla);
        tablaPacientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaPacientes.getTableHeader().setReorderingAllowed(false);

        // Ajustar anchos de columna
        tablaPacientes.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tablaPacientes.getColumnModel().getColumn(1).setPreferredWidth(120); // Nombre
        tablaPacientes.getColumnModel().getColumn(2).setPreferredWidth(120); // Apellido
        tablaPacientes.getColumnModel().getColumn(3).setPreferredWidth(200); // Email
        tablaPacientes.getColumnModel().getColumn(4).setPreferredWidth(120); // Teléfono
        tablaPacientes.getColumnModel().getColumn(5).setPreferredWidth(120); // Fecha Nacimiento
        tablaPacientes.getColumnModel().getColumn(6).setPreferredWidth(60);  // Edad
        tablaPacientes.getColumnModel().getColumn(7).setPreferredWidth(80);  // Género
    }

    /**
     * Configura los eventos de la tabla
     */
    private void configurarEventosTabla() {
        tablaPacientes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaSeleccionada = tablaPacientes.getSelectedRow();
                boolean haySeleccion = filaSeleccionada >= 0;

                btnEditar.setEnabled(haySeleccion);
                btnEliminar.setEnabled(haySeleccion);
                btnVerDetalles.setEnabled(haySeleccion);

                // Doble clic para ver detalles
                if (e.getClickCount() == 2 && haySeleccion) {
                    verDetallesPacienteSeleccionado();
                }
            }
        });
    }

    /**
     * Carga todos los pacientes en la tabla
     */
    private void cargarPacientes() {
        try {
            List<Paciente> pacientes = appPrincipal.getPacienteController().listarPacientes();
            actualizarTabla(pacientes);
        } catch (Exception e) {
            String mensaje = "Error al cargar pacientes: " + e.getMessage();
            if (e.getMessage().contains("No se puede conectar a la base de datos")) {
                mensaje += "\n\nVerifique que:\n" +
                          "• El servidor MySQL esté ejecutándose\n" +
                          "• La base de datos 'citas_medicas_db' exista\n" +
                          "• Las credenciales de conexión sean correctas\n\n" +
                          "La aplicación puede continuar, pero algunas funcionalidades estarán limitadas.";
            }
            JOptionPane.showMessageDialog(this,
                mensaje,
                "Error de Conexión",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Busca pacientes según el criterio
     */
    private void buscarPacientes() {
        String criterio = txtBuscar.getText().trim();
        if (criterio.isEmpty()) {
            cargarPacientes();
            return;
        }

        try {
            List<Paciente> pacientes = appPrincipal.getPacienteController().buscarPacientePorNombre(criterio);
            actualizarTabla(pacientes);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar pacientes: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Actualiza la tabla con la lista de pacientes
     */
    private void actualizarTabla(List<Paciente> pacientes) {
        modeloTabla.setRowCount(0);

        for (Paciente paciente : pacientes) {
            int edad = appPrincipal.getPacienteController().calcularEdad(paciente.getFechaNacimiento());

            Object[] fila = {
                paciente.getIdPaciente(),
                paciente.getNombre(),
                paciente.getApellido(),
                paciente.getEmail(),
                paciente.getTelefono(),
                paciente.getFechaNacimiento() != null ? paciente.getFechaNacimiento().toString() : "",
                edad,
                paciente.getGenero() != null ? paciente.getGenero().toString() : ""
            };

            modeloTabla.addRow(fila);
        }
    }

    /**
     * Abre el formulario para crear un nuevo paciente
     */
    private void abrirFormularioNuevoPaciente() {
        VistaFormularioPaciente dialog = new VistaFormularioPaciente(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            appPrincipal,
            null // null indica nuevo paciente
        );
        dialog.setVisible(true);

        // Recargar tabla después de cerrar el diálogo
        if (dialog.isGuardadoExitoso()) {
            cargarPacientes();
        }
    }

    /**
     * Edita el paciente seleccionado
     */
    private void editarPacienteSeleccionado() {
        int filaSeleccionada = tablaPacientes.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        try {
            int idPaciente = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            Paciente paciente = appPrincipal.getPacienteController().buscarPorId(idPaciente);

            if (paciente != null) {
                VistaFormularioPaciente dialog = new VistaFormularioPaciente(
                    (JFrame) SwingUtilities.getWindowAncestor(this),
                    appPrincipal,
                    paciente
                );
                dialog.setVisible(true);

                // Recargar tabla después de cerrar el diálogo
                if (dialog.isGuardadoExitoso()) {
                    cargarPacientes();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al editar paciente: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Elimina el paciente seleccionado
     */
    private void eliminarPacienteSeleccionado() {
        int filaSeleccionada = tablaPacientes.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        int idPaciente = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombrePaciente = (String) modeloTabla.getValueAt(filaSeleccionada, 1) + " " +
                               (String) modeloTabla.getValueAt(filaSeleccionada, 2);

        int opcion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea eliminar al paciente:\n" + nombrePaciente + "?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            try {
                boolean eliminado = appPrincipal.getPacienteController().eliminarPaciente(idPaciente);
                if (eliminado) {
                    JOptionPane.showMessageDialog(this,
                        "Paciente eliminado correctamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);
                    cargarPacientes();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "No se pudo eliminar el paciente.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar paciente: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Muestra los detalles del paciente seleccionado
     */
    private void verDetallesPacienteSeleccionado() {
        int filaSeleccionada = tablaPacientes.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        try {
            int idPaciente = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            Paciente paciente = appPrincipal.getPacienteController().buscarPorId(idPaciente);

            if (paciente != null) {
                mostrarDialogoDetallesPaciente(paciente);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar detalles del paciente: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Muestra un diálogo con los detalles completos del paciente
     */
    private void mostrarDialogoDetallesPaciente(Paciente paciente) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Detalles del Paciente", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalles = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Información básica
        gbc.gridx = 0; gbc.gridy = 0;
        panelDetalles.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(String.valueOf(paciente.getIdPaciente())), gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panelDetalles.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(paciente.getNombre() + " " + paciente.getApellido()), gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panelDetalles.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(paciente.getEmail()), gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panelDetalles.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(paciente.getTelefono() != null ? paciente.getTelefono() : ""), gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        panelDetalles.add(new JLabel("Fecha de Nacimiento:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(paciente.getFechaNacimiento() != null ? paciente.getFechaNacimiento().toString() : ""), gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        panelDetalles.add(new JLabel("Edad:"), gbc);
        gbc.gridx = 1;
        int edad = appPrincipal.getPacienteController().calcularEdad(paciente.getFechaNacimiento());
        panelDetalles.add(new JLabel(String.valueOf(edad) + " años"), gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        panelDetalles.add(new JLabel("Género:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(paciente.getGenero() != null ? paciente.getGenero().toString() : ""), gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        panelDetalles.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(paciente.getDireccion() != null ? paciente.getDireccion() : ""), gbc);

        dialog.add(new JScrollPane(panelDetalles), BorderLayout.CENTER);

        // Botón cerrar
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialog.dispose());
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnCerrar);
        dialog.add(panelBotones, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    /**
     * Refresca los datos de la vista
     */
    public void refrescarDatos() {
        cargarPacientes();
    }
}