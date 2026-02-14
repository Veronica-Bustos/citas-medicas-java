package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.Dimension;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import com.veronica.citasmedicas.SistemaCitasApp;
import com.veronica.citasmedicas.models.Especialidad;
import com.veronica.citasmedicas.models.Medico;

/**
 * Vista para listar y gestionar médicos
 */
public class VistaListaMedicos extends JPanel {

    private SistemaCitasApp appPrincipal;
    private JTable tablaMedicos;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JButton btnNuevo;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnVerDetalles;
    private JButton btnGestionarEspecialidades;
    private JButton btnGestionarHorarios;
    private JButton btnRefrescar;

    public VistaListaMedicos(SistemaCitasApp app) {
        this.appPrincipal = app;
        initComponents();
        cargarMedicos();
    }

    /**
     * Inicializa los componentes de la vista
     */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior con título y búsqueda
        JPanel panelSuperior = new JPanel(new BorderLayout());

        JLabel lblTitulo = new JLabel("Gestión de Médicos", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        panelSuperior.add(lblTitulo, BorderLayout.NORTH);

        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarMedicos());
        panelBusqueda.add(btnBuscar);

        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarMedicos());
        panelBusqueda.add(btnRefrescar);

        panelSuperior.add(panelBusqueda, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        // Tabla de médicos
        crearTablaMedicos();
        JScrollPane scrollPane = new JScrollPane(tablaMedicos);
        add(scrollPane, BorderLayout.CENTER);

        // Panel de botones inferior
        JPanel panelBotones = new JPanel(new FlowLayout());

        btnNuevo = new JButton("Nuevo Médico");
        btnNuevo.addActionListener(e -> abrirFormularioNuevoMedico());

        btnEditar = new JButton("Editar");
        btnEditar.addActionListener(e -> editarMedicoSeleccionado());
        btnEditar.setEnabled(false);

        btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarMedicoSeleccionado());
        btnEliminar.setEnabled(false);

        btnVerDetalles = new JButton("Ver Detalles");
        btnVerDetalles.addActionListener(e -> verDetallesMedicoSeleccionado());
        btnVerDetalles.setEnabled(false);

        btnGestionarEspecialidades = new JButton("Especialidades");
        btnGestionarEspecialidades.addActionListener(e -> gestionarEspecialidadesMedico());
        btnGestionarEspecialidades.setEnabled(false);

        btnGestionarHorarios = new JButton("Horarios");
        btnGestionarHorarios.addActionListener(e -> gestionarHorariosMedico());
        btnGestionarHorarios.setEnabled(false);

        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnVerDetalles);
        panelBotones.add(btnGestionarEspecialidades);
        panelBotones.add(btnGestionarHorarios);

        add(panelBotones, BorderLayout.SOUTH);

        // Configurar eventos de la tabla
        configurarEventosTabla();
    }

    /**
     * Crea la tabla de médicos
     */
    private void crearTablaMedicos() {
        String[] columnas = {"ID", "Nombre", "Apellido", "Email", "Teléfono", "Cédula Profesional", "Especialidad Principal"};

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // No editable
            }
        };

        tablaMedicos = new JTable(modeloTabla);
        tablaMedicos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaMedicos.getTableHeader().setReorderingAllowed(false);

        // Ajustar anchos de columna
        tablaMedicos.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        tablaMedicos.getColumnModel().getColumn(1).setPreferredWidth(120); // Nombre
        tablaMedicos.getColumnModel().getColumn(2).setPreferredWidth(120); // Apellido
        tablaMedicos.getColumnModel().getColumn(3).setPreferredWidth(200); // Email
        tablaMedicos.getColumnModel().getColumn(4).setPreferredWidth(120); // Teléfono
        tablaMedicos.getColumnModel().getColumn(5).setPreferredWidth(150); // Cédula
        tablaMedicos.getColumnModel().getColumn(6).setPreferredWidth(150); // Especialidad Principal
    }

    /**
     * Configura los eventos de la tabla
     */
    private void configurarEventosTabla() {
        tablaMedicos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaSeleccionada = tablaMedicos.getSelectedRow();
                boolean haySeleccion = filaSeleccionada >= 0;

                btnEditar.setEnabled(haySeleccion);
                btnEliminar.setEnabled(haySeleccion);
                btnVerDetalles.setEnabled(haySeleccion);
                btnGestionarEspecialidades.setEnabled(haySeleccion);
                btnGestionarHorarios.setEnabled(haySeleccion);

                // Doble clic para ver detalles
                if (e.getClickCount() == 2 && haySeleccion) {
                    verDetallesMedicoSeleccionado();
                }
            }
        });
    }

    /**
     * Carga todos los médicos en la tabla
     */
    private void cargarMedicos() {
        try {
            List<Medico> medicos = appPrincipal.getMedicoController().listarMedicos();
            actualizarTabla(medicos);
        } catch (Exception e) {
            String mensaje = "Error al cargar médicos: " + e.getMessage();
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
     * Busca médicos según el criterio
     */
    private void buscarMedicos() {
        String criterio = txtBuscar.getText().trim();
        if (criterio.isEmpty()) {
            cargarMedicos();
            return;
        }

        try {
            // Buscar por nombre, apellido, email o cédula
            List<Medico> todosMedicos = appPrincipal.getMedicoController().listarMedicos();
            List<Medico> medicosFiltrados = todosMedicos.stream()
                .filter(medico ->
                    medico.getNombre().toLowerCase().contains(criterio.toLowerCase()) ||
                    medico.getApellido().toLowerCase().contains(criterio.toLowerCase()) ||
                    medico.getEmail().toLowerCase().contains(criterio.toLowerCase()) ||
                    medico.getCedulaProfesional().toLowerCase().contains(criterio.toLowerCase())
                )
                .toList();

            actualizarTabla(medicosFiltrados);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al buscar médicos: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Actualiza la tabla con la lista de médicos
     */
    private void actualizarTabla(List<Medico> medicos) {
        modeloTabla.setRowCount(0);

        for (Medico medico : medicos) {
            // Obtener especialidad principal
            String especialidadPrincipal = "Sin especialidad";
            try {
                // Nota: obtenerEspecialidadesMedico devuelve List<Especialidad>, no MedicoEspecialidad
                List<Especialidad> especialidades = appPrincipal.getMedicoController()
                    .obtenerEspecialidadesMedico(medico.getIdMedico());

                if (!especialidades.isEmpty()) {
                    especialidadPrincipal = especialidades.get(0).getNombreEspecialidad();
                }

            } catch (Exception e) {
                // Mantener valor por defecto
            }

            Object[] fila = {
                medico.getIdMedico(),
                medico.getNombre(),
                medico.getApellido(),
                medico.getEmail(),
                medico.getTelefono(),
                medico.getCedulaProfesional(),
                especialidadPrincipal
            };

            modeloTabla.addRow(fila);
        }
    }

    /**
     * Abre el formulario para crear un nuevo médico
     */
    private void abrirFormularioNuevoMedico() {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        VistaFormularioMedico dialogo = new VistaFormularioMedico(parent, appPrincipal, null);
        dialogo.setVisible(true);
        if (dialogo.isGuardadoExitoso()) {
            cargarMedicos();
        }
    }

    /**
     * Edita el médico seleccionado
     */
    private void editarMedicoSeleccionado() {
        int filaSeleccionada = tablaMedicos.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        try {
            int idMedico = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            Medico medico = appPrincipal.getMedicoController().buscarPorId(idMedico);
            if (medico == null) {
                JOptionPane.showMessageDialog(this, "Médico no encontrado.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
            VistaFormularioMedico dialogo = new VistaFormularioMedico(parent, appPrincipal, medico);
            dialogo.setVisible(true);
            if (dialogo.isGuardadoExitoso()) {
                cargarMedicos();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al editar médico: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Elimina el médico seleccionado
     */
    private void eliminarMedicoSeleccionado() {
        int filaSeleccionada = tablaMedicos.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        int idMedico = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreMedico = (String) modeloTabla.getValueAt(filaSeleccionada, 1) + " " +
                             (String) modeloTabla.getValueAt(filaSeleccionada, 2);

        int opcion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de que desea eliminar al médico:\n" + nombreMedico + "?\n\n" +
            "Esta acción también eliminará todas sus citas programadas.",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            try {
                boolean eliminado = appPrincipal.getMedicoController().eliminarMedico(idMedico);
                if (eliminado) {
                    JOptionPane.showMessageDialog(this,
                        "Médico eliminado correctamente.",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    cargarMedicos();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "No se puede eliminar el médico porque tiene citas activas (pendientes o confirmadas).\n" +
                        "Cancele o complete las citas antes de eliminar.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al eliminar médico: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Muestra los detalles del médico seleccionado
     */
    private void verDetallesMedicoSeleccionado() {
        int filaSeleccionada = tablaMedicos.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        try {
            int idMedico = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
            Medico medico = appPrincipal.getMedicoController().buscarPorId(idMedico);

            if (medico != null) {
                mostrarDialogoDetallesMedico(medico);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Error al cargar detalles del médico: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Gestiona las especialidades del médico
     */
    private void gestionarEspecialidadesMedico() {
        int filaSeleccionada = tablaMedicos.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        int idMedico = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreMedico = (String) modeloTabla.getValueAt(filaSeleccionada, 1) + " " +
                             (String) modeloTabla.getValueAt(filaSeleccionada, 2);

        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogoGestionEspecialidades dialogo = new DialogoGestionEspecialidades(parent, appPrincipal, idMedico, nombreMedico);
        dialogo.setVisible(true);
        if (dialogo.isHuboCambios()) {
            cargarMedicos();
        }
    }

    /**
     * Gestiona los horarios del médico
     */
    private void gestionarHorariosMedico() {
        int filaSeleccionada = tablaMedicos.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }

        int idMedico = (Integer) modeloTabla.getValueAt(filaSeleccionada, 0);
        String nombreMedico = (String) modeloTabla.getValueAt(filaSeleccionada, 1) + " " +
                             (String) modeloTabla.getValueAt(filaSeleccionada, 2);

        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogoGestionHorarios dialogo = new DialogoGestionHorarios(parent, appPrincipal, idMedico, nombreMedico);
        dialogo.setVisible(true);
        if (dialogo.isHuboCambios()) {
            cargarMedicos();
        }
    }

    /**
     * Muestra un diálogo con los detalles completos del médico
     */
    private void mostrarDialogoDetallesMedico(Medico medico) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Detalles del Médico", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(600, 500);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalles = new JPanel(new GridBagLayout());
        panelDetalles.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Información básica
        gbc.gridx = 0; gbc.gridy = 0;
        panelDetalles.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        panelDetalles.add(new JLabel(String.valueOf(medico.getIdMedico())), gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        panelDetalles.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panelDetalles.add(new JLabel(medico.getNombre() + " " + medico.getApellido()), gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0;
        panelDetalles.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panelDetalles.add(new JLabel(medico.getEmail()), gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0;
        panelDetalles.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panelDetalles.add(new JLabel(medico.getTelefono() != null ? medico.getTelefono() : ""), gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        panelDetalles.add(new JLabel("Cédula Profesional:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        panelDetalles.add(new JLabel(medico.getCedulaProfesional()), gbc);

        // Especialidades
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panelDetalles.add(new JLabel("Especialidades:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;

        JTextArea txtEspecialidades = new JTextArea();
        txtEspecialidades.setEditable(false);
        try {
            List<Especialidad> especialidades = appPrincipal.getMedicoController()
                .obtenerEspecialidadesMedico(medico.getIdMedico());

            StringBuilder sb = new StringBuilder();
            for (Especialidad esp : especialidades) {
                sb.append("• ").append(esp.getNombreEspecialidad()).append("\n");
            }

            if (especialidades.isEmpty()) {
                sb.append("Sin especialidades asignadas");
            }

            txtEspecialidades.setText(sb.toString());

        } catch (Exception e) {
            txtEspecialidades.setText("Error al cargar especialidades");
        }

        JScrollPane scrollEspecialidades = new JScrollPane(txtEspecialidades);
        scrollEspecialidades.setPreferredSize(new Dimension(200, 80));
        panelDetalles.add(scrollEspecialidades, gbc);

        dialog.add(panelDetalles, BorderLayout.CENTER);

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
        cargarMedicos();
    }
}