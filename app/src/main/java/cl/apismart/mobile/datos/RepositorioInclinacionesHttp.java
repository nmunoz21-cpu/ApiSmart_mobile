package cl.apismart.mobile.datos;

import cl.apismart.mobile.modelo.Inclinacion;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;

import java.net.HttpURLConnection;
import java.net.URL;

import java.nio.charset.StandardCharsets;

public class RepositorioInclinacionesHttp
        implements RepositorioInclinaciones {

    private final String urlServidor;

    public RepositorioInclinacionesHttp(String urlServidor) {

        this.urlServidor = urlServidor.replaceAll("/+$", "");
    }

    @Override
    public String guardar(
            String colmenaId,
            Inclinacion inclinacion) throws IOException {

        URL url = new URL(
                urlServidor + "/inclinaciones"
        );

        HttpURLConnection conexion =
                (HttpURLConnection) url.openConnection();

        try {

            // CONFIGURACION HTTP

            conexion.setRequestMethod("POST");

            conexion.setConnectTimeout(5000);
            conexion.setReadTimeout(5000);

            conexion.setInstanceFollowRedirects(false);
            conexion.setDoOutput(true);

            conexion.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            conexion.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            // CREAR JSON

            JSONObject datos = new JSONObject();

            datos.put("colmena_id", colmenaId);

            datos.put(
                    "longitudinal",
                    inclinacion.getLongitudinal()
            );

            datos.put(
                    "lateral",
                    inclinacion.getLateral()
            );

            datos.put(
                    "fecha_medicion",
                    inclinacion.getFechaHora().toString()
            );

            // ENVIAR DATOS AL SERVIDOR

            byte[] contenido = datos.toString()
                    .getBytes(StandardCharsets.UTF_8);

            try (OutputStream salida =
                         conexion.getOutputStream()) {

                salida.write(contenido);
            }

            // COMPROBAR RESPUESTA HTTP

            int codigo = conexion.getResponseCode();

            if (codigo != 200 && codigo != 201) {

                throw new IOException(
                        "Error HTTP: " + codigo
                );
            }

            // LEER RESPUESTA

            StringBuilder respuesta = new StringBuilder();

            try (BufferedReader lector = new BufferedReader(
                    new InputStreamReader(
                            conexion.getInputStream(),
                            StandardCharsets.UTF_8
                    ))) {

                String linea;

                while ((linea = lector.readLine()) != null) {

                    respuesta.append(linea);
                }
            }

            // PROCESAR RESPUESTA JSON

            JSONObject resultado =
                    new JSONObject(respuesta.toString());

            if (!"ok".equals(resultado.getString("estado"))) {

                throw new IOException(
                        "El servidor no confirmo el almacenamiento"
                );
            }

            return resultado.getString("id");

        } catch (JSONException e) {

            throw new IOException("Error procesando JSON", e);

        } finally {

            conexion.disconnect();
        }
    }
}