package cl.apismart.mobile.modelo;

public class EvaluadorInclinacion {

    private static final double LONGITUDINAL_MINIMO = 2.0;
    private static final double LONGITUDINAL_MAXIMO = 4.0;
    private static final double TOLERANCIA_LATERAL = 0.5;

    public boolean esAdecuada(Inclinacion inclinacion) {

        return inclinacion.getLongitudinal()
                >= LONGITUDINAL_MINIMO

                && inclinacion.getLongitudinal()
                <= LONGITUDINAL_MAXIMO

                && Math.abs(inclinacion.getLateral())
                <= TOLERANCIA_LATERAL;
    }

    public String obtenerIndicacion(Inclinacion inclinacion) {

        double longitudinal = inclinacion.getLongitudinal();
        double lateral = inclinacion.getLateral();

        if (esAdecuada(inclinacion)) {

            return "¡Inclinación adecuada!\n"
                    + "La colmena está dentro del rango objetivo.";
        }

        StringBuilder mensaje = new StringBuilder();

        mensaje.append("Ajusta la posición:\n");

        // EVALUAR INCLINACION LONGITUDINAL

        if (longitudinal < LONGITUDINAL_MINIMO) {

            mensaje.append(
                    "• Eleva ligeramente la parte trasera.\n"
            );

        } else if (longitudinal > LONGITUDINAL_MAXIMO) {

            mensaje.append(
                    "• Reduce la inclinación hacia la entrada.\n"
            );
        }

        // EVALUAR INCLINACION LATERAL

        if (lateral > TOLERANCIA_LATERAL) {

            mensaje.append(
                    "• Eleva el lado derecho.\n"
            );

        } else if (lateral < -TOLERANCIA_LATERAL) {

            mensaje.append(
                    "• Eleva el lado izquierdo.\n"
            );
        }

        return mensaje.toString().trim();
    }
}