package prototipo.scheduler;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import prototipo.dao.EventoDAO;
import prototipo.dao.NotificacionDAO;
import prototipo.model.Evento;
import prototipo.model.SistemaModel;

public class RecordatorioScheduler {

    private final ScheduledExecutorService scheduler;
    private final EventoDAO eventoDao;
    private final NotificacionDAO notificacionDao;
    private final SistemaModel model;

    public RecordatorioScheduler(SistemaModel model) {
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.eventoDao = new EventoDAO();
        this.notificacionDao = new NotificacionDAO();
        this.model = model;
    }

    public void iniciar() {
        // Ejecuta cada 10 segundos para pruebas (luego lo cambias a 1 HOUR)
        scheduler.scheduleAtFixedRate(this::verificarYNotificarProximos, 0, 10, TimeUnit.SECONDS);
    }

    public void verificarYNotificarProximos() {
        int[] plazosDias = {3, 1, 0}; // Incluimos '0' para probar eventos de HOY

        for (int dias : plazosDias) {
            List<Evento> eventosProximos = eventoDao.listarEventosAEnDias(dias);

            for (Evento evento : eventosProximos) {
                String marcaMensaje = "Faltan " + dias + " día(s)";

                if (!notificacionDao.existeAlertaParaEventoYMensaje(evento.idEvento(), marcaMensaje)) {
                    String mensaje = String.format(
                            "Recordatorio: El evento '%s' está próximo a realizarse (%s). Fecha del evento: %s.",
                            evento.nombreEvento(),
                            marcaMensaje,
                            evento.fecha()
                    );

                    boolean insertado = notificacionDao.insertarAlertaAutomatica(mensaje, evento.idEvento());

                    if (insertado) {
                        System.out.println("[ALERTA GENERADA EXITOSAMENTE DE FORMA AUTOMÁTICA]");

                        // Refresca la memoria en el hilo principal de la interfaz gráfica Swing
                        SwingUtilities.invokeLater(() -> {
                            if (model != null) {
                                model.notificaciones().clear();
                                model.notificaciones().addAll(notificacionDao.listar());
                            }
                        });
                    }
                }
            }
        }
    }

    public void detener() {
        if (!scheduler.isShutdown()) {
            scheduler.shutdown();
        }
    }
}
