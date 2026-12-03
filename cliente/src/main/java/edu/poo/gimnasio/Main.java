package edu.poo.gimnasio;

import edu.poo.gimnasio.controller.GimnasioController;
import edu.poo.gimnasio.repository.ApiClient;
import edu.poo.gimnasio.repository.InscripcionRepository;
import edu.poo.gimnasio.repository.PlanRepository;
import edu.poo.gimnasio.repository.SocioRepository;
import edu.poo.gimnasio.view.ConsolaView;

/**
 * Punto de entrada: crea los objetos y conecta sus dependencias.
 */
public class Main {

    private static final String URL_API = "http://127.0.0.1:8000";

    /**
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        ApiClient apiClient = new ApiClient(URL_API);
        GimnasioController controlador = new GimnasioController(
                new SocioRepository(apiClient),
                new PlanRepository(apiClient),
                new InscripcionRepository(apiClient),
                new ConsolaView());
        controlador.iniciar();
    }
}
