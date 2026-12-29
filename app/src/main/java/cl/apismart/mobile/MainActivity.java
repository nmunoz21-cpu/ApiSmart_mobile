package cl.apismart.mobile;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import cl.apismart.mobile.controlador.ControladorMonitoreo;
import cl.apismart.mobile.datos.RepositorioMediciones;
import cl.apismart.mobile.datos.RepositorioMedicionesHttp;
import cl.apismart.mobile.vista.VistaMonitoreo;

public class MainActivity extends AppCompatActivity {

    private static final String URL_SERVIDOR =
            "http://192.168.1.4:5000";

    private static final String COLMENA_ID = "COL001";

    private ControladorMonitoreo controlador;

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

        RepositorioMediciones repositorio =
                new RepositorioMedicionesHttp(URL_SERVIDOR);

        VistaMonitoreo vista =
                new VistaMonitoreo(this);

        controlador = new ControladorMonitoreo(
                repositorio,
                vista,
                COLMENA_ID
        );

        // ABRIR INCLINOMETRO

        findViewById(R.id.btnInclinometro)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            MainActivity.this,
                            InclinometroActivity.class
                    );

                    startActivity(intent);
                });
    }

    @Override
    protected void onStart() {

        super.onStart();

        controlador.iniciar();
    }

    @Override
    protected void onStop() {

        controlador.detener();

        super.onStop();
    }

    @Override
    protected void onDestroy() {

        controlador.cerrar();

        super.onDestroy();
    }
}