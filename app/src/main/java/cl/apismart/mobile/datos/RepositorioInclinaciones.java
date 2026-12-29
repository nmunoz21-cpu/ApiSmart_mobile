package cl.apismart.mobile.datos;

import cl.apismart.mobile.modelo.Inclinacion;

import java.io.IOException;

public interface RepositorioInclinaciones {

    String guardar(
            String colmenaId,
            Inclinacion inclinacion
    ) throws IOException;
}