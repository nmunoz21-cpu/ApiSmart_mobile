package cl.apismart.mobile.vista;

import android.app.Activity;
import android.graphics.Color;
import android.widget.Button;
import android.widget.TextView;

import cl.apismart.mobile.R;
import cl.apismart.mobile.controlador.ControladorInclinacion;
import cl.apismart.mobile.modelo.Inclinacion;

import java.util.Locale;

public class VistaInclinacion
        implements ControladorInclinacion.Vista {

    private static final double TOLERANCIA_HORIZONTAL = 0.5;

    private final TextView txtLongitudinal;
    private final TextView txtLateral;
    private final TextView txtDireccionLongitudinal;
    private final TextView txtDireccionLateral;
    private final TextView txtEstadoInclinacion;

    // NUEVOS COMPONENTES

    private final Button btnGuardarInclinacion;
    private final TextView txtEstadoGuardado;

    // CONSTRUCTOR

    public VistaInclinacion(Activity activity) {

        txtLongitudinal =
                activity.findViewById(R.id.txtLongitudinal);

        txtLateral =
                activity.findViewById(R.id.txtLateral);

        txtDireccionLongitudinal =
                activity.findViewById(
                        R.id.txtDireccionLongitudinal);

        txtDireccionLateral =
                activity.findViewById(
                        R.id.txtDireccionLateral);

        txtEstadoInclinacion =
                activity.findViewById(
                        R.id.txtEstadoInclinacion);

        btnGuardarInclinacion =
                activity.findViewById(
                        R.id.btnGuardarInclinacion);

        txtEstadoGuardado =
                activity.findViewById(
                        R.id.txtEstadoGuardado);

        int padding = Math.round(
                14 * activity.getResources()
                        .getDisplayMetrics().density
        );

        txtEstadoInclinacion.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        habilitarGuardado(false);
    }

    // MOSTRAR MEDICIONES

    @Override
    public void mostrarInclinacion(
            Inclinacion inclinacion,
            boolean estable,
            String indicacion,
            boolean adecuada) {

        double longitudinal = inclinacion.getLongitudinal();
        double lateral = inclinacion.getLateral();

        txtLongitudinal.setText(
                formatearAngulo(longitudinal)
        );

        txtLateral.setText(
                formatearAngulo(lateral)
        );

        txtDireccionLongitudinal.setText(
                obtenerDireccionLongitudinal(longitudinal)
        );

        txtDireccionLateral.setText(
                obtenerDireccionLateral(lateral)
        );

        mostrarEvaluacion(
                estable,
                indicacion,
                adecuada
        );
    }

    // DIRECCION LONGITUDINAL

    private String obtenerDireccionLongitudinal(double angulo) {

        if (Math.abs(angulo) <= TOLERANCIA_HORIZONTAL) {

            return "Casi horizontal";

        } else if (angulo > 0) {

            return "Hacia la entrada";

        } else {

            return "Hacia atrás";
        }
    }

    // DIRECCION LATERAL

    private String obtenerDireccionLateral(double angulo) {

        if (Math.abs(angulo) <= TOLERANCIA_HORIZONTAL) {

            return "Casi horizontal";

        } else if (angulo > 0) {

            return "Hacia la derecha";

        } else {

            return "Hacia la izquierda";
        }
    }

    // MOSTRAR EVALUACION

    private void mostrarEvaluacion(
            boolean estable,
            String indicacion,
            boolean adecuada) {

        if (!estable) {

            txtEstadoInclinacion.setText(
                    "Esperando estabilidad\n" + indicacion
            );

            txtEstadoInclinacion.setTextColor(
                    Color.parseColor("#8A5D00")
            );

            txtEstadoInclinacion.setBackgroundColor(
                    Color.parseColor("#FFF2D2")
            );

        } else if (adecuada) {

            txtEstadoInclinacion.setText(
                    "Lectura estable\n" + indicacion
            );

            txtEstadoInclinacion.setTextColor(
                    Color.parseColor("#2E7D32")
            );

            txtEstadoInclinacion.setBackgroundColor(
                    Color.parseColor("#E2F3E4")
            );

        } else {

            txtEstadoInclinacion.setText(
                    "Lectura estable\n" + indicacion
            );

            txtEstadoInclinacion.setTextColor(
                    Color.parseColor("#8A5D00")
            );

            txtEstadoInclinacion.setBackgroundColor(
                    Color.parseColor("#FFF2D2")
            );
        }
    }

    // MOSTRAR MENSAJES GENERALES

    @Override
    public void mostrarMensaje(String mensaje) {

        txtEstadoInclinacion.setText(mensaje);

        txtEstadoInclinacion.setTextColor(
                Color.parseColor("#8A5D00")
        );

        txtEstadoInclinacion.setBackgroundColor(
                Color.parseColor("#FFF2D2")
        );

        txtLongitudinal.setText("--°");
        txtLateral.setText("--°");

        txtDireccionLongitudinal.setText("Sin medición");
        txtDireccionLateral.setText("Sin medición");
    }

    // NUEVO: HABILITAR BOTON GUARDAR

    @Override
    public void habilitarGuardado(boolean habilitado) {

        btnGuardarInclinacion.setEnabled(habilitado);

        btnGuardarInclinacion.setAlpha(
                habilitado ? 1.0f : 0.5f
        );
    }

    // NUEVO: MOSTRAR RESULTADO DEL ALMACENAMIENTO

    @Override
    public void mostrarGuardado(
            String mensaje,
            boolean exito) {

        txtEstadoGuardado.setText(mensaje);

        if (exito) {

            txtEstadoGuardado.setTextColor(
                    Color.parseColor("#2E7D32")
            );

        } else {

            txtEstadoGuardado.setTextColor(
                    Color.parseColor("#8A5D00")
            );
        }
    }

    // FORMATEAR ANGULOS

    private String formatearAngulo(double angulo) {

        if (Math.abs(angulo) < 0.05) {

            angulo = 0;
        }

        return String.format(
                new Locale("es", "CL"),
                "%+.1f°",
                angulo
        );
    }
}