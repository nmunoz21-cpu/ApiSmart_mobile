package cl.apismart.mobile;

import android.Manifest;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import cl.apismart.mobile.controlador.ControladorMonitoreo;
import cl.apismart.mobile.controlador.ControladorAlertas;

import cl.apismart.mobile.datos.RepositorioMediciones;
import cl.apismart.mobile.datos.RepositorioMedicionesHttp;
import cl.apismart.mobile.datos.RepositorioAlertas;
import cl.apismart.mobile.datos.RepositorioAlertasHttp;

import cl.apismart.mobile.notificaciones.GestorNotificaciones;

import cl.apismart.mobile.vista.VistaMonitoreo;

public class MainActivity extends AppCompatActivity {

    private static final String URL_SERVIDOR =
            "https://apismart-54-204-253-58.sslip.io";

    private static final String COLMENA_ID = "COL001";

    private static final boolean MODO_PRUEBA = false;

    private ControladorMonitoreo controlador;
    private ControladorAlertas controladorAlertas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barrasSistema = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            barrasSistema.left,
                            barrasSistema.top,
                            barrasSistema.right,
                            barrasSistema.bottom
                    );

                    return insets;
                });

        // MONITOREO AMBIENTAL

        RepositorioMediciones repositorio =
                new RepositorioMedicionesHttp(URL_SERVIDOR);

        VistaMonitoreo vista =
                new VistaMonitoreo(this);

        controlador = new ControladorMonitoreo(
                repositorio,
                vista,
                COLMENA_ID
        );

        // SISTEMA DE ALERTAS

        RepositorioAlertas repositorioAlertas =
                new RepositorioAlertasHttp(
                        URL_SERVIDOR,
                        MODO_PRUEBA
                );

        GestorNotificaciones gestor =
                new GestorNotificaciones(this);

        controladorAlertas = new ControladorAlertas(
                repositorioAlertas,
                gestor,
                COLMENA_ID
        );

        solicitarPermisoNotificaciones();

        // INCLINOMETRO

        findViewById(R.id.btnInclinometro)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            MainActivity.this,
                            InclinometroActivity.class
                    );

                    startActivity(intent);
                });
    }

    private void solicitarPermisoNotificaciones() {

        if (Build.VERSION.SDK_INT < 33) {
            return;
        }

        if (checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED) {

            return;
        }

        SharedPreferences preferencias =
                getSharedPreferences(
                        "permisos_alertas",
                        MODE_PRIVATE
                );

        if (preferencias.getBoolean("solicitado", false)) {
            return;
        }

        preferencias.edit()
                .putBoolean("solicitado", true)
                .apply();

        requestPermissions(
                new String[]{
                        Manifest.permission.POST_NOTIFICATIONS
                },
                100
        );
    }

    @Override
    protected void onStart() {

        super.onStart();

        controlador.iniciar();
        controladorAlertas.iniciar();
    }

    @Override
    protected void onStop() {

        controlador.detener();
        controladorAlertas.detener();

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        controlador.cerrar();
        controladorAlertas.cerrar();

        super.onDestroy();
    }
}
