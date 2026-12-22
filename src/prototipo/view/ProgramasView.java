package prototipo.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.DefaultListCellRenderer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import prototipo.model.Grupo;
import prototipo.model.ProgramaEducativo;
import prototipo.model.SistemaModel;

public class ProgramasView extends BaseContentView {

    private JTextField txtNombrePrograma;
    private JTextField txtSiglas;

    private JComboBox<ProgramaEducativo> cmbPrograma;
    private JTextField txtNombreGrupo;
    private JTextField txtGeneracion;

    private JTextField txtBuscarPrograma;
    private JTextField txtBuscarGrupo;

    private JTable tablaProgramas;
    private DefaultTableModel modeloTablaProgramas;
    private JTable tablaGrupos;
    private DefaultTableModel modeloTablaGrupos;

    private JButton btnGuardarPrograma;
    private JButton btnModificarPrograma;
    private JButton btnEliminarPrograma;
    private JButton btnCancelarPrograma;

    private JButton btnGuardarGrupo;
    private JButton btnModificarGrupo;
    private JButton btnEliminarGrupo;
    private JButton btnCancelarGrupo;

    public ProgramasView(SistemaModel model) {

        super(
                "Gestión de Programas Académicos",
                "Administración de programas educativos y grupos académicos"
        );

        JPanel panelPrograma = UiFactory.section("Registrar Programa Educativo");

        txtNombrePrograma = UiFactory.textField("");
        txtSiglas = UiFactory.textField("");

        JPanel formPrograma = new JPanel(new GridLayout(2, 1, 0, 10));
        formPrograma.setOpaque(false);

        formPrograma.add(
                UiFactory.fieldBlock(
                        "Nombre del Programa",
                        txtNombrePrograma
                )
        );

        formPrograma.add(
                UiFactory.fieldBlock(
                        "Siglas",
                        txtSiglas
                )
        );

        panelPrograma.add(formPrograma, BorderLayout.CENTER);

        btnGuardarPrograma = UiFactory.primaryButton("Guardar");
        btnModificarPrograma = UiFactory.secondaryButton("Modificar");
        btnEliminarPrograma = UiFactory.dangerButton("Eliminar");
        btnCancelarPrograma = UiFactory.secondaryButton("Cancelar");

        panelPrograma.add(
                UiFactory.buttonBar(
                        btnGuardarPrograma,
                        btnModificarPrograma,
                        btnCancelarPrograma,
                        btnEliminarPrograma
                ),
                BorderLayout.SOUTH
        );

        JPanel panelGrupo = UiFactory.section("Registrar Grupo Académico");

        cmbPrograma = (JComboBox) UiFactory.combo();

        cmbPrograma.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ProgramaEducativo) {
                    ProgramaEducativo pe = (ProgramaEducativo) value;
                    label.setText(pe.nombre() + " (" + pe.siglas() + ")");
                }
                return label;
            }
        });

        if (model != null && model.programas() != null) {
            for (ProgramaEducativo programa : model.programas()) {
                cmbPrograma.addItem(programa);
            }
        }

        txtNombreGrupo = UiFactory.textField("");
        txtGeneracion = UiFactory.textField("");

        JPanel formGrupo = new JPanel(new GridLayout(3, 1, 0, 10));
        formGrupo.setOpaque(false);

        formGrupo.add(
                UiFactory.fieldBlock(
                        "Programa Educativo",
                        cmbPrograma
                )
        );

        formGrupo.add(
                UiFactory.fieldBlock(
                        "Nombre del Grupo",
                        txtNombreGrupo
                )
        );

        formGrupo.add(
                UiFactory.fieldBlock(
                        "Generación",
                        txtGeneracion
                )
        );

        panelGrupo.add(formGrupo, BorderLayout.CENTER);

        btnGuardarGrupo = UiFactory.primaryButton("Guardar");
        btnModificarGrupo = UiFactory.secondaryButton("Modificar");
        btnEliminarGrupo = UiFactory.dangerButton("Eliminar");
        btnCancelarGrupo = UiFactory.secondaryButton("Cancelar");

        panelGrupo.add(
                UiFactory.buttonBar(
                        btnGuardarGrupo,
                        btnModificarGrupo,
                        btnCancelarGrupo,
                        btnEliminarGrupo
                ),
                BorderLayout.SOUTH
        );

        body().add(
                UiFactory.twoColumns(
                        panelPrograma,
                        panelGrupo,
                        0.50
                )
        );

        UiFactory.addGap(body(), 16);

        JPanel listaProgramas = UiFactory.section("Programas Registrados");

        String[] colsProgramas = {"ID", "Programa", "Siglas"};
        modeloTablaProgramas = new DefaultTableModel(colsProgramas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (model != null && model.programas() != null) {
            for (ProgramaEducativo programa : model.programas()) {
                modeloTablaProgramas.addRow(new Object[]{
                    programa.idPrograma(),
                    programa.nombre(),
                    programa.siglas()
                });
            }
        }

        tablaProgramas = new JTable(modeloTablaProgramas);
        UiFactory.estilarTabla(tablaProgramas);

        txtBuscarPrograma = UiFactory.textField("");

        JPanel contenidoProgramas = new JPanel(new BorderLayout(0, 8));
        contenidoProgramas.setOpaque(false);

        contenidoProgramas.add(
                UiFactory.fieldBlock("Buscar programa educativo...", txtBuscarPrograma),
                BorderLayout.NORTH
        );

        contenidoProgramas.add(
                UiFactory.scroll(tablaProgramas),
                BorderLayout.CENTER
        );

        listaProgramas.add(
                contenidoProgramas,
                BorderLayout.CENTER
        );

        JPanel listaGrupos = UiFactory.section("Grupos Registrados");

        String[] colsGrupos = {"ID", "Grupo", "Generación", "Programa"};
        modeloTablaGrupos = new DefaultTableModel(colsGrupos, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (model != null && model.grupos() != null) {
            for (Grupo grupo : model.grupos()) {
                ProgramaEducativo programa = model.programas() != null
                        ? model.programas().stream()
                                .filter(p -> p.idPrograma() == grupo.idPrograma())
                                .findFirst()
                                .orElse(null)
                        : null;

                modeloTablaGrupos.addRow(new Object[]{
                    grupo.idGrupo(),
                    grupo.nombre(),
                    grupo.generacion(),
                    programa != null ? programa.nombre() : "No asignado"
                });
            }
        }

        tablaGrupos = new JTable(modeloTablaGrupos);
        UiFactory.estilarTabla(tablaGrupos);

        txtBuscarGrupo = UiFactory.textField("");

        JPanel contenidoGrupos = new JPanel(new BorderLayout(0, 8));
        contenidoGrupos.setOpaque(false);

        contenidoGrupos.add(
                UiFactory.fieldBlock("Buscar grupo...", txtBuscarGrupo),
                BorderLayout.NORTH
        );

        contenidoGrupos.add(
                UiFactory.scroll(tablaGrupos),
                BorderLayout.CENTER
        );

        listaGrupos.add(
                contenidoGrupos,
                BorderLayout.CENTER
        );

        body().add(
                UiFactory.twoColumns(
                        listaProgramas,
                        listaGrupos,
                        0.50
                )
        );

        UiFactory.addGap(body(), 12);

        configurarEstilosTablaProgramas();
        configurarEstilosTablaGrupos();
    }

    private void configurarEstilosTablaProgramas() {
        tablaProgramas.setRowHeight(36);
        tablaProgramas.setShowVerticalLines(false);
        tablaProgramas.setGridColor(new Color(230, 235, 240));

        Color colorSeleccionFondo = new Color(225, 240, 255);
        Color colorSeleccionTexto = new Color(15, 23, 42);

        tablaProgramas.setSelectionBackground(colorSeleccionFondo);
        tablaProgramas.setSelectionForeground(colorSeleccionTexto);

        tablaProgramas.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablaProgramas.getColumnModel().getColumn(0).setMinWidth(55);
        tablaProgramas.getColumnModel().getColumn(1).setPreferredWidth(230);
        tablaProgramas.getColumnModel().getColumn(2).setPreferredWidth(70);

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    cell.setBackground(colorSeleccionFondo);
                    cell.setForeground(colorSeleccionTexto);
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                return cell;
            }
        };

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
                    cell.setBackground(colorSeleccionFondo);
                    cell.setForeground(colorSeleccionTexto);
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                return cell;
            }
        };

        tablaProgramas.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaProgramas.getColumnModel().getColumn(1).setCellRenderer(defaultRenderer);
        tablaProgramas.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        tablaProgramas.getColumnModel().removeColumn(tablaProgramas.getColumnModel().getColumn(0));
    }

    private void configurarEstilosTablaGrupos() {
        tablaGrupos.setRowHeight(36);
        tablaGrupos.setShowVerticalLines(false);
        tablaGrupos.setGridColor(new Color(230, 235, 240));

        Color colorSeleccionFondo = new Color(225, 240, 255);
        Color colorSeleccionTexto = new Color(15, 23, 42);

        tablaGrupos.setSelectionBackground(colorSeleccionFondo);
        tablaGrupos.setSelectionForeground(colorSeleccionTexto);

        tablaGrupos.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablaGrupos.getColumnModel().getColumn(1).setPreferredWidth(70);
        tablaGrupos.getColumnModel().getColumn(2).setPreferredWidth(85);
        tablaGrupos.getColumnModel().getColumn(3).setPreferredWidth(180);

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    cell.setBackground(colorSeleccionFondo);
                    cell.setForeground(colorSeleccionTexto);
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                return cell;
            }
        };

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                if (isSelected) {
                    cell.setBackground(colorSeleccionFondo);
                    cell.setForeground(colorSeleccionTexto);
                } else {
                    cell.setBackground(table.getBackground());
                    cell.setForeground(table.getForeground());
                }
                return cell;
            }
        };

        tablaGrupos.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tablaGrupos.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tablaGrupos.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tablaGrupos.getColumnModel().getColumn(3).setCellRenderer(defaultRenderer);

        tablaGrupos.getColumnModel().removeColumn(tablaGrupos.getColumnModel().getColumn(0));
    }

    public JTextField getTxtNombrePrograma() { return txtNombrePrograma; }
    public JTextField getTxtSiglas() { return txtSiglas; }
    public JComboBox<ProgramaEducativo> getCmbPrograma() { return cmbPrograma; }
    public JTextField getTxtNombreGrupo() { return txtNombreGrupo; }
    public JTextField getTxtGeneracion() { return txtGeneracion; }
    public JTextField getTxtBuscarPrograma() { return txtBuscarPrograma; }
    public JTextField getTxtBuscarGrupo() { return txtBuscarGrupo; }
    public JTable getTablaProgramas() { return tablaProgramas; }
    public DefaultTableModel getModeloTablaProgramas() { return modeloTablaProgramas; }
    public JTable getTablaGrupos() { return tablaGrupos; }
    public DefaultTableModel getModeloTablaGrupos() { return modeloTablaGrupos; }
    public JButton getBtnGuardarPrograma() { return btnGuardarPrograma; }
    public JButton getBtnModificarPrograma() { return btnModificarPrograma; }
    public JButton getBtnEliminarPrograma() { return btnEliminarPrograma; }
    public JButton getBtnCancelarPrograma() { return btnCancelarPrograma; }
    public JButton getBtnGuardarGrupo() { return btnGuardarGrupo; }
    public JButton getBtnModificarGrupo() { return btnModificarGrupo; }
    public JButton getBtnEliminarGrupo() { return btnEliminarGrupo; }
    public JButton getBtnCancelarGrupo() { return btnCancelarGrupo; }
}