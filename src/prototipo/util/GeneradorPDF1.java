package prototipo.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;

public class GeneradorPDF1 {

    /**
     * Versión original: toma una instantánea de la tabla en el hilo llamador
     * y delega en la sobrecarga que no depende de componentes Swing.
     */
    public static boolean exportarTablaPDF(
            JTable tabla,
            String tituloReporte,
            String rutaArchivo,
            String usuarioGenera) {

        List<String> columnas = new ArrayList<>();
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            columnas.add(tabla.getColumnName(i));
        }

        List<List<Object>> filas = new ArrayList<>();
        for (int fila = 0; fila < tabla.getRowCount(); fila++) {
            List<Object> valores = new ArrayList<>();
            for (int col = 0; col < columnas.size(); col++) {
                valores.add(tabla.getValueAt(fila, col));
            }
            filas.add(valores);
        }

        return exportarTablaPDF(columnas, filas, tituloReporte, rutaArchivo, usuarioGenera);
    }

    /**
     * Genera el PDF a partir de datos plain, sin leer componentes Swing.
     * Permite ejecutar la escritura del archivo fuera del EDT.
     */
    public static boolean exportarTablaPDF(
            List<String> columnas,
            List<List<Object>> filas,
            String tituloReporte,
            String rutaArchivo,
            String usuarioGenera) {

        try {
            Document documento = new Document(
                    PageSize.A4.rotate(),
                    30, 30, 110, 40);

            PdfWriter writer = PdfWriter.getInstance(
                    documento,
                    new FileOutputStream(rutaArchivo));

            writer.setPageEvent(new EncabezadoYPiePagina(usuarioGenera));

            documento.open();

            BaseColor verdeUarm = new BaseColor(46, 125, 50);
            BaseColor grisTexto = new BaseColor(51, 51, 51);
            BaseColor fondoFilaClara = BaseColor.WHITE;
            BaseColor fondoFilaAlterna = new BaseColor(245, 247, 245);

            Font tituloReporteFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, grisTexto);
            Font fuenteNormal = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, new BaseColor(100, 100, 100));
            Font fuenteEncabezado = new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, BaseColor.WHITE);
            Font fuenteCelda = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, grisTexto);

            Paragraph subtitulo = new Paragraph(tituloReporte, tituloReporteFont);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            subtitulo.setSpacingBefore(5);
            subtitulo.setSpacingAfter(4);
            documento.add(subtitulo);

            String fecha = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));

            Paragraph datos = new Paragraph();
            datos.add(new Phrase("Generado por: " + usuarioGenera + "    |    Fecha de emisión: " + fecha, fuenteNormal));
            datos.setAlignment(Element.ALIGN_CENTER);
            datos.setSpacingAfter(10);
            documento.add(datos);

            int numColumnas = columnas.size();
            PdfPTable tablaPDF = new PdfPTable(numColumnas);
            tablaPDF.setWidthPercentage(100);

            if (numColumnas == 7) {
                float[] anchos = {4f, 12f, 24f, 26f, 8f, 18f, 12f};
                tablaPDF.setWidths(anchos);
            }

            tablaPDF.setHeaderRows(1);

            for (int i = 0; i < numColumnas; i++) {
                PdfPCell encabezado = new PdfPCell(
                        new Phrase(columnas.get(i), fuenteEncabezado));
                encabezado.setBackgroundColor(verdeUarm);
                encabezado.setHorizontalAlignment(Element.ALIGN_CENTER);
                encabezado.setVerticalAlignment(Element.ALIGN_MIDDLE);
                encabezado.setPadding(6);
                tablaPDF.addCell(encabezado);
            }

            for (int fila = 0; fila < filas.size(); fila++) {
                BaseColor colorFondo = (fila % 2 == 0) ? fondoFilaClara : fondoFilaAlterna;
                List<Object> valoresFila = filas.get(fila);

                for (int col = 0; col < numColumnas; col++) {
                    Object valor = col < valoresFila.size() ? valoresFila.get(col) : null;

                    PdfPCell celda = new PdfPCell(
                            new Phrase(
                                    valor == null ? "" : valor.toString(),
                                    fuenteCelda));

                    celda.setPadding(5);
                    celda.setBackgroundColor(colorFondo);
                    celda.setVerticalAlignment(Element.ALIGN_MIDDLE);

                    if (col == 0 || col == 1 || col == 4 || col == 6) {
                        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                    } else {
                        celda.setHorizontalAlignment(Element.ALIGN_LEFT);
                    }

                    tablaPDF.addCell(celda);
                }
            }

            documento.add(tablaPDF);

            Paragraph total = new Paragraph(
                    "\nTotal de eventos incluidos: " + filas.size(),
                    new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, grisTexto));
            total.setAlignment(Element.ALIGN_RIGHT);
            documento.add(total);

            documento.close();
            return true;

        } catch (Exception e) {
            System.out.println("Error al generar PDF: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    static class EncabezadoYPiePagina extends PdfPageEventHelper {
        private final String usuario;
        private Image imagenMembrete;

        public EncabezadoYPiePagina(String usuario) {
            this.usuario = usuario;
            try {
                java.net.URL imageUrl = GeneradorPDF1.class.getResource("/prototipo/view/membrete.png.pdf");
                if (imageUrl != null) {
                    imagenMembrete = Image.getInstance(imageUrl);
                } else {
                    imagenMembrete = Image.getInstance(GeneradorPDF1.class.getResource("membrete.png"));
                }
            } catch (Exception e) {
                System.out.println("No se pudo cargar la imagen del membrete: " + e.getMessage());
            }
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            try {
                Rectangle pageSize = document.getPageSize();

                if (imagenMembrete != null) {
                    imagenMembrete.scaleToFit(pageSize.getWidth() - 60, 85);
                    imagenMembrete.setAbsolutePosition(30, pageSize.getHeight() - 90);
                    writer.getDirectContent().addImage(imagenMembrete);
                }

                Font fuentePie = new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, new BaseColor(120, 120, 120));

                PdfPTable pie = new PdfPTable(2);
                pie.setWidths(new int[]{70, 30});
                pie.setTotalWidth(pageSize.getWidth() - 60);

                PdfPCell izquierda = new PdfPCell(
                        new Phrase("© UARM - Sistema de Gestión de Eventos    |    Usuario: " + usuario, fuentePie));
                izquierda.setBorder(Rectangle.TOP);
                izquierda.setBorderColor(new BaseColor(210, 210, 210));
                izquierda.setHorizontalAlignment(Element.ALIGN_LEFT);
                izquierda.setPaddingTop(5);

                PdfPCell derecha = new PdfPCell(
                        new Phrase("Página " + writer.getPageNumber(), fuentePie));
                derecha.setBorder(Rectangle.TOP);
                derecha.setBorderColor(new BaseColor(210, 210, 210));
                derecha.setHorizontalAlignment(Element.ALIGN_RIGHT);
                derecha.setPaddingTop(5);

                pie.addCell(izquierda);
                pie.addCell(derecha);

                pie.writeSelectedRows(
                        0, -1,
                        30, 30,
                        writer.getDirectContent());

            } catch (Exception e) {
                System.out.println("Error en encabezado/pie de página: " + e.getMessage());
            }
        }
    }
}