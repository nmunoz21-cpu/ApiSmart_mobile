package cl.apismart.mobile.sensores;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

import cl.apismart.mobile.modelo.Inclinacion;

import java.time.Instant;

public class SensorInclinacion implements SensorEventListener {

    private final SensorManager sensorManager;
    private final Sensor acelerometro;
    private final Escucha escucha;

    private static final float ALFA = 0.85f;

    private static final double TOLERANCIA_ANGULAR = 0.8;

    private static final long TIEMPO_ESTABLE = 1000000000L;

    private float x;
    private float y;
    private float z;

    private boolean primeraLectura = true;
    private boolean iniciado = false;

    private long estableDesde = -1;

    private double referenciaLongitudinal;
    private double referenciaLateral;

    // INTERFAZ DE COMUNICACION

    public interface Escucha {

        void alMedir(Inclinacion inclinacion, boolean estable);

        void alError(String mensaje);
    }

    // CONSTRUCTOR

    public SensorInclinacion(Context context, Escucha escucha) {

        this.escucha = escucha;

        sensorManager = (SensorManager)
                context.getSystemService(Context.SENSOR_SERVICE);

        acelerometro = sensorManager != null
                ? sensorManager.getDefaultSensor(
                Sensor.TYPE_ACCELEROMETER)
                : null;
    }

    // INICIAR SENSOR

    public void iniciar() {

        if (iniciado) {
            return;
        }

        if (acelerometro == null) {

            escucha.alError("Acelerómetro no disponible");
            return;
        }

        primeraLectura = true;
        estableDesde = -1;

        iniciado = sensorManager.registerListener(
                this,
                acelerometro,
                SensorManager.SENSOR_DELAY_UI
        );

        if (!iniciado) {
            escucha.alError("No se pudo iniciar el acelerómetro");
        }
    }

    // DETENER SENSOR

    public void detener() {

        if (sensorManager != null) {

            sensorManager.unregisterListener(this);
        }

        iniciado = false;
        estableDesde = -1;
    }

    // RECIBIR DATOS DEL ACELEROMETRO

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (!iniciado
                || event.sensor.getType()
                != Sensor.TYPE_ACCELEROMETER) {

            return;
        }

        float lecturaX = event.values[0];
        float lecturaY = event.values[1];
        float lecturaZ = event.values[2];

        // FILTRO PASA BAJOS

        if (primeraLectura) {

            x = lecturaX;
            y = lecturaY;
            z = lecturaZ;

            primeraLectura = false;

        } else {

            x = ALFA * x + (1 - ALFA) * lecturaX;
            y = ALFA * y + (1 - ALFA) * lecturaY;
            z = ALFA * z + (1 - ALFA) * lecturaZ;
        }

        // COMPROBAR POSICION DEL TELEFONO

        if (z <= 0) {

            estableDesde = -1;

            escucha.alError(
                    "Coloca el teléfono con la pantalla hacia arriba"
            );

            return;
        }

        // CALCULAR ANGULOS

        double longitudinal = Math.toDegrees(
                Math.atan2(-y, Math.sqrt(x * x + z * z))
        );

        double lateral = Math.toDegrees(
                Math.atan2(-x, Math.sqrt(y * y + z * z))
        );

        // COMPROBAR MOVIMIENTO

        double magnitud = Math.sqrt(
                lecturaX * lecturaX
                        + lecturaY * lecturaY
                        + lecturaZ * lecturaZ
        );

        double diferencia = Math.sqrt(
                Math.pow(lecturaX - x, 2)
                        + Math.pow(lecturaY - y, 2)
                        + Math.pow(lecturaZ - z, 2)
        );

        boolean sinMovimiento =
                Math.abs(magnitud - SensorManager.GRAVITY_EARTH)
                        < 0.8
                        && diferencia < 0.4;

        boolean estable = comprobarEstabilidad(
                longitudinal,
                lateral,
                sinMovimiento,
                event.timestamp
        );

        // CREAR OBJETO DEL MODELO

        Inclinacion inclinacion = new Inclinacion(
                longitudinal,
                lateral,
                Instant.now()
        );

        escucha.alMedir(inclinacion, estable);
    }

    // COMPROBAR ESTABILIDAD

    private boolean comprobarEstabilidad(
            double longitudinal,
            double lateral,
            boolean sinMovimiento,
            long tiempo) {

        if (!sinMovimiento) {

            estableDesde = -1;
            return false;
        }

        if (estableDesde == -1
                || Math.abs(longitudinal - referenciaLongitudinal)
                > TOLERANCIA_ANGULAR
                || Math.abs(lateral - referenciaLateral)
                > TOLERANCIA_ANGULAR) {

            estableDesde = tiempo;

            referenciaLongitudinal = longitudinal;
            referenciaLateral = lateral;

            return false;
        }

        return tiempo - estableDesde >= TIEMPO_ESTABLE;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

        // No necesitamos procesar este evento por ahora.
    }
}