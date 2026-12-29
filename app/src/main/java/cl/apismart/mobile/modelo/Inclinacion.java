package cl.apismart.mobile.modelo;

import java.time.Instant;

public class Inclinacion {

    private final double longitudinal;
    private final double lateral;
    private final Instant fechaHora;

    public Inclinacion(
            double longitudinal,
            double lateral,
            Instant fechaHora) {

        this.longitudinal = longitudinal;
        this.lateral = lateral;
        this.fechaHora = fechaHora;
    }

    public double getLongitudinal() {
        return longitudinal;
    }

    public double getLateral() {
        return lateral;
    }

    public Instant getFechaHora() {
        return fechaHora;
    }
}