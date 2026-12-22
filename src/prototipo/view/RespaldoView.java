package prototipo.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class RespaldoView extends BaseContentView {

    private JLabel lblNombreBaseDatos;
    private JLabel lblUltimoRespaldo;
    private JLabel lblRutaRespaldos;

    private JButton btnCrearRespaldo;
    private JButton btnRestaurarRespaldo;
    private JButton btnAbrirCarpeta;
    private JButton btnEliminarRespaldo;

    public RespaldoView() {
        super(
                "Respaldo de Base de Datos",
                "Administración de copias de seguridad del sistema"
        );

        JPanel informacion = UiFactory.section("Información del sistema");

        JPanel datos = new JPanel(new GridLayout(3, 2, 15, 10));
        datos.setOpaque(false);

        lblNombreBaseDatos = new JLabel("SGECU");
        datos.add(info("Base de datos", lblNombreBaseDatos));
        datos.add(info("Motor", new JLabel("MariaDB")));
        datos.add(info("Servidor", new JLabel("localhost")));
        datos.add(info("Puerto", new JLabel("3306")));

        lblUltimoRespaldo = new JLabel("Sin respaldos generados");
        lblRutaRespaldos = new JLabel("C:\\SGECU\\Respaldos");

        datos.add(info("Último respaldo", lblUltimoRespaldo));
        datos.add(info("Ruta de almacenamiento", lblRutaRespaldos));

        informacion.add(datos, BorderLayout.CENTER);
        body().add(informacion);

        UiFactory.addGap(body(), 16);

        JPanel acciones = UiFactory.section("Acciones de Resguardo");

        btnCrearRespaldo = UiFactory.primaryButton("Crear respaldo");
        btnRestaurarRespaldo = UiFactory.secondaryButton("Restaurar respaldo");
        btnAbrirCarpeta = UiFactory.secondaryButton("Abrir carpeta");
        btnEliminarRespaldo = UiFactory.dangerButton("Eliminar respaldo");

        acciones.add(
                UiFactory.buttonBar(
                        btnCrearRespaldo,
                        btnRestaurarRespaldo,
                        btnAbrirCarpeta,
                        btnEliminarRespaldo
                ),
                BorderLayout.CENTER
        );

        body().add(acciones);
        UiFactory.addGap(body(), 12);
    }

    private JPanel info(String titulo, JLabel lblValor) {
        JPanel card = UiFactory.card();

        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new GridLayout(2, 1, 0, 4));

        JLabel t = UiFactory.sectionTitle(titulo);

        lblValor.setFont(UiTheme.MEDIUM_BOLD);
        lblValor.setForeground(UiTheme.TEXT);

        contenido.add(t);
        contenido.add(lblValor);

        card.add(contenido, BorderLayout.CENTER);
        return card;
    }

    public void setNombreBaseDatos(String nombre) {
        if (lblNombreBaseDatos != null && nombre != null && !nombre.isBlank()) {
            lblNombreBaseDatos.setText(nombre);
        }
    }

    public void setUltimoRespaldo(String fechaOTexto) {
        if (lblUltimoRespaldo != null) {
            lblUltimoRespaldo.setText(fechaOTexto != null && !fechaOTexto.isBlank() ? fechaOTexto : "Sin respaldos generados");
        }
    }

    public void setRutaRespaldos(String ruta) {
        if (lblRutaRespaldos != null) {
            lblRutaRespaldos.setText(ruta != null && !ruta.isBlank() ? ruta : "N/A");
        }
    }

    public JLabel getLblUltimoRespaldo() { return lblUltimoRespaldo; }
    public JLabel getLblRutaRespaldos() { return lblRutaRespaldos; }
    public JButton getBtnCrearRespaldo() { return btnCrearRespaldo; }
    public JButton getBtnRestaurarRespaldo() { return btnRestaurarRespaldo; }
    public JButton getBtnAbrirCarpeta() { return btnAbrirCarpeta; }
    public JButton getBtnEliminarRespaldo() { return btnEliminarRespaldo; }
}