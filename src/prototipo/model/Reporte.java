package prototipo.model;

public record Reporte(
    int idReporte,
    String nombreReporte,
    String tipoReporte,
    String fechaGeneracion,
    String archivoPdf,
    String filtro,
    int idUsuario,
    String nombreUsuario
) {
    public Reporte(String nombreReporte, String tipoReporte, String archivoPdf, String filtro, int idUsuario) {
        this(0, nombreReporte, tipoReporte, null, archivoPdf, filtro, idUsuario, "");
    }
}