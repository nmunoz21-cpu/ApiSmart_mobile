package cl.apismart.mobile.datos;

import cl.apismart.mobile.modelo.Medicion;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RepositorioMedicionesHttp
        implements RepositorioMediciones {

    private final String urlServidor;

    public RepositorioMedicionesHttp(String urlServidor) {
        this.urlServidor = urlServidor.replaceAll("/+$", "");
    }

    @Override
    public List<Medicion> consultar(String colmenaId, int limite)
            throws IOException {

        if (limite < 1 || limite > 200) {
            throw new IllegalArgumentException("Limite invalido");
        }

        String direccion = urlServidor
                + "/mediciones?colmena_id="
                + URLEncoder.encode(colmenaId, "UTF-8")
                + "&limite=" + limite;

        URL url = new URL(direccion);

        HttpURLConnection conexion =
                (HttpURLConnection) url.openConnection();

        try {
            conexion.setRequestMethod("GET");
            conexion.setConnectTimeout(5000);
            conexion.setReadTimeout(5000);
            conexion.setUseCaches(false);

            conexion.setRequestProperty(
                    "Accept", "application/json"
            );

            int codigoRespuesta = conexion.getResponseCode();

            if (codigoRespuesta != 200) {
                throw new IOException(
                        "Error HTTP: " + codigoRespuesta
                );
            }

            StringBuilder respuesta = new StringBuilder();

            try (BufferedReader lector = new BufferedReader(
                    new InputStreamReader(
                            conexion.getInputStream(),
                            StandardCharsets.UTF_8))) {

                String linea;

                while ((linea = lector.readLine()) != null) {
                    respuesta.append(linea);
                }
            }

            return convertirJson(respuesta.toString());

        } finally {
            conexion.disconnect();
        }
    }

    private List<Medicion> convertirJson(String contenido)
            throws IOException {

        List<Medicion> mediciones = new ArrayList<>();

        try {
            JSONArray arreglo = new JSONArray(contenido);

            for (int i = 0; i < arreglo.length(); i++) {

                JSONObject objeto = arreglo.getJSONObject(i);

                Medicion medicion = new Medicion(
                        objeto.getString("colmena_id"),

                        OffsetDateTime.parse(
                                objeto.getString("fecha_hora")
                        ).toInstant(),

                        obtenerNumero(objeto, "temperatura"),
                        obtenerNumero(objeto, "humedad"),
                        obtenerNumero(objeto, "luminosidad"),
                        obtenerNumero(objeto, "sonido_rms")
                );

                mediciones.add(medicion);
            }

            mediciones.sort(
                    Comparator.comparing(Medicion::getFechaHora)
            );

            return mediciones;

        } catch (JSONException | DateTimeParseException e) {
            throw new IOException("JSON invalido", e);
        }
    }

    private Double obtenerNumero(JSONObject objeto, String campo)
            throws JSONException {

        if (objeto.isNull(campo)) {
            return null;
        }

        double valor = objeto.getDouble(campo);

        return Double.isFinite(valor) ? valor : null;
    }
}