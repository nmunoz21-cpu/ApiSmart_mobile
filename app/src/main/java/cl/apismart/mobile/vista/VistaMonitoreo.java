package cl.apismart.mobile.vista;

import android.app.Activity;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;

import cl.apismart.mobile.R;
import cl.apismart.mobile.modelo.Medicion;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class VistaMonitoreo {

    private final TextView txtTemperatura;
    private final TextView txtHumedad;
    private final TextView txtLuminosidad;
    private final TextView txtSonido;
    private final TextView txtEstado;
    private final TextView txtFecha;
    private final TextView txtHistorial;

    // GRAFICOS

    private final GraficoSensor graficoTemperatura;
    private final GraficoSensor graficoHumedad;
    private final GraficoSensor graficoLuminosidad;
    private final GraficoSensor graficoSonido;

    private final DateTimeFormatter formatoFecha =
            DateTimeFormatter
                    .ofPattern("dd/MM/yyyy HH:mm:ss")
                    .withZone(ZoneId.of("America/Santiago"));

    public VistaMonitoreo(Activity activity) {

        txtTemperatura =
                activity.findViewById(R.id.txtTemperatura);

        txtHumedad =
                activity.findViewById(R.id.txtHumedad);

        txtLuminosidad =
                activity.findViewById(R.id.txtLuminosidad);

        txtSonido =
                activity.findViewById(R.id.txtSonido);

        txtEstado =
                activity.findViewById(R.id.txtEstado);

        txtFecha =
                activity.findViewById(R.id.txtFecha);

        txtHistorial =
                activity.findViewById(R.id.txtHistorial);

        LinearLayout contenedor =
                activity.findViewById(R.id.contenedorGraficos);

        // CREAR GRAFICOS

        graficoTemperatura = new GraficoSensor(
                activity,
                "Temperatura (°C)",
                Color.parseColor("#AA522D"),
                Medicion::getTemperatura
        );

        graficoHumedad = new GraficoSensor(
                activity,
                "Humedad (%)",
                Color.parseColor("#24759B"),
                Medicion::getHumedad
        );

        graficoLuminosidad = new GraficoSensor(
                activity,
                "Luminosidad (lux)",
                Color.parseColor("#A27C15"),
                Medicion::getLuminosidad
        );

        graficoSonido = new GraficoSensor(
                activity,
                "Sonido RMS",
                Color.parseColor("#79539E"),
                Medicion::getSonidoRms
        );

        agregarGrafico(contenedor, graficoTemperatura);
        agregarGrafico(contenedor, graficoHumedad);
        agregarGrafico(contenedor, graficoLuminosidad);
        agregarGrafico(contenedor, graficoSonido);
    }

    // AGREGAR GRAFICO A LA INTERFAZ

    private void agregarGrafico(
            LinearLayout contenedor,
            GraficoSensor grafico) {

        float densidad = contenedor.getResources()
                .getDisplayMetrics().density;

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        Math.round(220 * densidad)
                );

        parametros.bottomMargin =
                Math.round(12 * densidad);

        contenedor.addView(grafico, parametros);
    }

    // MOSTRAR ULTIMA MEDICION

    public void mostrarMedicion(Medicion medicion) {

        txtTemperatura.setText(
                formatearValor(medicion.getTemperatura(), " °C"));

        txtHumedad.setText(
                formatearValor(medicion.getHumedad(), " %"));

        txtLuminosidad.setText(
                formatearValor(medicion.getLuminosidad(), " lux"));

        txtSonido.setText(
                formatearValor(medicion.getSonidoRms(), ""));

        txtFecha.setText(
                formatoFecha.format(medicion.getFechaHora()));
    }

    // MOSTRAR HISTORIAL

    public void mostrarHistorial(List<Medicion> mediciones) {

        txtHistorial.setText(
                mediciones.size() + " registros"
        );

        graficoTemperatura.setMediciones(mediciones);
        graficoHumedad.setMediciones(mediciones);
        graficoLuminosidad.setMediciones(mediciones);
        graficoSonido.setMediciones(mediciones);
    }

    // MOSTRAR ESTADO DE CONEXION

    public void mostrarEstado(String mensaje, boolean conectado) {

        txtEstado.setText(mensaje);

        if (conectado) {

            txtEstado.setTextColor(
                    Color.parseColor("#2E7D32"));

        } else {

            txtEstado.setTextColor(
                    Color.parseColor("#B3261E"));
        }
    }

    // FORMATEAR VALORES

    private String formatearValor(Double valor, String unidad) {

        if (valor == null || !Double.isFinite(valor)) {

            return "--" + unidad;
        }

        return String.format(
                new Locale("es", "CL"),
                "%.2f",
                valor
        ) + unidad;
    }
}