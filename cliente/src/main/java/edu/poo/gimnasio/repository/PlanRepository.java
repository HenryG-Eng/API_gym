package edu.poo.gimnasio.repository;

import edu.poo.gimnasio.model.Plan;

/**
 * Acceso al recurso /planes de la API.
 */
public class PlanRepository extends ApiCrudRepository<Plan> {

    /**
     * @param apiClient cliente HTTP compartido
     */
    public PlanRepository(ApiClient apiClient) {
        super(apiClient, "/planes", Plan.class);
    }
}
