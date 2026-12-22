package prototipo.controller;

public enum Screen {
    DASHBOARD("Panel Principal"),
    EVENTOS("Eventos"),
    PROGRAMAS("Programas Educativos"),
    CALENDARIO("Calendario De Eventos"),
    REPORTES("Reportes"),
    NOTIFICACIONES("Notificaciones"),
    RESPALDO("Respaldo BD"),
    USUARIOS("Usuarios"),
    MANUAL_USUARIO("Manual de Usuario"),
    ACERCA_DE("Acerca de..."),
    SALIR("Cerrar Sesión");

    private final String label;

    Screen(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
