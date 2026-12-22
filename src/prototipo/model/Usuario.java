package prototipo.model;

public record Usuario(
    int idUsuario,
    String nombreUsuario,
    String nombre,
    String apellidoPaterno,
    String apellidoMaterno,
    String correo,
    String preguntaSeguridad, // Texto ingresado por el usuario
    String respuestaSeguridad,
    String rol,
    boolean estado
) {}