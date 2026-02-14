package com.veronica.citasmedicas.views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;

/**
 * Componente de calendario mensual con badges de conteo de citas.
 * Muestra una grilla de 7 columnas (Lun-Dom) con navegación de mes.
 */
public class PanelCalendarioMes extends JPanel {

    private YearMonth mesActual;
    private LocalDate fechaSeleccionada;
    private Map<LocalDate, Long> conteosCitas = Collections.emptyMap();

    private JLabel lblMesAnio;
    private JPanel gridDias;

    private Consumer<LocalDate> onFechaSeleccionada;
    private Consumer<YearMonth> onMesCambiado;

    private static final String[] NOMBRES_DIAS = {"Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"};

    public PanelCalendarioMes() {
        mesActual = YearMonth.now();
        fechaSeleccionada = LocalDate.now();
        setLayout(new BorderLayout(0, 4));
        initComponents();
        renderizarCalendario();
    }

    private void initComponents() {
        // Panel de navegación superior
        JPanel panelNav = new JPanel(new BorderLayout());
        panelNav.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        JButton btnAnterior = new JButton("<");
        btnAnterior.setFocusPainted(false);
        btnAnterior.addActionListener(e -> navegarMes(-1));

        JButton btnSiguiente = new JButton(">");
        btnSiguiente.setFocusPainted(false);
        btnSiguiente.addActionListener(e -> navegarMes(1));

        lblMesAnio = new JLabel("", SwingConstants.CENTER);
        lblMesAnio.setFont(lblMesAnio.getFont().deriveFont(Font.BOLD, 14f));

        JButton btnHoy = new JButton("Hoy");
        btnHoy.setFocusPainted(false);
        btnHoy.addActionListener(e -> irAHoy());

        JPanel panelIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        panelIzq.add(btnAnterior);

        JPanel panelDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 2, 0));
        panelDer.add(btnHoy);
        panelDer.add(btnSiguiente);

        panelNav.add(panelIzq, BorderLayout.WEST);
        panelNav.add(lblMesAnio, BorderLayout.CENTER);
        panelNav.add(panelDer, BorderLayout.EAST);

        add(panelNav, BorderLayout.NORTH);

        // Panel para la grilla del calendario
        gridDias = new JPanel();
        add(gridDias, BorderLayout.CENTER);
    }

    private void renderizarCalendario() {
        gridDias.removeAll();
        // 7 columnas, hasta 7 filas (1 header + 6 semanas máx)
        gridDias.setLayout(new GridLayout(0, 7, 2, 2));

        // Actualizar label del mes
        String nombreMes = mesActual.getMonth().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"));
        nombreMes = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1);
        lblMesAnio.setText(nombreMes + " " + mesActual.getYear());

        // Headers de días
        for (String dia : NOMBRES_DIAS) {
            JLabel lbl = new JLabel(dia, SwingConstants.CENTER);
            lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 11f));
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            Color disabledFg = UIManager.getColor("Label.disabledForeground");
            if (disabledFg != null) {
                lbl.setForeground(disabledFg);
            }
            gridDias.add(lbl);
        }

        // Calcular primer día del mes y su posición en la semana (Lun=1)
        LocalDate primerDia = mesActual.atDay(1);
        int diaSemanaPrimero = primerDia.getDayOfWeek().getValue(); // 1=Lun, 7=Dom
        int diasEnMes = mesActual.lengthOfMonth();

        // Mes anterior para rellenar
        YearMonth mesAnterior = mesActual.minusMonths(1);
        int diasMesAnterior = mesAnterior.lengthOfMonth();

        // Celdas vacías antes del día 1 (días del mes anterior)
        for (int i = 1; i < diaSemanaPrimero; i++) {
            int diaAnterior = diasMesAnterior - (diaSemanaPrimero - 1) + i;
            LocalDate fechaAnterior = mesAnterior.atDay(diaAnterior);
            gridDias.add(crearCeldaDia(diaAnterior, fechaAnterior, false));
        }

        // Días del mes actual
        for (int dia = 1; dia <= diasEnMes; dia++) {
            LocalDate fecha = mesActual.atDay(dia);
            gridDias.add(crearCeldaDia(dia, fecha, true));
        }

        // Rellenar con días del siguiente mes
        int celdasUsadas = (diaSemanaPrimero - 1) + diasEnMes;
        int filasNecesarias = (int) Math.ceil(celdasUsadas / 7.0);
        int totalCeldas = filasNecesarias * 7;
        int diasSiguiente = totalCeldas - celdasUsadas;
        YearMonth mesSiguiente = mesActual.plusMonths(1);
        for (int i = 1; i <= diasSiguiente; i++) {
            LocalDate fechaSiguiente = mesSiguiente.atDay(i);
            gridDias.add(crearCeldaDia(i, fechaSiguiente, false));
        }

        gridDias.revalidate();
        gridDias.repaint();
    }

    private JPanel crearCeldaDia(int numeroDia, LocalDate fecha, boolean esMesActual) {
        JPanel celda = new JPanel(new BorderLayout(0, 1));
        celda.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        celda.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        celda.setPreferredSize(new Dimension(44, 44));

        LocalDate hoy = LocalDate.now();
        boolean esHoy = fecha.equals(hoy);
        boolean esSeleccionado = fecha.equals(fechaSeleccionada);

        // Colores del tema
        Color bgNormal = UIManager.getColor("Panel.background");
        Color fgNormal = UIManager.getColor("Label.foreground");
        Color fgDisabled = UIManager.getColor("Label.disabledForeground");
        Color selBg = UIManager.getColor("List.selectionBackground");
        Color selFg = UIManager.getColor("List.selectionForeground");
        Color focusColor = UIManager.getColor("Component.focusColor");

        // Fallbacks
        if (bgNormal == null) bgNormal = getBackground();
        if (fgNormal == null) fgNormal = getForeground();
        if (fgDisabled == null) fgDisabled = Color.GRAY;
        if (selBg == null) selBg = new Color(50, 100, 180);
        if (selFg == null) selFg = Color.WHITE;
        if (focusColor == null) focusColor = new Color(60, 130, 220);

        // Aplicar estilo
        celda.setOpaque(true);
        if (esSeleccionado) {
            celda.setBackground(selBg);
        } else {
            celda.setBackground(bgNormal);
        }

        // Borde para hoy
        if (esHoy) {
            Border bordeFocus = BorderFactory.createLineBorder(focusColor, 2);
            Border padding = BorderFactory.createEmptyBorder(1, 1, 1, 1);
            celda.setBorder(BorderFactory.createCompoundBorder(bordeFocus, padding));
        }

        // Label del número de día
        JLabel lblDia = new JLabel(String.valueOf(numeroDia), SwingConstants.CENTER);
        lblDia.setFont(lblDia.getFont().deriveFont(12f));
        if (esSeleccionado) {
            lblDia.setForeground(selFg);
        } else if (!esMesActual) {
            lblDia.setForeground(fgDisabled);
        } else {
            lblDia.setForeground(fgNormal);
        }
        celda.add(lblDia, BorderLayout.CENTER);

        // Badge de conteo
        Long conteo = conteosCitas.get(fecha);
        if (conteo != null && conteo > 0) {
            JLabel lblBadge = new JLabel(String.valueOf(conteo), SwingConstants.CENTER);
            lblBadge.setOpaque(true);
            lblBadge.setBackground(focusColor);
            lblBadge.setForeground(Color.WHITE);
            lblBadge.setFont(lblBadge.getFont().deriveFont(Font.BOLD, 9f));
            lblBadge.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            celda.add(lblBadge, BorderLayout.SOUTH);
        }

        // Click handler
        celda.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                fechaSeleccionada = fecha;
                // Si el click es en un día fuera del mes actual, navegar a ese mes
                if (!esMesActual) {
                    mesActual = YearMonth.from(fecha);
                    renderizarCalendario();
                    if (onMesCambiado != null) {
                        onMesCambiado.accept(mesActual);
                    }
                } else {
                    renderizarCalendario();
                }
                if (onFechaSeleccionada != null) {
                    onFechaSeleccionada.accept(fecha);
                }
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!fecha.equals(fechaSeleccionada)) {
                    Color hoverBg = UIManager.getColor("List.selectionBackground");
                    if (hoverBg == null) hoverBg = new Color(50, 100, 180);
                    celda.setBackground(new Color(
                        hoverBg.getRed(), hoverBg.getGreen(), hoverBg.getBlue(), 60));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (fecha.equals(fechaSeleccionada)) {
                    Color sBg = UIManager.getColor("List.selectionBackground");
                    if (sBg == null) sBg = new Color(50, 100, 180);
                    celda.setBackground(sBg);
                } else {
                    Color bg = UIManager.getColor("Panel.background");
                    if (bg == null) bg = getBackground();
                    celda.setBackground(bg);
                }
            }
        });

        return celda;
    }

    private void navegarMes(int delta) {
        mesActual = mesActual.plusMonths(delta);
        renderizarCalendario();
        if (onMesCambiado != null) {
            onMesCambiado.accept(mesActual);
        }
    }

    private void irAHoy() {
        LocalDate hoy = LocalDate.now();
        boolean cambioMes = !mesActual.equals(YearMonth.from(hoy));
        mesActual = YearMonth.from(hoy);
        fechaSeleccionada = hoy;
        renderizarCalendario();
        if (cambioMes && onMesCambiado != null) {
            onMesCambiado.accept(mesActual);
        }
        if (onFechaSeleccionada != null) {
            onFechaSeleccionada.accept(hoy);
        }
    }

    // --- API pública ---

    public void setConteosCitas(Map<LocalDate, Long> conteos) {
        this.conteosCitas = conteos != null ? conteos : Collections.emptyMap();
        renderizarCalendario();
    }

    public void setFechaSeleccionada(LocalDate fecha) {
        this.fechaSeleccionada = fecha;
        renderizarCalendario();
    }

    public LocalDate getFechaSeleccionada() {
        return fechaSeleccionada;
    }

    public YearMonth getMesActual() {
        return mesActual;
    }

    public void setMes(YearMonth mes) {
        this.mesActual = mes;
        renderizarCalendario();
    }

    public void setOnFechaSeleccionada(Consumer<LocalDate> callback) {
        this.onFechaSeleccionada = callback;
    }

    public void setOnMesCambiado(Consumer<YearMonth> callback) {
        this.onMesCambiado = callback;
    }
}
