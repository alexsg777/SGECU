package prototipo.controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import prototipo.dao.NotificacionDAO;
import prototipo.model.Notificacion;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.NotificacionesView;

public class NotificacionController {

    private final NotificacionesView view;
    private final NotificacionDAO notificacionDao;

    private List<Notificacion> historialCompleto = new ArrayList<>();
    private List<Notificacion> notificacionesFiltradas = new ArrayList<>();

    public NotificacionController(NotificacionesView view) {
        this.view = view;
        this.notificacionDao = new NotificacionDAO();

        inicializarDatos();
        inicializarEventos();
    }

    private void inicializarDatos() {
        recargarHistorialDesdeBD();
    }

    private void inicializarEventos() {
        view.getBtnMarcarTodoLeido().addActionListener(e -> marcarAlertasComoLeidas());
        view.getBtnLimpiarHistorial().addActionListener(e -> vaciarHistorialAlertas());

        view.getCmbFiltroEstado().addActionListener(e -> filtrarNotificaciones());

        view.getTxtBuscarMensaje().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarNotificaciones(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarNotificaciones(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarNotificaciones(); }
        });

        view.getTablaNotificaciones().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarDetallesNotificacionSeleccionada();
            }
        });
    }

    private void marcarAlertasComoLeidas() {
        if (historialCompleto.isEmpty()) {
            return;
        }

        if (notificacionDao.marcarTodasComoLeidas()) {
            JOptionPane.showMessageDialog(view, "Todas las alertas se marcaron como leídas correctamente.");
            recargarHistorialDesdeBD();
        } else {
            JOptionPane.showMessageDialog(view, "Error: No se pudo actualizar el estado de las notificaciones.");
        }
    }

    private void vaciarHistorialAlertas() {
        if (historialCompleto.isEmpty()) {
            JOptionPane.showMessageDialog(view, "El historial ya se encuentra completamente vacío.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                view,
                "¿Está seguro de que desea eliminar permanentemente todo el historial de alertas?\nEsta acción vaciará la tabla.",
                "Confirmar Limpieza",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion == JOptionPane.YES_OPTION) {
            if (notificacionDao.limpiarHistorial()) {
                JOptionPane.showMessageDialog(view, "Historial de notificaciones eliminado.");
                recargarHistorialDesdeBD();
            } else {
                JOptionPane.showMessageDialog(view, "Error: No se pudieron borrar los registros de la base de datos.");
            }
        }
    }

    private void filtrarNotificaciones() {
        String textoBusqueda = view.getTxtBuscarMensaje().getText().trim().toLowerCase();
        Object estadoSeleccionado = view.getCmbFiltroEstado().getSelectedItem();
        String estadoCombo = (estadoSeleccionado != null) ? estadoSeleccionado.toString() : "Todas";

        DefaultTableModel modelTabla = view.getModeloTabla();
        modelTabla.setRowCount(0);
        notificacionesFiltradas.clear();

        boolean ignorarTexto = textoBusqueda.isEmpty() || textoBusqueda.startsWith("buscar");

        for (Notificacion n : historialCompleto) {
            boolean coincideEstado = estadoCombo.equals("Todas")
                    || (estadoCombo.equals("Leídas") && n.leida())
                    || (estadoCombo.equals("No Leídas") && !n.leida());

            String mensaje = (n.mensaje() != null) ? n.mensaje().toLowerCase() : "";
            String nombreEvento = (n.nombreEvento() != null) ? n.nombreEvento().toLowerCase() : "";

            boolean coincideTexto = ignorarTexto
                    || mensaje.contains(textoBusqueda)
                    || nombreEvento.contains(textoBusqueda);

            if (coincideEstado && coincideTexto) {
                notificacionesFiltradas.add(n);
                modelTabla.addRow(new Object[]{
                    n.mensaje(),
                    n.fechaGeneracion(),
                    n.leida() ? "Leída" : "No Leída",
                    n.nombreEvento()
                });
            }
        }
    }

    private void mostrarDetallesNotificacionSeleccionada() {
        int filaView = view.getTablaNotificaciones().getSelectedRow();
        if (filaView < 0) {
            return;
        }

        int filaModelo = view.getTablaNotificaciones().convertRowIndexToModel(filaView);
        if (filaModelo < 0 || filaModelo >= notificacionesFiltradas.size()) {
            return;
        }

        Notificacion notifSeleccionada = notificacionesFiltradas.get(filaModelo);

        if (notifSeleccionada != null && !notifSeleccionada.leida()) {
            if (notificacionDao.marcarComoLeida(notifSeleccionada.idNotificacion())) {
                recargarHistorialDesdeBD();
            }
        }
    }

    private void recargarHistorialDesdeBD() {
        TareasSegundoPlano.ejecutar(
                notificacionDao::listar,
                lista -> {
                    historialCompleto = lista != null ? lista : new ArrayList<>();
                    actualizarResumen();
                    filtrarNotificaciones();
                },
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudo cargar el historial de notificaciones.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }

    private void actualizarResumen() {
        long totalAlertas = historialCompleto.size();
        long noLeidas = historialCompleto.stream().filter(n -> !n.leida()).count();

        view.getLblTotalAlertas().setText(String.valueOf(totalAlertas));
        view.getLblNoLeidas().setText(String.valueOf(noLeidas));
    }
}