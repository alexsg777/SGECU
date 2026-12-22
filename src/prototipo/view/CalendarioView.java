package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import prototipo.model.Evento;
import prototipo.model.SistemaModel;

public class CalendarioView extends BaseContentView {

    private final SistemaModel model;
    private LocalDate currentDate = LocalDate.now();
    private JPanel calendarContainer;
    private JPanel upcomingRows;
    private JLabel btnMesAnio;

    private JButton btnPrev;
    private JButton btnNext;

    private String filtroActual = "TODOS";

    private JButton btnTodos;
    private JButton btnInternos;
    private JButton btnExternos;

    private Map<LocalDate, String> mapaFestivos = new HashMap<>();

    private static final Color COLOR_INTERNO = new Color(13, 110, 253);
    private static final Color COLOR_EXTERNO = new Color(25, 135, 84);
    private static final Color COLOR_INHABIL_CANCELADO = new Color(253, 126, 20);
    private static final Color COLOR_TEXTO_OSCURO = new Color(33, 37, 41);
    private static final Color COLOR_BORDE_NEUTRO = new Color(222, 226, 230);
    private static final Color COLOR_BG_FESTIVO = new Color(255, 243, 205);

    public CalendarioView(SistemaModel model) {
        super("Calendario de Eventos", "Calendario de Eventos con todos los eventos cívicos");
        this.model = model;

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        btnPrev = UiFactory.secondaryButton("<");
        btnPrev.addActionListener(e -> updateCalendar(currentDate.minusMonths(1)));

        btnMesAnio = new JLabel("", SwingConstants.CENTER);
        btnMesAnio.setFont(UiTheme.TITLE.deriveFont(Font.BOLD, 16f));
        btnMesAnio.setForeground(COLOR_TEXTO_OSCURO);
        btnMesAnio.setPreferredSize(new Dimension(180, 30));

        btnNext = UiFactory.secondaryButton(">");
        btnNext.addActionListener(e -> updateCalendar(currentDate.plusMonths(1)));

        JPanel panelNavegacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelNavegacion.setOpaque(false);
        panelNavegacion.add(btnPrev);
        panelNavegacion.add(btnMesAnio);
        panelNavegacion.add(btnNext);
        toolbar.add(panelNavegacion, BorderLayout.WEST);

        btnTodos = UiFactory.primaryButton("Todos");
        btnInternos = UiFactory.secondaryButton("Internos");
        btnExternos = UiFactory.secondaryButton("Externos");

        toolbar.add(UiFactory.horizontal(btnTodos, btnInternos, btnExternos), BorderLayout.EAST);

        btnTodos.addActionListener(e -> {
            filtroActual = "TODOS";
            refrescar();
        });
        btnInternos.addActionListener(e -> {
            filtroActual = "INTERNO";
            refrescar();
        });
        btnExternos.addActionListener(e -> {
            filtroActual = "EXTERNO";
            refrescar();
        });

        UiFactory.fijarAltura(toolbar);
        body().add(toolbar);
        UiFactory.addGap(body(), 12);

        calendarContainer = new JPanel(new BorderLayout());
        calendarContainer.setOpaque(false);

        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);

        JPanel upcoming = UiFactory.section("Próximos eventos");
        upcomingRows = new JPanel(new GridLayout(0, 1, 0, 8));
        upcomingRows.setOpaque(false);
        upcoming.add(upcomingRows, BorderLayout.CENTER);

        JPanel legend = UiFactory.section("Código de Indicadores");
        JLabel lblLeyenda = new JLabel("<html><body style='font-size:12px; line-height:145%;'>"
                + "<span style='color:#0d6efd; font-size:14px;'>■</span> <b style='font-size:12px;'>Evento Interno</b> (Asistencia Completa)<br>"
                + "<span style='color:#198754; font-size:14px;'>■</span> <b style='font-size:12px;'>Evento Externo</b> (Convocatoria Abierta)<br>"
                + "<span style='color:#fd7e14; font-size:14px;'>■</span> <b style='font-size:12px;'>Día Festivo / Cancelado</b> (Inhábil o Suspendido)<br>"
                + "<span style='color:#0d6efd; font-size:14px;'>●</span> Borde Azul Grueso = <b style='font-size:12px;'>Día Actual (Hoy)</b>"
                + "</body></html>");
        legend.add(lblLeyenda, BorderLayout.CENTER);

        right.add(legend, BorderLayout.NORTH);
        right.add(upcoming, BorderLayout.CENTER);

        body().add(UiFactory.twoColumns(calendarContainer, right, 0.74));

        btnMesAnio.setText(getMesAnioLabel(currentDate));

        refrescar();
    }

    public int getAnioSeleccionado() {
        return currentDate.getYear();
    }

    public void setDiasFestivos(Map<LocalDate, String> festivos) {
        this.mapaFestivos = (festivos != null) ? festivos : new HashMap<>();
    }

    public void addNavegacionListener(ActionListener listener) {
        btnPrev.addActionListener(listener);
        btnNext.addActionListener(listener);
    }

    public void refrescar() {
        marcarFiltroActivo();

        calendarContainer.removeAll();
        calendarContainer.add(monthGrid(currentDate), BorderLayout.CENTER);
        calendarContainer.revalidate();
        calendarContainer.repaint();

        upcomingRows.removeAll();
        proximosEventos(3).forEach(event -> {
            JPanel row = UiFactory.card();
            row.add(new JLabel("<html>"
                    + "<span style='font-size:13px;'><b>" + (event.nombreEvento() != null ? event.nombreEvento() : "") + "</b></span><br>"
                    + "<span style='font-size:11px; color:#6c757d;'>" + event.fecha() + " · " + event.hora() + " hrs</span><br>"
                    + "<span style='font-size:12px; color:#212529;'>" + (event.nombreLugar() != null ? event.nombreLugar() : "") + "</span>"
                    + "</html>"), BorderLayout.CENTER);
            row.add(UiFactory.badge(event.nombreTipoEvento() != null ? event.nombreTipoEvento() : ""), BorderLayout.EAST);
            upcomingRows.add(row);
        });

        if (proximosEventos(3).isEmpty()) {
            upcomingRows.add(new JLabel("No hay eventos próximos agendados."));
        }

        upcomingRows.revalidate();
        upcomingRows.repaint();
    }

    private void marcarFiltroActivo() {
        JButton[] botones = {btnTodos, btnInternos, btnExternos};
        String[] valores = {"TODOS", "INTERNO", "EXTERNO"};

        for (int i = 0; i < botones.length; i++) {
            boolean activo = valores[i].equals(filtroActual);
            botones[i].setBorder(activo
                    ? UiTheme.roundedBorder(COLOR_INTERNO, UiTheme.RADIUS, 6, 13, 6, 13)
                    : UiTheme.roundedBorder(COLOR_BORDE_NEUTRO, UiTheme.RADIUS, 7, 14, 7, 14)
            );
        }
    }

    private List<Evento> eventosFiltrados() {
        if ("TODOS".equals(filtroActual)) {
            return model.eventos();
        }
        return model.eventos().stream()
                .filter(ev -> ev.nombreTipoEvento() != null && ev.nombreTipoEvento().equalsIgnoreCase(filtroActual))
                .collect(Collectors.toList());
    }

    private List<Evento> eventosEnFecha(LocalDate fecha) {
        return eventosFiltrados().stream()
                .filter(e -> e.fecha() != null && e.fecha().equals(fecha))
                .collect(Collectors.toList());
    }

    private List<Evento> proximosEventos(int limite) {
        return eventosFiltrados().stream()
                .filter(e -> e.fecha() != null && !e.fecha().isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(Evento::fecha))
                .limit(limite)
                .collect(Collectors.toList());
    }

    private String tooltipEventos(List<Evento> eventos, boolean esFestivo, String descFestivo) {
        StringBuilder sb = new StringBuilder("<html><body style='padding: 5px; font-family: '" + UiTheme.FONT_FAMILY + "';'>");

        if (esFestivo) {
            sb.append("<b style='color:#fd7e14; font-size:12px;'>DÍA FESTIVO / INHÁBIL</b><br>");
            sb.append("<b>Descripción:</b> ").append(descFestivo != null ? descFestivo : "Asueto Oficial").append("<br>");
            if (!eventos.isEmpty()) sb.append("<hr style='border-top: 1px solid #dee2e6;'>");
        }

        for (Evento ev : eventos) {
            sb.append("<b style='color:#0d6efd; font-size:12px;'>").append(ev.nombreEvento()).append("</b><br>");
            sb.append("<b>Tipo:</b> ").append(ev.nombreTipoEvento()).append(" · ");
            sb.append("<b>Estado:</b> ").append(ev.nombreEstadoEvento()).append("<br>");
            sb.append("<b>Horario:</b> ").append(ev.hora()).append(" hrs<br>");
            sb.append("<b>Ubicación:</b> ").append(ev.nombreLugar()).append("<br>");

            if ("CANCELADO".equalsIgnoreCase(ev.nombreEstadoEvento()) && ev.motivoCancelacion() != null && !ev.motivoCancelacion().isBlank()) {
                sb.append("<span style='color:#dc3545;'><b>Motivo Cancelación:</b> ").append(ev.motivoCancelacion()).append("</span><br>");
            }
            sb.append("<hr style='border-top: 1px solid #dee2e6;'>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }

    private JPanel monthGrid(LocalDate date) {
        YearMonth yearMonth = YearMonth.of(date.getYear(), date.getMonth());
        int daysInMonth = yearMonth.lengthOfMonth();

        int dayOfWeekValue = yearMonth.atDay(1).getDayOfWeek().getValue();
        int firstDayOfWeek = (dayOfWeekValue == 7) ? 0 : dayOfWeekValue;

        JPanel grid = new JPanel(new GridLayout(0, 7, 3, 3));
        grid.setBackground(new Color(240, 242, 245));

        String[] headers = {"Dom", "Lun", "Mar", "Mie", "Jue", "Vie", "Sab"};
        for (String header : headers) {
            grid.add(headerCell(header));
        }

        for (int i = 0; i < firstDayOfWeek; i++) {
            JPanel blank = new JPanel();
            blank.setBackground(new Color(248, 249, 250));
            blank.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_NEUTRO));
            grid.add(blank);
        }

        LocalDate hoy = LocalDate.now();

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate cellDate = LocalDate.of(date.getYear(), date.getMonth(), day);

            boolean esHoy = cellDate.equals(hoy);

            boolean esFestivo = mapaFestivos.containsKey(cellDate) || (model != null && model.esDiaFestivo(cellDate));
            String descFestivo = mapaFestivos.getOrDefault(cellDate, model != null ? model.obtenerDescripcionFestivo(cellDate) : null);

            List<Evento> eventosDelDia = eventosEnFecha(cellDate);

            String textToolTip = (!eventosDelDia.isEmpty() || esFestivo)
                    ? tooltipEventos(eventosDelDia, esFestivo, descFestivo)
                    : null;

            JPanel cell = new JPanel(new BorderLayout());
            cell.setPreferredSize(new Dimension(95, 95));
            cell.setBackground(esFestivo ? COLOR_BG_FESTIVO : Color.WHITE);
            cell.setToolTipText(textToolTip);

            Color colorIndicadorIzquierdo = null;

            if (esFestivo) {
                colorIndicadorIzquierdo = COLOR_INHABIL_CANCELADO;
            } else if (!eventosDelDia.isEmpty()) {
                Evento principal = eventosDelDia.get(0);
                if ("CANCELADO".equalsIgnoreCase(principal.nombreEstadoEvento())) {
                    colorIndicadorIzquierdo = COLOR_INHABIL_CANCELADO;
                } else if ("INTERNO".equalsIgnoreCase(principal.nombreTipoEvento())) {
                    colorIndicadorIzquierdo = COLOR_INTERNO;
                } else {
                    colorIndicadorIzquierdo = COLOR_EXTERNO;
                }
            }

            if (esHoy) {
                cell.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_INTERNO, 2),
                        BorderFactory.createEmptyBorder(2, 2, 2, 2)));
            } else if (colorIndicadorIzquierdo != null) {
                cell.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 5, 0, 0, colorIndicadorIzquierdo),
                        BorderFactory.createLineBorder(COLOR_BORDE_NEUTRO, 1)));
            } else {
                cell.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_NEUTRO, 1));
            }

            JLabel number = new JLabel(String.valueOf(day));
            number.setFont(UiTheme.SMALL.deriveFont(Font.BOLD, 12f));
            number.setForeground(esHoy ? COLOR_INTERNO : new Color(73, 80, 87));
            number.setBorder(BorderFactory.createEmptyBorder(4, 6, 0, 0));
            cell.add(number, BorderLayout.NORTH);

            if (!eventosDelDia.isEmpty()) {
                Evento first = eventosDelDia.get(0);
                JTextArea areaTexto = new JTextArea(first.nombreEvento());
                areaTexto.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 10));
                areaTexto.setForeground(COLOR_TEXTO_OSCURO);
                areaTexto.setLineWrap(true);
                areaTexto.setWrapStyleWord(true);
                areaTexto.setEditable(false);
                areaTexto.setFocusable(false);
                areaTexto.setOpaque(false);
                areaTexto.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                areaTexto.setToolTipText(textToolTip);

                cell.add(areaTexto, BorderLayout.CENTER);

                JLabel marcador = new JLabel("●", SwingConstants.CENTER);
                marcador.setFont(new Font(UiTheme.FONT_FAMILY, Font.BOLD, 12));
                marcador.setForeground(colorIndicadorIzquierdo);
                marcador.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
                cell.add(marcador, BorderLayout.SOUTH);
            } else if (esFestivo) {
                JLabel lblFestivo = new JLabel("<html><i style='font-size:9px; color:#d97706;'>"
                        + (descFestivo != null ? descFestivo : "Día Inhábil") + "</i></html>");
                lblFestivo.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                cell.add(lblFestivo, BorderLayout.CENTER);
            }

            grid.add(cell);
        }

        return grid;
    }

    private JPanel headerCell(String text) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(new Color(248, 249, 250));
        cell.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_BORDE_NEUTRO));

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(UiTheme.BASE.deriveFont(Font.BOLD, 11f));
        label.setForeground(new Color(108, 117, 125));
        label.setPreferredSize(new Dimension(0, 30));
        cell.add(label, BorderLayout.CENTER);

        return cell;
    }

    private void updateCalendar(LocalDate newDate) {
        this.currentDate = newDate;
        btnMesAnio.setText(getMesAnioLabel(newDate));
        refrescar();
    }

    private String getMesAnioLabel(LocalDate date) {
        String mes = date.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES")).toUpperCase();
        return mes + " " + date.getYear();
    }
}