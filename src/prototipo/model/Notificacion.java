package prototipo.model;

import java.util.Objects;

public record Notificacion(
    int idNotificacion,
    String mensaje,
    String fechaGeneracion,
    boolean leida,
    int idEvento,
    String nombreEvento
) {

    public Notificacion {
        mensaje = Objects.requireNonNullElse(mensaje, "");
        fechaGeneracion = Objects.requireNonNullElse(fechaGeneracion, "");
        nombreEvento = Objects.requireNonNullElse(nombreEvento, "Evento no disponible");
    }

    public Notificacion(String mensaje, int idEvento, String nombreEvento) {
        this(0, mensaje, "", false, idEvento, nombreEvento);
    }

    public String estadoTexto() {
        return leida ? "Leída" : "No Leída";
    }
}
