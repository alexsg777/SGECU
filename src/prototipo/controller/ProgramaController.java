package prototipo.controller;

import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import prototipo.dao.GrupoDAO;
import prototipo.dao.ProgramaEducativoDAO;
import prototipo.model.Grupo;
import prototipo.model.ProgramaEducativo;
import prototipo.model.SistemaModel;
import prototipo.util.TareasSegundoPlano;
import prototipo.view.ProgramasView;

public class ProgramaController {

    private final ProgramasView view;
    private final SistemaModel model;
    private final ProgramaEducativoDAO programaDao;
    private final GrupoDAO grupoDao;

    private int idProgramaSeleccionado = -1;
    private int idGrupoSeleccionado = -1;

    private final Set<Integer> idsGruposSeleccionados = new HashSet<>();
    private boolean cargandoDatosUI = false;

    public ProgramaController(ProgramasView view, SistemaModel model) {
        this.view = view;
        this.model = model;
        this.programaDao = new ProgramaEducativoDAO();
        this.grupoDao = new GrupoDAO();

        inicializarEventos();
    }

    private void inicializarEventos() {
        view.getBtnGuardarPrograma().addActionListener(e -> guardarPrograma());
        view.getBtnModificarPrograma().addActionListener(e -> modificarPrograma());
        view.getBtnEliminarPrograma().addActionListener(e -> eliminarPrograma());
        view.getBtnCancelarPrograma().addActionListener(e -> limpiarCamposPrograma());

        view.getBtnGuardarGrupo().addActionListener(e -> guardarGrupo());
        view.getBtnModificarGrupo().addActionListener(e -> modificarGrupo());
        view.getBtnEliminarGrupo().addActionListener(e -> eliminarGrupo());
        view.getBtnCancelarGrupo().addActionListener(e -> limpiarCamposGrupo());

        view.getCmbPrograma().addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED && !cargandoDatosUI) {
                sincronizarSeleccionComboGrupo();
            }
        });

        view.getTablaProgramas().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFilaPrograma();
            }
        });

        view.getTablaGrupos().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFilaGrupo();
            }
        });

        DocumentListener buscarProgListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarProgramas(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarProgramas(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarProgramas(); }
        };
        view.getTxtBuscarPrograma().getDocument().addDocumentListener(buscarProgListener);

        DocumentListener buscarGrupListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarGrupos(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarGrupos(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarGrupos(); }
        };
        view.getTxtBuscarGrupo().getDocument().addDocumentListener(buscarGrupListener);
    }

    private void seleccionarFilaGrupo() {
        int fila = view.getTablaGrupos().getSelectedRow();
        if (fila >= 0) {
            cargandoDatosUI = true;

            idGrupoSeleccionado = (int) view.getTablaGrupos().getModel().getValueAt(fila, 0);
            view.getTxtNombreGrupo().setText((String) view.getTablaGrupos().getModel().getValueAt(fila, 1));
            view.getTxtGeneracion().setText(view.getTablaGrupos().getModel().getValueAt(fila, 2).toString());

            String nombreProgramaTabla = (String) view.getTablaGrupos().getModel().getValueAt(fila, 3);

            idsGruposSeleccionados.clear();
            idsGruposSeleccionados.add(idGrupoSeleccionado);

            for (int i = 0; i < view.getCmbPrograma().getItemCount(); i++) {
                ProgramaEducativo item = view.getCmbPrograma().getItemAt(i);
                if (item.nombre().equals(nombreProgramaTabla)) {
                    view.getCmbPrograma().setSelectedIndex(i);
                    break;
                }
            }

            cargandoDatosUI = false;
            sincronizarSeleccionComboGrupo();
        }
    }

    private void sincronizarSeleccionComboGrupo() {
        ProgramaEducativo pe = (ProgramaEducativo) view.getCmbPrograma().getSelectedItem();
        if (pe == null) return;

        for (int i = 0; i < view.getCmbPrograma().getItemCount(); i++) {
            ProgramaEducativo item = view.getCmbPrograma().getItemAt(i);
            if (item.idPrograma() == pe.idPrograma()) {
                view.getCmbPrograma().setSelectedIndex(i);
                break;
            }
        }
    }

    private void limpiarCamposGrupo() {
        cargandoDatosUI = true;
        view.getTxtNombreGrupo().setText("");
        view.getTxtGeneracion().setText("");
        if (view.getCmbPrograma().getItemCount() > 0) {
            view.getCmbPrograma().setSelectedIndex(0);
        }
        idGrupoSeleccionado = -1;
        idsGruposSeleccionados.clear();
        view.getTablaGrupos().clearSelection();
        cargandoDatosUI = false;
    }

    private void guardarGrupo() {
        ProgramaEducativo pe = (ProgramaEducativo) view.getCmbPrograma().getSelectedItem();
        String nombre = view.getTxtNombreGrupo().getText().trim();
        String genStr = view.getTxtGeneracion().getText().trim();

        if (pe == null || nombre.isEmpty() || genStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Todos los campos de Grupo son obligatorios.");
            return;
        }

        try {
            int generacion = Integer.parseInt(genStr);
            Grupo nuevo = new Grupo(0, nombre, generacion, pe.idPrograma());

            int idGenerado = grupoDao.insertar(nuevo);
            if (idGenerado != -1) {
                idsGruposSeleccionados.add(idGenerado);
                JOptionPane.showMessageDialog(view, "Grupo académico guardado con éxito.");
                limpiarCamposGrupo();
                recargarTodo();
            } else {
                JOptionPane.showMessageDialog(view, "Error al guardar el grupo.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "La generación debe ser un año numérico válido (ej. 2024).");
        }
    }

    private void modificarGrupo() {
        if (idGrupoSeleccionado == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un grupo de la tabla para modificar.");
            return;
        }

        ProgramaEducativo pe = (ProgramaEducativo) view.getCmbPrograma().getSelectedItem();
        String nombre = view.getTxtNombreGrupo().getText().trim();
        String genStr = view.getTxtGeneracion().getText().trim();

        if (pe == null || nombre.isEmpty() || genStr.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Los campos no pueden estar vacíos.");
            return;
        }

        try {
            int generacion = Integer.parseInt(genStr);
            Grupo editado = new Grupo(idGrupoSeleccionado, nombre, generacion, pe.idPrograma());

            if (grupoDao.actualizar(editado)) {
                JOptionPane.showMessageDialog(view, "Grupo académico actualizado.");
                limpiarCamposGrupo();
                recargarTodo();
            } else {
                JOptionPane.showMessageDialog(view, "Error al actualizar.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(view, "La generación debe ser un año numérico válido.");
        }
    }

    private void eliminarGrupo() {
        if (idGrupoSeleccionado == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un grupo de la tabla para eliminar.");
            return;
        }

        int resp = JOptionPane.showConfirmDialog(view, "¿Seguro que desea eliminar este grupo?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            if (grupoDao.eliminar(idGrupoSeleccionado)) {
                idsGruposSeleccionados.remove(idGrupoSeleccionado);
                JOptionPane.showMessageDialog(view, "Grupo eliminado correctamente.");
                limpiarCamposGrupo();
                recargarTodo();
            } else {
                JOptionPane.showMessageDialog(view, "Error al eliminar el grupo.");
            }
        }
    }

    private void guardarPrograma() {
        String nombre = view.getTxtNombrePrograma().getText().trim();
        String siglas = view.getTxtSiglas().getText().trim();

        if (nombre.isEmpty() || siglas.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Todos los campos de Programa son obligatorios.");
            return;
        }

        ProgramaEducativo nuevo = new ProgramaEducativo(0, nombre, siglas);
        if (programaDao.insertar(nuevo)) {
            JOptionPane.showMessageDialog(view, "Programa educativo guardado con éxito.");
            limpiarCamposPrograma();
            recargarTodo();
        } else {
            JOptionPane.showMessageDialog(view, "Error al guardar el programa.");
        }
    }

    private void modificarPrograma() {
        if (idProgramaSeleccionado == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un programa de la tabla para modificar.");
            return;
        }

        String nombre = view.getTxtNombrePrograma().getText().trim();
        String siglas = view.getTxtSiglas().getText().trim();

        if (nombre.isEmpty() || siglas.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Los campos no pueden estar vacíos.");
            return;
        }

        ProgramaEducativo editado = new ProgramaEducativo(idProgramaSeleccionado, nombre, siglas);
        if (programaDao.actualizar(editado)) {
            JOptionPane.showMessageDialog(view, "Programa educativo actualizado.");
            limpiarCamposPrograma();
            recargarTodo();
        } else {
            JOptionPane.showMessageDialog(view, "Error al actualizar.");
        }
    }

    private void eliminarPrograma() {
        if (idProgramaSeleccionado == -1) {
            JOptionPane.showMessageDialog(view, "Seleccione un programa de la tabla para eliminar.");
            return;
        }

        int resp = JOptionPane.showConfirmDialog(view, "¿Seguro que desea eliminar este programa?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            if (programaDao.eliminar(idProgramaSeleccionado)) {
                JOptionPane.showMessageDialog(view, "Programa eliminado correctamente.");
                limpiarCamposPrograma();
                recargarTodo();
            } else {
                JOptionPane.showMessageDialog(view, "No se pudo eliminar (verifique si tiene grupos asignados).");
            }
        }
    }

    private void seleccionarFilaPrograma() {
        int fila = view.getTablaProgramas().getSelectedRow();
        if (fila >= 0) {
            idProgramaSeleccionado = (int) view.getTablaProgramas().getModel().getValueAt(fila, 0);
            view.getTxtNombrePrograma().setText((String) view.getTablaProgramas().getModel().getValueAt(fila, 1));
            view.getTxtSiglas().setText((String) view.getTablaProgramas().getModel().getValueAt(fila, 2));
        }
    }

    private void limpiarCamposPrograma() {
        view.getTxtNombrePrograma().setText("");
        view.getTxtSiglas().setText("");
        idProgramaSeleccionado = -1;
        view.getTablaProgramas().clearSelection();
    }

    private void filtrarProgramas() {
        String query = view.getTxtBuscarPrograma().getText().trim().toLowerCase();
        DefaultTableModel modelProg = (DefaultTableModel) view.getTablaProgramas().getModel();
        modelProg.setRowCount(0);

        boolean vacio = query.isEmpty() || query.equals("buscar programa educativo...");
        for (ProgramaEducativo p : model.programas()) {
            if (vacio || p.nombre().toLowerCase().contains(query) || p.siglas().toLowerCase().contains(query)) {
                modelProg.addRow(new Object[]{p.idPrograma(), p.nombre(), p.siglas()});
            }
        }
    }

    private void filtrarGrupos() {
        String query = view.getTxtBuscarGrupo().getText().trim().toLowerCase();
        DefaultTableModel modelGrup = (DefaultTableModel) view.getTablaGrupos().getModel();
        modelGrup.setRowCount(0);

        boolean vacio = query.isEmpty() || query.startsWith("buscar");
        for (Grupo g : model.grupos()) {
            ProgramaEducativo programa = model.programas().stream()
                    .filter(p -> p.idPrograma() == g.idPrograma())
                    .findFirst()
                    .orElse(null);

            String nombreProg = (programa != null) ? programa.nombre() : "no asignado";

            if (vacio || g.nombre().toLowerCase().contains(query)
                    || String.valueOf(g.generacion()).contains(query)
                    || nombreProg.toLowerCase().contains(query)) {
                modelGrup.addRow(new Object[]{
                    g.idGrupo(),
                    g.nombre(),
                    g.generacion(),
                    programa != null ? programa.nombre() : "No asignado"
                });
            }
        }
    }

    private record DatosProgramas(List<ProgramaEducativo> programas, List<Grupo> grupos) {
    }

    private void recargarTodo() {
        cargandoDatosUI = true;

        TareasSegundoPlano.ejecutar(
                () -> new DatosProgramas(programaDao.listar(), grupoDao.listar()),
                datos -> {
                    model.programas().clear();
                    model.programas().addAll(datos.programas());

                    model.grupos().clear();
                    model.grupos().addAll(datos.grupos());

                    view.getCmbPrograma().removeAllItems();
                    for (ProgramaEducativo pe : model.programas()) {
                        view.getCmbPrograma().addItem(pe);
                    }

                    filtrarProgramas();
                    filtrarGrupos();

                    cargandoDatosUI = false;
                    sincronizarSeleccionComboGrupo();
                },
                error -> {
                    cargandoDatosUI = false;
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            view,
                            "No se pudieron cargar programas y grupos.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }
}