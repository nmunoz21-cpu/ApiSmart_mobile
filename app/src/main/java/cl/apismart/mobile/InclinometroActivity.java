package cl.apismart.mobile;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import cl.apismart.mobile.controlador.ControladorInclinacion;
import cl.apismart.mobile.datos.RepositorioInclinaciones;
import cl.apismart.mobile.datos.RepositorioInclinacionesHttp;
import cl.apismart.mobile.vista.VistaInclinacion;

public class InclinometroActivity extends AppCompatActivity {

    private static final String URL_SERVIDOR =
            "https://apismart-54-204-253-58.sslip.io";

    private static final String COLMENA_ID = "COL001";

    private ControladorInclinacion controlador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_inclinometro);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.mainInclinometro),
                (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            barras.left,
                            barras.top,
                            barras.right,
                            barras.bottom
                    );

                    return insets;
                });

        // CREAR REPOSITORIO

        RepositorioInclinaciones repositorio =
                new RepositorioInclinacionesHttp(
                        URL_SERVIDOR
                );

        // CREAR VISTA

        VistaInclinacion vista =
                new VistaInclinacion(this);

        // CREAR CONTROLADOR

        controlador = new ControladorInclinacion(
                this,
                vista,
                repositorio,
                COLMENA_ID
        );

        // BOTON GUARDAR

        findViewById(R.id.btnGuardarInclinacion)
                .setOnClickListener(v -> controlador.guardar());

        // BOTON VOLVER

        findViewById(R.id.btnVolver)
                .setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {

        super.onResume();

        controlador.iniciar();
    }

    @Override
    protected void onPause() {

        controlador.detener();

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        controlador.cerrar();

        super.onDestroy();
    }
}