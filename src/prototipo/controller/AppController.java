package prototipo.controller;

import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import prototipo.dao.EventoDAO;
import prototipo.dao.NotificacionDAO;
import prototipo.dao.UsuarioDAO;
import prototipo.model.Evento;
import prototipo.model.Notificacion;
import prototipo.model.SistemaModel;
import prototipo.model.Usuario;
import prototipo.scheduler.RecordatorioScheduler;
import prototipo.util.SesionUsuario;
import prototipo.util.TareasSegundoPlano;
import javax.swing.ImageIcon;
import java.awt.Image;
import prototipo.view.*;

public class AppController {

    private static final int MAX_INTENTOS_LOGIN = 3;

    private final SistemaModel model;
    private LoginView loginView;
    private MainFrame mainFrame;
    private RecordatorioScheduler recordatorioScheduler;
    private int intentosFallidos;

    public AppController(SistemaModel model) {
        this.model = model;
    }

    public void start() {
        showLogin();
    }

    public void navigate(Screen screen) {

        // --- CONTROL DE ACCESO POR ROL ---
        if (!SesionUsuario.esAdmin()) {
            switch (screen) {
                case REPORTES, RESPALDO, USUARIOS -> {
                    JOptionPane.showMessageDialog(
                            mainFrame,
                            "Acceso restringido. Su rol de usuario no cuenta con permisos para esta sección.",
                            "Acceso Denegado",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return; // Bloquea el cambio de pantalla
                }
                default -> { }
            }
        }

        switch (screen) {

            case DASHBOARD -> mostrarDashboard();

            case EVENTOS -> {
                EventosView eventosView = new EventosView(model);
                new EventoController(eventosView, model);
                mainFrame.showView(screen, eventosView);
            }

            case PROGRAMAS -> {
                ProgramasView programasView = new ProgramasView(model);
                new ProgramaController(programasView, model);
                mainFrame.showView(screen, programasView);
            }

            case NOTIFICACIONES -> {
                NotificacionesView notifView = new NotificacionesView(model);
                new NotificacionController(notifView);
                mainFrame.showView(screen, notifView);
            }

            case CALENDARIO -> {
                CalendarioView calendarioView = new CalendarioView(model);
                CalendarioController calendarioController = new CalendarioController(calendarioView, model);

                mainFrame.showView(screen, calendarioView);
            }

            case REPORTES -> {
                ReportesView reportesView = new ReportesView();
                new ReporteController(reportesView);
                mainFrame.showView(screen, reportesView);
            }

            case RESPALDO -> {
                RespaldoView respaldoView = new RespaldoView();
                new RespaldoController(respaldoView);
                mainFrame.showView(screen, respaldoView);
            }

            case USUARIOS -> {
                ConfiguracionView configView = new ConfiguracionView();
                new UsuarioController(configView);
                mainFrame.showView(screen, configView);
            }

            case MANUAL_USUARIO -> {
                ManualUsuarioView manualView = new ManualUsuarioView();
                new ManualUsuarioController(manualView);
                mainFrame.showView(Screen.MANUAL_USUARIO, manualView);
            }

            case ACERCA_DE -> {
                AcercaDeView acercaDeView = new AcercaDeView();
                mainFrame.showView(Screen.ACERCA_DE, acercaDeView);
            }

            case SALIR -> {
                boolean confirmado = ConfirmarCierreSesionDialog.confirmar(
                        mainFrame,
                        "¿Desea cerrar la sesión actual y salir al menú de acceso?"
                );

                if (confirmado) {
                    if (recordatorioScheduler != null) {
                        recordatorioScheduler.detener();
                    }
                    SesionUsuario.cerrarSesion();
                    mainFrame.dispose();
                    showLogin();
                }
            }
        }
    }

    private record DatosDashboard(List<Evento> eventos, List<Notificacion> notificaciones) {
    }

    private void mostrarDashboard() {
        TareasSegundoPlano.ejecutar(
                () -> new DatosDashboard(new EventoDAO().listar(), new NotificacionDAO().listar()),
                datos -> {
                    model.eventos().clear();
                    model.eventos().addAll(datos.eventos());

                    model.notificaciones().clear();
                    model.notificaciones().addAll(datos.notificaciones());

                    DashboardView dashView = new DashboardView(model);
                    dashView.actualizarDashboard(model.eventos(), model.notificaciones());

                    dashView.getBtnAccesoNuevoEvento().addActionListener(e -> navigate(Screen.EVENTOS));
                    dashView.getBtnAccesoVerAlertas().addActionListener(e -> navigate(Screen.NOTIFICACIONES));

                    mainFrame.showView(Screen.DASHBOARD, dashView);
                },
                error -> {
                    error.printStackTrace();
                    JOptionPane.showMessageDialog(
                            mainFrame,
                            "No se pudieron cargar los datos del panel principal.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
        );
    }

    private void showLogin() {
        loginView = new LoginView();
        loginView.setIconImage(cargarIconoApp());
        loginView.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        loginView.onLogin(event -> {
            String usuario = loginView.getUserField().getText().trim();
            String password = new String(loginView.getPasswordField().getPassword());

            if (usuario.isEmpty() || password.isEmpty()) {
                WarningDialog.mostrar(loginView, "Por favor complete todos los campos.", "/prototipo/view/icon_alto.gif");
                return;
            }

            UsuarioDAO dao = new UsuarioDAO();
            Usuario usuarioBD = dao.iniciarSesion(usuario, password);

            if (usuarioBD != null) {
                intentosFallidos = 0;
                SesionUsuario.iniciarSesion(usuarioBD);
                openDashboard();
            } else {
                loginView.getPasswordField().setText("");
                loginView.getPasswordField().requestFocus();

                registrarIntentoFallido();
            }
        });

        // Evento para la recuperación de contraseña
        loginView.onForgotPassword(e -> {
            RecuperarPasswordView recuperarView = new RecuperarPasswordView(loginView);
            new RecuperarPasswordController(recuperarView);
            recuperarView.setVisible(true);
        });

        loginView.onExit(e -> salirAplicacion());
        loginView.onWindowClose(e -> salirAplicacion());

        maximizarPorDefecto(loginView);
        loginView.setVisible(true);
    }

    private void registrarIntentoFallido() {
        intentosFallidos++;
        if (intentosFallidos >= MAX_INTENTOS_LOGIN) {
            JOptionPane.showMessageDialog(
                    loginView,
                    "Ha superado el número máximo de 3 intentos.\nEl sistema se cerrará por seguridad.",
                    "Acceso Bloqueado",
                    JOptionPane.ERROR_MESSAGE
            );
            salirAplicacion();
            return;
        }
        loginView.mostrarIntentoFallido(MAX_INTENTOS_LOGIN - intentosFallidos);
    }

    private void salirAplicacion() {
        if (recordatorioScheduler != null) {
            recordatorioScheduler.detener();
        }
        System.exit(0);
    }

    private void openDashboard() {
        loginView.dispose();

        Usuario usuarioSesion = SesionUsuario.getUsuario();
        mainFrame = new MainFrame(this, usuarioSesion, SesionUsuario.esAdmin());
        mainFrame.setIconImage(cargarIconoApp());
        mainFrame.onWindowClose(e -> navigate(Screen.SALIR));

        // Se le pasa 'model' para que sincronice la memoria al detectar cambios
        recordatorioScheduler = new RecordatorioScheduler(model);
        recordatorioScheduler.iniciar();

        maximizarPorDefecto(mainFrame);

        navigate(Screen.DASHBOARD);
        mainFrame.setVisible(true);
    }
    
    private Image cargarIconoApp() {
        return new ImageIcon(getClass().getResource("/prototipo/resources/icono_app.png")).getImage();
    }

    private void maximizarPorDefecto(JFrame frame) {
        frame.setSize(frame.getMinimumSize());
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
}