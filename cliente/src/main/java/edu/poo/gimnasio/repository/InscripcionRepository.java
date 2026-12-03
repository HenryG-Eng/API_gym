package edu.poo.gimnasio.repository;

import edu.poo.gimnasio.model.Inscripcion;
import java.util.List;

/**
 * Acceso al recurso /inscripciones de la API.
 */
public class InscripcionRepository extends ApiCrudRepository<Inscripcion> {

    /**
     * @param apiClient cliente HTTP compartido
     */
    public InscripcionRepository(ApiClient apiClient) {
        super(apiClient, "/inscripciones", Inscripcion.class);
    }

    /**
     * Lista las inscripciones filtradas por estado y por plan.
     *
     * @param activa true o false para filtrar por estado; null para no filtrar
     * @param planId identificador del plan; null para no filtrar
     * @return inscripciones que cumplen los filtros
     */
    public List<Inscripcion> filtrar(Boolean activa, Integer planId) {
        StringBuilder ruta = new StringBuilder(recurso).append("?");
        if (activa != null) {
            ruta.append("activa=").append(activa).append("&");
        }
        if (planId != null) {
            ruta.append("plan_id=").append(planId).append("&");
        }
        return apiClient.obtenerLista(ruta.toString(), Inscripcion.class);
    }
}
