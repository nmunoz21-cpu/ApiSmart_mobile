package cl.apismart.mobile.controlador;

import android.os.Handler;
import android.os.Looper;

import cl.apismart.mobile.datos.RepositorioMediciones;
import cl.apismart.mobile.modelo.Medicion;
import cl.apismart.mobile.vista.VistaMonitoreo;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ControladorMonitoreo {

    private static final long INTERVALO = 2000;
    private static final long MAXIMO_SEGUNDOS = 15;
    private static final int LIMITE_MEDICIONES = 60;

    private final RepositorioMediciones repositorio;
    private final VistaMonitoreo vista;
    private final String colmenaId;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private boolean activo = false;
    private boolean cerrado = false;
    private int generacion = 0;

    private final Runnable tareaConsulta = this::consultar;

    public ControladorMonitoreo(
            RepositorioMediciones repositorio,
            VistaMonitoreo vista,
            String colmenaId) {

        this.repositorio = repositorio;
        this.vista = vista;
        this.colmenaId = colmenaId;
    }

    // INICIAR MONITOREO

    public void iniciar() {

        if (activo || cerrado) {
            return;
        }

        activo = true;
        generacion++;

        consultar();
    }

    // CONSULTAR SERVIDOR

    private void consultar() {

        if (!activo || cerrado) {
            return;
        }

        final int consultaActual = generacion;

        executor.execute(() -> {

            try {

                List<Medicion> mediciones =
                        repositorio.consultar(
                                colmenaId,
                                LIMITE_MEDICIONES
                        );

                handler.post(() -> {

                    if (activo && consultaActual == generacion) {

                        procesarMediciones(mediciones);

                        programarSiguienteConsulta();
                    }
                });

            } catch (IOException e) {

                handler.post(() -> {

                    if (activo && consultaActual == generacion) {

                        vista.mostrarEstado(
                                "Error de conexión con el servidor",
                                false
                        );

                        programarSiguienteConsulta();
                    }
                });
            }
        });
    }

    // PROCESAR MEDICIONES

    private void procesarMediciones(List<Medicion> mediciones) {

        // ACTUALIZAR LOS CUATRO GRAFICOS

        vista.mostrarHistorial(mediciones);

        if (mediciones.isEmpty()) {

            vista.mostrarEstado(
                    "Sin mediciones disponibles",
                    false
            );

            return;
        }

        // OBTENER LA MEDICION MAS RECIENTE

        Medicion ultima =
                mediciones.get(mediciones.size() - 1);

        vista.mostrarMedicion(ultima);

        // COMPROBAR ANTIGUEDAD DE LOS DATOS

        long antiguedad = Duration.between(
                ultima.getFechaHora(),
                Instant.now()
        ).getSeconds();

        if (antiguedad >= 0 && antiguedad <= MAXIMO_SEGUNDOS) {

            vista.mostrarEstado(
                    "Datos recientes",
                    true
            );

        } else if (antiguedad < 0) {

            vista.mostrarEstado(
                    "Verificar fecha y hora",
                    false
            );

        } else {

            vista.mostrarEstado(
                    "Datos desactualizados",
                    false
            );
        }
    }

    // PROGRAMAR SIGUIENTE CONSULTA

    private void programarSiguienteConsulta() {

        if (activo) {

            handler.postDelayed(
                    tareaConsulta,
                    INTERVALO
            );
        }
    }

    // DETENER MONITOREO

    public void detener() {

        activo = false;
        generacion++;

        handler.removeCallbacks(tareaConsulta);
    }

    // LIBERAR RECURSOS

    public void cerrar() {

        detener();

        cerrado = true;

        executor.shutdownNow();
    }
}