package prototipo.controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import prototipo.dao.CatalogoDAO;
import prototipo.dao.EventoDAO;
import prototipo.dao.NotificacionDAO;
import prototipo.model.ComboItem;
import prototipo.model.Evento;
import prototipo.model.Grupo;
import prototipo.model.SistemaModel;
import prototipo.model.Usuario;
import prototipo.util.SesionUsuario;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.EventosView;
import prototipo.view.EventoDialog;
import prototipo.view.SuccessDialog;
import prototipo.view.WarningDialog;
import prototipo.view.ConfirmarEliminacionDialog;
import prototipo.view.EliminacionExitosaDialog;

public class EventoController {

    private static final String PREFIJO_CANCELACION = "Evento cancelado, motivo: ";
    private static final String ESTADO_CANCELADO = "CANCELADO";
    private static final String ESTADO_PROGRAMADO = "PROGRAMADO";
    private static final String CONVOCATORIA_GENERAL = "GENERAL";

    private final EventosView view;
    private final SistemaModel model;
    private final EventoDAO eventoDao;
    private final NotificacionDAO notificacionDao;
    private final CatalogoDAO catalogoDao;

    private String filtroActual = "TODOS";

    public EventoController(EventosView view, SistemaModel model) {
        this.view = view;
        this.model = model;
        this.eventoDao = new EventoDAO();
        this.notificacionDao = new NotificacionDAO();
        this.catalogoDao = new CatalogoDAO();

        inicializarDatos();
        inicializarEventos();
    }

    private void inicializarDatos() {
        recargarYFiltrar();
    }

    private void inicializarEventos() {
        view.getBtnNuevo().addActionListener(e -> crearNuevoEvento());
        view.getBtnEditar().addActionListener(e -> editarEventoSeleccionado());
        view.getBtnEliminar().addActionListener(e -> eliminarEventoSeleccionado());

        view.getBtnTodos().addActionListener(e -> aplicarFiltro("TODOS"));
        view.getBtnInternos().addActionListener(e -> aplicarFiltro("INTERNO"));
        view.getBtnExternos().addActionListener(e -> aplicarFiltro("EXTERNO"));

        // Escuchador de cambios en la barra de búsqueda
        view.getTxtBuscar().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { aplicarFiltro(filtroActual); }
            @Override
            public void removeUpdate(DocumentEvent e) { aplicarFiltro(filtroActual); }
            @Override
            public void changedUpdate(DocumentEvent e) { aplicarFiltro(filtroActual); }
        });

        view.getTabla().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarDetallesEventoSeleccionado();
            }
        });
    }

    private void crearNuevoEvento() {
        EventoDialog dialog = crearDialogoEvento(null);
        dialog.setVisible(true);

        Evento provisorio = dialog.getEvento();
        if (provisorio == null) {
            return;
        }

        Evento conLugar = resolverLugar(provisorio);
        if (conLugar == null) {
            JOptionPane.showMessageDialog(view, "Error: No se pudo registrar la ubicación del evento.");
            return;
        }

        Evento eventoValidado = aplicarReglasFechaYEstado(conLugar);
        int idGenerado = eventoDao.insertar(eventoValidado);

        if (idGenerado > 0) {
            List<String> gruposSeleccionados = dialog.obtenerGruposSeleccionados();
            procesarPostGuardado(idGenerado, eventoValidado, gruposSeleccionados, false, null, null);
            SuccessDialog.mostrar(view, "Evento guardado exitosamente");
            recargarYFiltrar();
        } else {
            JOptionPane.showMessageDialog(view, "Error: No se pudo registrar el evento en la base de datos.");
        }
    }

    private void editarEventoSeleccionado() {
        int filaView = view.getTabla().getSelectedRow();
        if (filaView == -1) {
            WarningDialog.mostrar(view, "Por favor, seleccione un evento de la lista para modificar");
            return;
        }

        int filaModelo = view.getTabla().convertRowIndexToModel(filaView);
        int idEvento = (int) view.getTabla().getModel().getValueAt(filaModelo, 0);

        Evento eventoAEditar = model.eventos().stream()
                .filter(e -> e.idEvento() == idEvento)
                .findFirst()
                .orElse(null);

        if (eventoAEditar == null) {
            JOptionPane.showMessageDialog(view, "Error: El evento seleccionado ya no se encuentra en memoria.");
            return;
        }

        String gruposParticipantesTexto = null;
        if (esConvocatoriaPorGrupos(eventoAEditar.nombreConvocatoria())) {
            List<String> gruposAsignados = eventoDao.obtenerGruposPorEvento(idEvento);
            if (!gruposAsignados.isEmpty()) {
                gruposParticipantesTexto = String.join(", ", gruposAsignados);
            }
        }

        Evento eventoConGrupos = new Evento(
                eventoAEditar.idEvento(), eventoAEditar.nombreEvento(), eventoAEditar.idTipoEvento(),
                eventoAEditar.nombreTipoEvento(), eventoAEditar.fecha(), eventoAEditar.hora(),
                eventoAEditar.idLugar(), eventoAEditar.nombreLugar(), eventoAEditar.descripcion(),
                eventoAEditar.idEstadoEvento(), eventoAEditar.nombreEstadoEvento(), eventoAEditar.idTipoConvocatoria(),
                eventoAEditar.nombreConvocatoria(), eventoAEditar.idMotivoCancelacion(), eventoAEditar.motivoCancelacion(),
                eventoAEditar.idUsuario(), eventoAEditar.nombreUsuario(), gruposParticipantesTexto
        );

        EventoDialog dialog = crearDialogoEvento(eventoConGrupos);
        dialog.setVisible(true);

        Evento editado = dialog.getEvento();
        if (editado == null) {
            return;
        }

        Evento conLugar = resolverLugar(editado);
        if (conLugar == null) {
            JOptionPane.showMessageDialog(view, "Error: No se pudo registrar la ubicación del evento.");
            return;
        }

        Evento eventoActualizado = aplicarReglasFechaYEstado(conLugar);

        if (eventoDao.actualizar(eventoActualizado)) {
            eventoDao.eliminarGruposDeEvento(eventoAEditar.idEvento());
            List<String> gruposSeleccionados = dialog.obtenerGruposSeleccionados();

            procesarPostGuardado(
                    eventoAEditar.idEvento(),
                    eventoActualizado,
                    gruposSeleccionados,
                    true,
                    eventoAEditar.nombreEstadoEvento(),
                    eventoAEditar.motivoCancelacion()
            );

            SuccessDialog.mostrar(view, "Evento guardado exitosamente");
            recargarYFiltrar();
        } else {
            JOptionPane.showMessageDialog(view, "Error: No se pudieron guardar las modificaciones en la base de datos.");
        }
    }

    /**
     * Prepara el diálogo con los catálogos cargados por el controlador,
     * evitando que la vista consulte la base de datos directamente.
     */
    private EventoDialog crearDialogoEvento(Evento base) {
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(view);
        Usuario usuarioSesion = SesionUsuario.getUsuario();
        int idUsuario = usuarioSesion != null ? usuarioSesion.idUsuario() : 1;
        String nombreUsuario = usuarioSesion != null ? usuarioSesion.nombreUsuario() : "Admin";

        List<String> lugares = catalogoDao.obtenerNombresLugares();
        List<ComboItem> tipos = catalogoDao.obtenerTiposEvento();
        List<ComboItem> estados = catalogoDao.obtenerEstadosEvento();
        List<ComboItem> convocatorias = catalogoDao.obtenerTiposConvocatoria();

        return new EventoDialog(parentFrame, base, model, lugares, tipos, estados,
                convocatorias, idUsuario, nombreUsuario);
    }

    /**
     * Resuelve el identificador del lugar (creándolo si es necesario) fuera de la vista.
     */
    private Evento resolverLugar(Evento evento) {
        if (evento == null) {
            return null;
        }

        int idLugar = catalogoDao.obtenerOCrearLugar(evento.nombreLugar());
        if (idLugar <= 0) {
            return null;
        }

        return new Evento(
                evento.idEvento(), evento.nombreEvento(), evento.idTipoEvento(),
                evento.nombreTipoEvento(), evento.fecha(), evento.hora(),
                idLugar, evento.nombreLugar(), evento.descripcion(),
                evento.idEstadoEvento(), evento.nombreEstadoEvento(),
                evento.idTipoConvocatoria(), evento.nombreConvocatoria(),
                evento.idMotivoCancelacion(), evento.motivoCancelacion(),
                evento.idUsuario(), evento.nombreUsuario(), evento.gruposParticipantes()
        );
    }

    private Evento aplicarReglasFechaYEstado(Evento base) {
        int idEstadoFinal = base.idEstadoEvento();
        String nombreEstadoFinal = base.nombreEstadoEvento();

        int idConvocatoriaFinal = base.idTipoConvocatoria();
        String nombreConvocatoriaFinal = base.nombreConvocatoria();

        String motivoNoParticipacion = base.motivoCancelacion();
        String tipoMotivo = "Otro";
        String descripcionOriginal = extraerDescripcionOriginal(base.descripcion(), motivoNoParticipacion);
        String descripcionFinal = descripcionOriginal;

        boolean eraCanceladoPorFecha = ESTADO_CANCELADO.equalsIgnoreCase(base.nombreEstadoEvento())
                && motivoNoParticipacion != null
                && (motivoNoParticipacion.startsWith("Inhábil") || motivoNoParticipacion.startsWith("Día Festivo"));

        try {
            LocalDate fechaEvento = base.fecha();
            DayOfWeek diaSemana = fechaEvento.getDayOfWeek();
            boolean esInhabil = false;

            if (diaSemana == DayOfWeek.SATURDAY) {
                esInhabil = true;
                tipoMotivo = "Inhábil";
                motivoNoParticipacion = "Inhábil: Sábado";
            } else if (diaSemana == DayOfWeek.SUNDAY) {
                esInhabil = true;
                tipoMotivo = "Inhábil";
                motivoNoParticipacion = "Inhábil: Domingo";
            }

            if (!esInhabil) {
                String descripcionFestivo = eventoDao.obtenerDescripcionFestivo(fechaEvento.toString());
                if (descripcionFestivo != null) {
                    esInhabil = true;
                    tipoMotivo = "Día Festivo";
                    motivoNoParticipacion = "Día Festivo: " + descripcionFestivo;
                }
            }

            if (esInhabil) {
                idEstadoFinal = obtenerIdEstadoSeguro(ESTADO_CANCELADO, 3);
                nombreEstadoFinal = ESTADO_CANCELADO;
                descripcionFinal = construirDescripcionCancelada(descripcionOriginal, motivoNoParticipacion);
            } else if (eraCanceladoPorFecha) {
                idEstadoFinal = obtenerIdEstadoSeguro(ESTADO_PROGRAMADO, 1);
                nombreEstadoFinal = ESTADO_PROGRAMADO;
                motivoNoParticipacion = null;
                descripcionFinal = descripcionOriginal;
            }
        } catch (Exception ex) {
            System.err.println("Error al procesar automatización de fechas: " + ex.getMessage());
        }

        Integer idMotivoCalculado = base.idMotivoCancelacion();
        if (ESTADO_CANCELADO.equalsIgnoreCase(nombreEstadoFinal) && motivoNoParticipacion != null && !motivoNoParticipacion.isBlank()) {
            idMotivoCalculado = eventoDao.obtenerOCrearMotivoCancelacion(tipoMotivo, motivoNoParticipacion);
        } else if (eraCanceladoPorFecha && !ESTADO_CANCELADO.equalsIgnoreCase(nombreEstadoFinal)) {
            idMotivoCalculado = null;
        }

        return new Evento(
                base.idEvento(), base.nombreEvento(), base.idTipoEvento(), base.nombreTipoEvento(),
                base.fecha(), base.hora(), base.idLugar(), base.nombreLugar(),
                descripcionFinal, idEstadoFinal, nombreEstadoFinal, idConvocatoriaFinal,
                nombreConvocatoriaFinal, idMotivoCalculado, motivoNoParticipacion,
                base.idUsuario(), base.nombreUsuario(), null
        );
    }

    private void procesarPostGuardado(int idEvento, Evento evento, List<String> grupos, boolean esEdicion, String estadoAnterior, String motivoAnterior) {
        if (esConvocatoriaPorGrupos(evento.nombreConvocatoria()) && grupos != null) {
            guardarGruposAsociados(idEvento, grupos);
        }

        boolean estaCancelado = ESTADO_CANCELADO.equalsIgnoreCase(evento.nombreEstadoEvento());
        boolean requiereNotificacion;

        if (esEdicion) {
            boolean eraCancelado = ESTADO_CANCELADO.equalsIgnoreCase(estadoAnterior);

            boolean cambioAEstadoCancelado = estaCancelado && !eraCancelado;

            boolean cambioMotivoOCancion = estaCancelado && eraCancelado
                    && (evento.motivoCancelacion() != null && !evento.motivoCancelacion().equals(motivoAnterior));

            requiereNotificacion = cambioAEstadoCancelado || cambioMotivoOCancion;
        } else {
            requiereNotificacion = estaCancelado;
        }

        if (requiereNotificacion) {
            String tipoAccion = esEdicion ? "reprogramado/modificado " : "";
            String mensajeAlerta = String.format("Alerta del Sistema: El evento %s'%s' para la fecha %s se registró como CANCELADO debido a: %s",
                    tipoAccion, evento.nombreEvento(), evento.fecha(), evento.motivoCancelacion());

            notificacionDao.insertarAlertaAutomatica(mensajeAlerta, idEvento);
        }
    }

    private void eliminarEventoSeleccionado() {
        int filaView = view.getTabla().getSelectedRow();
        if (filaView == -1) {
            WarningDialog.mostrar(view, "Por favor, seleccione el evento que desea eliminar.");
            return;
        }

        int filaModelo = view.getTabla().convertRowIndexToModel(filaView);
        int idEvento = (int) view.getTabla().getModel().getValueAt(filaModelo, 0);
        String nombreEvento = (String) view.getTabla().getModel().getValueAt(filaModelo, 1);

        boolean confirmacion = ConfirmarEliminacionDialog.confirmar(
                view,
                "¿Está completamente seguro de eliminar el evento \"" + nombreEvento + "\"?<br>Esta acción no se puede deshacer."
        );

        if (confirmacion) {
            if (eventoDao.eliminar(idEvento)) {
                EliminacionExitosaDialog.mostrar(view, "Evento eliminado exitosamente");
                recargarYFiltrar();
            } else {
                JOptionPane.showMessageDialog(view, "Error: No se pudo eliminar el registro de la base de datos.");
            }
        }
    }

    private void guardarGruposAsociados(int idEvento, List<String> gruposSeleccionados) {
        if (gruposSeleccionados == null || gruposSeleccionados.isEmpty()) {
            return;
        }

        for (String nombreGrupo : gruposSeleccionados) {
            model.grupos().stream()
                    .filter(g -> g.nombre().equalsIgnoreCase(nombreGrupo.trim()))
                    .findFirst()
                    .ifPresent(grupoBD -> eventoDao.registrarGrupoEnEvento(idEvento, grupoBD.idGrupo()));
        }
    }

    private void mostrarDetallesEventoSeleccionado() {
        int filaView = view.getTabla().getSelectedRow();
        if (filaView < 0) {
            view.mostrarDetalleEvento(null);
            return;
        }

        int filaModelo = view.getTabla().convertRowIndexToModel(filaView);
        int idEvento = (int) view.getTabla().getModel().getValueAt(filaModelo, 0);

        model.eventos().stream()
                .filter(e -> e.idEvento() == idEvento)
                .findFirst()
                .ifPresentOrElse(
                        ev -> {
                            if (esConvocatoriaPorGrupos(ev.nombreConvocatoria())) {
                                List<String> gruposAsignados = eventoDao.obtenerGruposPorEvento(idEvento);
                                String textoGrupos = gruposAsignados.isEmpty()
                                        ? null
                                        : String.join(", ", gruposAsignados);

                                Evento eventoConGrupos = new Evento(
                                        ev.idEvento(), ev.nombreEvento(), ev.idTipoEvento(),
                                        ev.nombreTipoEvento(), ev.fecha(), ev.hora(),
                                        ev.idLugar(), ev.nombreLugar(), ev.descripcion(),
                                        ev.idEstadoEvento(), ev.nombreEstadoEvento(), ev.idTipoConvocatoria(),
                                        ev.nombreConvocatoria(), ev.idMotivoCancelacion(), ev.motivoCancelacion(),
                                        ev.idUsuario(), ev.nombreUsuario(), textoGrupos
                                );
                                view.mostrarDetalleEvento(eventoConGrupos);
                            } else {
                                view.mostrarDetalleEvento(ev);
                            }
                        },
                        () -> view.mostrarDetalleEvento(null)
                );
    }

    private void aplicarFiltro(String tipo) {
        this.filtroActual = tipo;

        view.getBtnTodos().setEnabled(!tipo.equals("TODOS"));
        view.getBtnInternos().setEnabled(!tipo.equals("INTERNO"));
        view.getBtnExternos().setEnabled(!tipo.equals("EXTERNO"));

        String textoBusqueda = view.getTxtBuscar().getText().trim().toLowerCase();

        List<Evento> filtrados = model.eventos().stream()
                .filter(e -> {
                    // Filtro por tipo de evento (Todos, Interno, Externo)
                    boolean coincideTipo = tipo.equals("TODOS") 
                            || (e.nombreTipoEvento() != null && e.nombreTipoEvento().equalsIgnoreCase(tipo));

                    // Filtro por texto digitado en el buscador
                    boolean coincideTexto = textoBusqueda.isEmpty() 
                            || (e.nombreEvento() != null && e.nombreEvento().toLowerCase().contains(textoBusqueda))
                            || (e.nombreLugar() != null && e.nombreLugar().toLowerCase().contains(textoBusqueda))
                            || (e.nombreTipoEvento() != null && e.nombreTipoEvento().toLowerCase().contains(textoBusqueda));

                    return coincideTipo && coincideTexto;
                })
                .collect(Collectors.toList());

        view.refrescarTablaFiltrada(filtrados);
        view.mostrarDetalleEvento(null);
    }

    private void recargarYFiltrar() {
        TareasSegundoPlano.ejecutar(
                () -> {
                    model.recargarDatos();
                    return Boolean.TRUE;
                },
                resultado -> aplicarFiltro(this.filtroActual),
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudieron actualizar los eventos.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }

    private boolean esConvocatoriaPorGrupos(String nombreConvocatoria) {
        if (nombreConvocatoria == null) {
            return false;
        }
        String normalizado = nombreConvocatoria.toUpperCase();
        return normalizado.contains("GRUPO") || normalizado.contains("POR_GRUPOS");
    }

    private String construirDescripcionCancelada(String descripcionOriginal, String motivo) {
        String etiqueta = "Evento cancelado por: " + motivo;
        if (descripcionOriginal == null || descripcionOriginal.isBlank()) {
            return etiqueta;
        }
        return etiqueta + " | " + descripcionOriginal;
    }

    private String extraerDescripcionOriginal(String descripcionActual, String motivoConocido) {
        if (descripcionActual == null) {
            return "";
        }
        if (motivoConocido != null && !motivoConocido.isBlank()) {
            String etiqueta = "Evento cancelado por: " + motivoConocido;
            String prefijo = etiqueta + " | ";
            if (descripcionActual.startsWith(prefijo)) {
                return descripcionActual.substring(prefijo.length());
            }
            if (descripcionActual.equals(etiqueta)) {
                return "";
            }
            String prefijoAnterior = motivoConocido + " | ";
            if (descripcionActual.startsWith(prefijoAnterior)) {
                return descripcionActual.substring(prefijoAnterior.length());
            }
            if (descripcionActual.equals(motivoConocido)) {
                return "";
            }
        }
        if (descripcionActual.startsWith(PREFIJO_CANCELACION)) {
            int saltoLinea = descripcionActual.indexOf('\n');
            return (saltoLinea >= 0) ? descripcionActual.substring(saltoLinea + 1) : "";
        }
        return descripcionActual;
    }

    private int obtenerIdEstadoSeguro(String nombreEstado, int fallback) {
        try {
            int id = eventoDao.obtenerIdEstadoPorNombre(nombreEstado);
            return (id > 0) ? id : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
