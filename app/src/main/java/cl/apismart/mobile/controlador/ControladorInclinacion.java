package cl.apismart.mobile.controlador;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import cl.apismart.mobile.modelo.EvaluadorInclinacion;
import cl.apismart.mobile.modelo.Inclinacion;
import cl.apismart.mobile.sensores.SensorInclinacion;
import cl.apismart.mobile.datos.RepositorioInclinaciones;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ControladorInclinacion
        implements SensorInclinacion.Escucha {

    private final SensorInclinacion sensor;
    private final Vista vista;
    private final EvaluadorInclinacion evaluador;
    private final RepositorioInclinaciones repositorio;

    private final String colmenaId;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private Inclinacion ultimaInclinacion;

    private boolean activo = false;
    private boolean estable = false;
    private boolean guardando = false;
    private boolean cerrado = false;

    private long ultimaRecepcion = 0;

    // CONTRATO DE LA VISTA

    public interface Vista {

        void mostrarInclinacion(
                Inclinacion inclinacion,
                boolean estable,
                String indicacion,
                boolean adecuada
        );

        void mostrarMensaje(String mensaje);

        void habilitarGuardado(boolean habilitado);

        void mostrarGuardado(String mensaje, boolean exito);
    }

    // CONSTRUCTOR

    public ControladorInclinacion(
            Context context,
            Vista vista,
            RepositorioInclinaciones repositorio,
            String colmenaId) {

        this.vista = vista;
        this.repositorio = repositorio;
        this.colmenaId = colmenaId;

        this.evaluador = new EvaluadorInclinacion();

        this.sensor = new SensorInclinacion(
                context,
                this
        );
    }

    // INICIAR SENSOR

    public void iniciar() {

        if (activo || cerrado) {
            return;
        }

        activo = true;
        estable = false;
        ultimaInclinacion = null;

        vista.habilitarGuardado(false);

        vista.mostrarMensaje(
                "Coloca el teléfono sobre una superficie"
        );

        sensor.iniciar();
    }

    // DETENER SENSOR

    public void detener() {

        activo = false;
        estable = false;
        ultimaInclinacion = null;

        sensor.detener();

        vista.habilitarGuardado(false);
    }

    // RECIBIR MEDICIONES

    @Override
    public void alMedir(
            Inclinacion inclinacion,
            boolean estable) {

        if (!activo || cerrado) {
            return;
        }

        this.ultimaInclinacion = inclinacion;
        this.estable = estable;

        ultimaRecepcion = SystemClock.elapsedRealtime();

        boolean adecuada = false;
        String indicacion;

        if (estable) {

            adecuada = evaluador.esAdecuada(inclinacion);

            indicacion = evaluador.obtenerIndicacion(
                    inclinacion
            );

        } else {

            indicacion = "Mantén el teléfono inmóvil";
        }

        vista.mostrarInclinacion(
                inclinacion,
                estable,
                indicacion,
                adecuada
        );

        actualizarBoton();
    }

    // COMPROBAR SI PODEMOS GUARDAR

    private boolean puedeGuardar() {

        return activo
                && !cerrado
                && estable
                && !guardando
                && ultimaInclinacion != null
                && SystemClock.elapsedRealtime()
                - ultimaRecepcion <= 1000;
    }

    private void actualizarBoton() {

        vista.habilitarGuardado(puedeGuardar());
    }

    // GUARDAR INCLINACION EN EL SERVIDOR

    public void guardar() {

        if (!puedeGuardar()) {

            vista.mostrarGuardado(
                    "Espera una medición estable",
                    false
            );

            return;
        }

        final Inclinacion medicion = ultimaInclinacion;

        guardando = true;

        actualizarBoton();

        vista.mostrarGuardado(
                "Guardando medición...",
                false
        );

        executor.execute(() -> {

            try {

                repositorio.guardar(
                        colmenaId,
                        medicion
                );

                handler.post(() -> {

                    guardando = false;

                    if (!cerrado) {

                        vista.mostrarGuardado(
                                "Medición almacenada correctamente",
                                true
                        );

                        actualizarBoton();
                    }
                });

            } catch (IOException e) {

                handler.post(() -> {

                    guardando = false;

                    if (!cerrado) {

                        vista.mostrarGuardado(
                                "No se pudo confirmar el guardado. "
                                        + "Verifica el historial antes de repetir.",
                                false
                        );

                        actualizarBoton();
                    }
                });
            }
        });
    }

    // RECIBIR ERRORES DEL SENSOR

    @Override
    public void alError(String mensaje) {

        if (activo) {

            estable = false;
            ultimaInclinacion = null;

            vista.mostrarMensaje(mensaje);

            actualizarBoton();
        }
    }

    // LIBERAR RECURSOS

    public void cerrar() {

        detener();

        cerrado = true;

        executor.shutdown();
    }
}