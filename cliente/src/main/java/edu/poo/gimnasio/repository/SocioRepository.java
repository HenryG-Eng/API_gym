package edu.poo.gimnasio.repository;

import edu.poo.gimnasio.model.Inscripcion;
import edu.poo.gimnasio.model.Socio;
import java.util.List;

/**
 * Acceso al recurso /socios de la API.
 */
public class SocioRepository extends ApiCrudRepository<Socio> {

    /**
     * @param apiClient cliente HTTP compartido
     */
    public SocioRepository(ApiClient apiClient) {
        super(apiClient, "/socios", Socio.class);
    }

    /**
     * Consulta el historial de inscripciones de un socio.
     *
     * @param socioId identificador del socio
     * @return inscripciones del socio
     */
    public List<Inscripcion> listarInscripciones(int socioId) {
        return apiClient.obtenerLista(recurso + "/" + socioId + "/inscripciones", Inscripcion.class);
    }
}
