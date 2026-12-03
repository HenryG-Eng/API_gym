package edu.poo.gimnasio.controller;

import edu.poo.gimnasio.model.Inscripcion;
import edu.poo.gimnasio.model.Plan;
import edu.poo.gimnasio.model.Socio;
import edu.poo.gimnasio.repository.ApiException;
import edu.poo.gimnasio.repository.InscripcionRepository;
import edu.poo.gimnasio.repository.PlanRepository;
import edu.poo.gimnasio.repository.SocioRepository;
import edu.poo.gimnasio.view.ConsolaView;

/**
 * Coordina las acciones del usuario, los repositorios y la vista.
 */
public class GimnasioController {

    private final SocioRepository socioRepository;
    private final PlanRepository planRepository;
    private final InscripcionRepository inscripcionRepository;
    private final ConsolaView vista;

    /**
     * @param socioRepository       acceso a /socios
     * @param planRepository        acceso a /planes
     * @param inscripcionRepository acceso a /inscripciones
     * @param vista                 vista de consola
     */
    public GimnasioController(SocioRepository socioRepository,
                              PlanRepository planRepository,
                              InscripcionRepository inscripcionRepository,
                              ConsolaView vista) {
        this.socioRepository = socioRepository;
        this.planRepository = planRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.vista = vista;
    }

    /** Ejecuta el menú hasta que el usuario decida salir. */
    public void iniciar() {
        int opcion;
        do {
            opcion = vista.leerOpcion();
            try {
                ejecutar(opcion);
            } catch (ApiException e) {
                vista.mostrarError(e.getMessage());
            }
        } while (opcion != 0);
    }

    private void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> vista.mostrarSocios(socioRepository.listar());
            case 2 -> vista.mostrarMensaje(socioRepository.buscarPorId(vista.leerId("socio")).toString());
            case 3 -> registrarSocio();
            case 4 -> reemplazarSocio();
            case 5 -> eliminarSocio();
            case 6 -> vista.mostrarInscripciones(
                    socioRepository.listarInscripciones(vista.leerId("socio")));
            case 7 -> vista.mostrarPlanes(planRepository.listar());
            case 8 -> vista.mostrarMensaje(planRepository.buscarPorId(vista.leerId("plan")).toString());
            case 9 -> registrarPlan();
            case 10 -> reemplazarPlan();
            case 11 -> eliminarPlan();
            case 12 -> vista.mostrarInscripciones(inscripcionRepository.listar());
            case 13 -> vista.mostrarMensaje(
                    inscripcionRepository.buscarPorId(vista.leerId("inscripción")).toString());
            case 14 -> registrarInscripcion();
            case 15 -> reemplazarInscripcion();
            case 16 -> eliminarInscripcion();
            case 17 -> filtrarInscripciones();
            case 0 -> vista.mostrarMensaje("Hasta pronto.");
            default -> vista.mostrarError("Opción no válida.");
        }
    }

    // ---------- Socios ----------
    private void registrarSocio() {
        Socio creado = socioRepository.crear(vista.leerSocio());
        vista.mostrarMensaje("Socio registrado: " + creado);
    }

    private void reemplazarSocio() {
        int id = vista.leerId("socio");
        socioRepository.buscarPorId(id); // responde 404 antes de pedir los datos
        Socio datos = vista.leerSocio();
        datos.setActivo(vista.leerSiNo("¿Socio activo?"));
        vista.mostrarMensaje("Socio actualizado: " + socioRepository.actualizar(id, datos));
    }

    private void eliminarSocio() {
        socioRepository.eliminar(vista.leerId("socio"));
        vista.mostrarMensaje("Socio eliminado.");
    }

    // ---------- Planes ----------
    private void registrarPlan() {
        Plan creado = planRepository.crear(vista.leerPlan());
        vista.mostrarMensaje("Plan registrado: " + creado);
    }

    private void reemplazarPlan() {
        int id = vista.leerId("plan");
        planRepository.buscarPorId(id);
        Plan datos = vista.leerPlan();
        datos.setActivo(vista.leerSiNo("¿Plan activo?"));
        vista.mostrarMensaje("Plan actualizado: " + planRepository.actualizar(id, datos));
    }

    private void eliminarPlan() {
        planRepository.eliminar(vista.leerId("plan"));
        vista.mostrarMensaje("Plan eliminado.");
    }

    // ---------- Inscripciones ----------
    private void registrarInscripcion() {
        Inscripcion creada = inscripcionRepository.crear(vista.leerInscripcion());
        vista.mostrarMensaje("Inscripción registrada: " + creada);
    }

    private void reemplazarInscripcion() {
        int id = vista.leerId("inscripción");
        inscripcionRepository.buscarPorId(id);
        Inscripcion datos = vista.leerInscripcion();
        datos.setActiva(vista.leerSiNo("¿Inscripción activa?"));
        vista.mostrarMensaje("Inscripción actualizada: " + inscripcionRepository.actualizar(id, datos));
    }

    private void eliminarInscripcion() {
        inscripcionRepository.eliminar(vista.leerId("inscripción"));
        vista.mostrarMensaje("Inscripción eliminada.");
    }

    private void filtrarInscripciones() {
        Boolean activa = vista.leerFiltroActiva();
        Integer planId = vista.leerFiltroPlan();
        vista.mostrarInscripciones(inscripcionRepository.filtrar(activa, planId));
    }
}
