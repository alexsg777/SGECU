package prototipo.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Evento(
        int idEvento,
        String nombreEvento,
        int idTipoEvento,
        String nombreTipoEvento,
        LocalDate fecha,
        LocalTime hora,
        int idLugar,
        String nombreLugar,
        String descripcion,
        int idEstadoEvento,
        String nombreEstadoEvento,
        int idTipoConvocatoria,
        String nombreConvocatoria,
        Integer idMotivoCancelacion,
        String motivoCancelacion,
        int idUsuario,
        String nombreUsuario,
        String gruposParticipantes
        ) {

    public Evento(
            String nombreEvento,
            int idTipoEvento,
            LocalDate fecha,
            LocalTime hora,
            int idLugar,
            String descripcion,
            int idEstadoEvento,
            int idTipoConvocatoria,
            Integer idMotivoCancelacion,
            int idUsuario
    ) {
        this(0, nombreEvento, idTipoEvento, null, fecha, hora, idLugar, null,
                descripcion, idEstadoEvento, null, idTipoConvocatoria, null,
                idMotivoCancelacion, null, idUsuario, null, null);
    }

    public Evento(int idEvento, String nombre, String tipo, String estado,
            LocalDate fecha, String horaStr, String lugar, String gruposParticipantes, String convocatoria) {
        this(
                idEvento,
                nombre,
                0,
                tipo,
                fecha,
                parsearHoraSegura(horaStr),
                0,
                lugar,
                "",
                0,
                estado,
                0,
                convocatoria,
                null,
                null,
                0,
                null,
                gruposParticipantes
        );
    }

    public Evento(int idEvento, String nombre, String tipo, String estado,
            LocalDate fecha, String horaStr, String lugar, int asistentes) {
        this(idEvento, nombre, tipo, estado, fecha, horaStr, lugar, null, null);
    }

    private static LocalTime parsearHoraSegura(String horaStr) {
        if (horaStr == null || horaStr.trim().isEmpty()) {
            return null;
        }
        try {
            if (horaStr.length() == 5) {
                horaStr += ":00";
            }
            return LocalTime.parse(horaStr);
        } catch (Exception e) {
            return null;
        }
    }
}