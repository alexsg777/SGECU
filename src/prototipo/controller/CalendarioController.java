package prototipo.controller;

import java.util.Map;
import javax.swing.JOptionPane;
import prototipo.dao.DiaFestivoDAO;
import prototipo.model.SistemaModel;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.CalendarioView;

public class CalendarioController {

    private final CalendarioView view;
    private final SistemaModel model;
    private final DiaFestivoDAO diaFestivoDAO;

    public CalendarioController(CalendarioView view, SistemaModel model) {
        this.view = view;
        this.model = model;
        this.diaFestivoDAO = new DiaFestivoDAO();

        inicializarEventos();
        refrescarCalendario();
    }

    private void inicializarEventos() {
        if (view != null) {
            view.addNavegacionListener(e -> refrescarCalendario());
        }
    }

    public void refrescarCalendario() {
        if (view == null) {
            return;
        }

        int anioVisible = view.getAnioSeleccionado();

        TareasSegundoPlano.ejecutar(
                () -> {
                    if (model != null) {
                        model.recargarDatos();
                    }
                    return diaFestivoDAO.listarComoMapa(anioVisible);
                },
                festivos -> {
                    view.setDiasFestivos(festivos);
                    view.refrescar();
                },
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudo actualizar el calendario.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }
}
