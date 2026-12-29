package cl.apismart.mobile.datos;

import cl.apismart.mobile.modelo.Medicion;

import java.io.IOException;
import java.util.List;

public interface RepositorioMediciones {

    List<Medicion> consultar(String colmenaId, int limite)
            throws IOException;

}