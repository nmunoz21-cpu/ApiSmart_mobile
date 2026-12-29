package cl.apismart.mobile.vista;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

import cl.apismart.mobile.modelo.Medicion;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class GraficoSensor extends View {

    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private final String titulo;
    private final int color;

    private final Function<Medicion, Double> extractor;

    private List<Medicion> mediciones = new ArrayList<>();

    private final DateTimeFormatter formatoHora =
            DateTimeFormatter
                    .ofPattern("HH:mm:ss")
                    .withZone(ZoneId.of("America/Santiago"));

    private static final long MAXIMO_INTERVALO = 10000;

    public GraficoSensor(
            Context context,
            String titulo,
            int color,
            Function<Medicion, Double> extractor) {

        super(context);

        this.titulo = titulo;
        this.color = color;
        this.extractor = extractor;

        setBackgroundColor(Color.WHITE);
        setContentDescription(titulo);
    }

    // RECIBIR MEDICIONES

    public void setMediciones(List<Medicion> datos) {

        mediciones = new ArrayList<>(datos);

        mediciones.sort(
                Comparator.comparing(Medicion::getFechaHora)
        );

        invalidate();
    }

    // DIBUJAR GRAFICO

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        float izquierda = dp(65);
        float derecha = getWidth() - dp(16);

        float arriba = dp(45);
        float abajo = getHeight() - dp(35);

        // TITULO

        paint.setColor(Color.parseColor("#24382B"));
        paint.setTextSize(dp(16));
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setFakeBoldText(true);

        canvas.drawText(titulo, dp(16), dp(25), paint);

        paint.setFakeBoldText(false);

        // BUSCAR VALORES MINIMOS Y MAXIMOS

        double minimo = Double.POSITIVE_INFINITY;
        double maximo = Double.NEGATIVE_INFINITY;

        for (Medicion medicion : mediciones) {

            Double valor = extractor.apply(medicion);

            if (valor != null && Double.isFinite(valor)) {

                minimo = Math.min(minimo, valor);
                maximo = Math.max(maximo, valor);
            }
        }

        if (!Double.isFinite(minimo)
                || !Double.isFinite(maximo)) {

            paint.setTextSize(dp(13));
            paint.setColor(Color.GRAY);

            canvas.drawText(
                    "Sin mediciones disponibles",
                    dp(16),
                    dp(70),
                    paint
            );

            return;
        }

        double margen = (maximo - minimo) * 0.10;

        if (margen == 0) {
            margen = Math.max(0.1, Math.abs(maximo) * 0.05);
        }

        minimo -= margen;
        maximo += margen;

        double rango = maximo - minimo;

        // LINEAS HORIZONTALES Y VALORES DEL EJE Y

        for (int i = 0; i <= 4; i++) {

            float y = arriba +
                    (abajo - arriba) * i / 4;

            double valor = maximo - rango * i / 4;

            paint.setColor(Color.parseColor("#E5E5E5"));
            paint.setStrokeWidth(dp(1));

            canvas.drawLine(
                    izquierda, y,
                    derecha, y,
                    paint
            );

            paint.setColor(Color.GRAY);
            paint.setTextSize(dp(10));
            paint.setTextAlign(Paint.Align.RIGHT);

            canvas.drawText(
                    String.format(
                            new Locale("es", "CL"),
                            "%.2f",
                            valor
                    ),
                    izquierda - dp(6),
                    y + dp(3),
                    paint
            );
        }

        // TIEMPO INICIAL Y FINAL

        long tiempoInicial = mediciones.get(0)
                .getFechaHora().toEpochMilli();

        long tiempoFinal = mediciones
                .get(mediciones.size() - 1)
                .getFechaHora().toEpochMilli();

        long rangoTiempo = Math.max(
                1,
                tiempoFinal - tiempoInicial
        );

        // DIBUJAR MEDICIONES

        float xAnterior = 0;
        float yAnterior = 0;

        long tiempoAnterior = 0;

        boolean puntoAnterior = false;

        paint.setColor(color);
        paint.setStrokeWidth(dp(2));

        for (Medicion medicion : mediciones) {

            Double valor = extractor.apply(medicion);

            if (valor == null || !Double.isFinite(valor)) {

                puntoAnterior = false;
                continue;
            }

            long tiempo =
                    medicion.getFechaHora().toEpochMilli();

            float x;

            if (tiempoInicial == tiempoFinal) {

                x = (izquierda + derecha) / 2;

            } else {

                x = izquierda + (float) (
                        (double) (tiempo - tiempoInicial)
                                / rangoTiempo
                                * (derecha - izquierda)
                );
            }

            float y = abajo - (float) (
                    (valor - minimo)
                            / rango
                            * (abajo - arriba)
            );

            if (puntoAnterior
                    && tiempo - tiempoAnterior
                    <= MAXIMO_INTERVALO) {

                canvas.drawLine(
                        xAnterior, yAnterior,
                        x, y,
                        paint
                );
            }

            canvas.drawCircle(x, y, dp(2.5f), paint);

            xAnterior = x;
            yAnterior = y;
            tiempoAnterior = tiempo;

            puntoAnterior = true;
        }

        // HORAS DEL EJE X

        paint.setColor(Color.GRAY);
        paint.setTextSize(dp(10));
        paint.setTextAlign(Paint.Align.LEFT);

        canvas.drawText(
                formatoHora.format(
                        mediciones.get(0).getFechaHora()
                ),
                izquierda,
                abajo + dp(18),
                paint
        );

        paint.setTextAlign(Paint.Align.RIGHT);

        canvas.drawText(
                formatoHora.format(
                        mediciones.get(mediciones.size() - 1)
                                .getFechaHora()
                ),
                derecha,
                abajo + dp(18),
                paint
        );
    }

    // CONVERTIR DP A PIXELES

    private float dp(float valor) {

        return valor * getResources()
                .getDisplayMetrics().density;
    }
}