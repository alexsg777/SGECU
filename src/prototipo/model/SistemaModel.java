package prototipo.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import prototipo.dao.DiaFestivoDAO;
import prototipo.dao.EventoDAO;
import prototipo.dao.GrupoDAO;
import prototipo.dao.NotificacionDAO;
import prototipo.dao.ProgramaEducativoDAO;

public class SistemaModel {

    private List<Evento> eventos;
    private List<ProgramaEducativo> programas;
    private List<Grupo> grupos;
    private List<Notificacion> notificaciones;

    private Map<LocalDate, String> diasFestivosMap;

    public SistemaModel() {
        this.diasFestivosMap = new HashMap<>();
        recargarDatos();
    }

    public void recargarDatos() {
        this.programas = new ProgramaEducativoDAO().listar();
        this.grupos = new GrupoDAO().listar();
        this.eventos = new EventoDAO().listar();
        this.notificaciones = new NotificacionDAO().listar();

        cargarDiasFestivos();
    }

    private void cargarDiasFestivos() {
        this.diasFestivosMap.clear();
        try {
            Map<LocalDate, String> festivosBD = new DiaFestivoDAO().listarComoMapa();
            if (festivosBD != null) {
                this.diasFestivosMap.putAll(festivosBD);
            }
        } catch (Exception e) {
            System.err.println("Aviso: No se pudo cargar la tabla de días festivos: " + e.getMessage());
        }
    }

    public List<Evento> eventos() {
        return eventos;
    }

    public List<ProgramaEducativo> programas() {
        return programas;
    }

    public List<Grupo> grupos() {
        return grupos;
    }

    public List<Notificacion> notificaciones() {
        return notificaciones;
    }

    public boolean esDiaFestivo(LocalDate fecha) {
        if (fecha == null || diasFestivosMap == null) {
            return false;
        }
        return diasFestivosMap.containsKey(fecha);
    }

    public String obtenerDescripcionFestivo(LocalDate fecha) {
        if (fecha == null || diasFestivosMap == null) {
            return null;
        }
        return diasFestivosMap.get(fecha);
    }

    public long eventosPorTipo(String tipo) {
        if (eventos == null || tipo == null) return 0;
        return eventos.stream()
                .filter(e -> e.nombreTipoEvento() != null && e.nombreTipoEvento().equalsIgnoreCase(tipo))
                .count();
    }
}