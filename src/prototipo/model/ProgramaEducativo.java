package prototipo.model;

import java.util.ArrayList;
import java.util.List;

public record ProgramaEducativo(
    int idPrograma,
    String nombre,
    String siglas

) {
    @Override
public String toString() {
    return nombre;
}
}