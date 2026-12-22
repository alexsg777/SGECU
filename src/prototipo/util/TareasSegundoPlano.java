package prototipo.util;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 * Ejecuta trabajos pesados (acceso a base de datos, generación de PDF, etc.)
 * fuera del Event Dispatch Thread y publica el resultado en el EDT.
 *
 * <p>Es una capa muy delgada sobre {@link SwingWorker} para evitar repetir la
 * misma plantilla en cada controlador.</p>
 */
public final class TareasSegundoPlano {

    private TareasSegundoPlano() {
    }

    public static <T> void ejecutar(Callable<T> trabajo, Consumer<T> alTerminar,
                                    Consumer<Exception> alFallar) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                try {
                    alTerminar.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Exception causa = e.getCause() instanceof Exception
                            ? (Exception) e.getCause()
                            : new RuntimeException(e.getCause());
                    alFallar.accept(causa);
                }
            }
        }.execute();
    }
}
