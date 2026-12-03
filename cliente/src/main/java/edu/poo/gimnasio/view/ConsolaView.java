package edu.poo.gimnasio.view;

import edu.poo.gimnasio.model.Inscripcion;
import edu.poo.gimnasio.model.Plan;
import edu.poo.gimnasio.model.Socio;
import java.util.List;
import java.util.Scanner;

/**
 * Vista de consola: solo muestra información y lee datos del usuario.
 */
public class ConsolaView {

    private final Scanner scanner = new Scanner(System.in);

    /**
     * Muestra el menú principal y lee la opción elegida.
     *
     * @return opción elegida por el usuario
     */
    public int leerOpcion() {
        System.out.println("""

                ===== GIMNASIO =====
                --- SOCIOS ---
                 1. Listar socios
                 2. Consultar un socio
                 3. Registrar socio
                 4. Reemplazar socio
                 5. Eliminar socio
                 6. Ver historial de inscripciones de un socio
                --- PLANES ---
                 7. Listar planes
                 8. Consultar un plan
                 9. Registrar plan
                10. Reemplazar plan
                11. Eliminar plan
                --- INSCRIPCIONES ---
                12. Listar inscripciones
                13. Consultar una inscripción
                14. Registrar inscripción
                15. Reemplazar inscripción
                16. Eliminar inscripción
                17. Filtrar inscripciones por estado y plan
                 0. Salir""");
        return leerEntero("Opción: ");
    }

    /**
     * @return socio con los datos ingresados por el usuario
     */
    public Socio leerSocio() {
        String nombre = leerTexto("Nombre: ");
        String documento = leerTexto("Documento: ");
        String email = leerTexto("Email: ");
        String telefono = leerTexto("Teléfono: ");
        return new Socio(nombre, documento, email, telefono);
    }

    /**
     * @return plan con los datos ingresados por el usuario
     */
    public Plan leerPlan() {
        String nombre = leerTexto("Nombre del plan: ");
        String descripcion = leerTexto("Descripción: ");
        int precio = leerEntero("Precio en COP: ");
        int duracion = leerEntero("Duración en días: ");
        return new Plan(nombre, descripcion, precio, duracion);
    }

    /**
     * @return inscripción con los datos ingresados por el usuario
     */
    public Inscripcion leerInscripcion() {
        int socioId = leerEntero("Id del socio: ");
        int planId = leerEntero("Id del plan: ");
        String inicio = leerTexto("Fecha de inicio (AAAA-MM-DD): ");
        String fin = leerTexto("Fecha de fin (AAAA-MM-DD): ");
        int monto = leerEntero("Monto pagado en COP: ");
        String metodo = leerMetodoPago();
        return new Inscripcion(inicio, fin, monto, metodo, socioId, planId);
    }

    /**
     * @param entidad nombre de lo que se busca (socio, plan, inscripción)
     * @return identificador ingresado
     */
    public int leerId(String entidad) {
        return leerEntero("Id de " + entidad + ": ");
    }

    /**
     * @param pregunta pregunta que se muestra al usuario
     * @return true si el usuario responde s, false si responde n
     */
    public boolean leerSiNo(String pregunta) {
        while (true) {
            String respuesta = leerTexto(pregunta + " (s/n): ").toLowerCase();
            if (respuesta.equals("s")) {
                return true;
            }
            if (respuesta.equals("n")) {
                return false;
            }
            System.out.println("Responda s o n.");
        }
    }

    /**
     * @return true (activas), false (finalizadas) o null si no se filtra
     */
    public Boolean leerFiltroActiva() {
        while (true) {
            String r = leerTexto("Estado (s = activas, n = finalizadas, Enter = todas): ").toLowerCase();
            if (r.isEmpty()) {
                return null;
            }
            if (r.equals("s")) {
                return true;
            }
            if (r.equals("n")) {
                return false;
            }
            System.out.println("Responda s, n o deje vacío.");
        }
    }

    /**
     * @return id del plan o null si no se filtra
     */
    public Integer leerFiltroPlan() {
        while (true) {
            String r = leerTexto("Id del plan (Enter = todos): ");
            if (r.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(r);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero o deje vacío.");
            }
        }
    }

    /**
     * @param socios socios a mostrar
     */
    public void mostrarSocios(List<Socio> socios) {
        mostrarLista(socios, "No hay socios registrados.");
    }

    /**
     * @param planes planes a mostrar
     */
    public void mostrarPlanes(List<Plan> planes) {
        mostrarLista(planes, "No hay planes registrados.");
    }

    /**
     * @param inscripciones inscripciones a mostrar
     */
    public void mostrarInscripciones(List<Inscripcion> inscripciones) {
        mostrarLista(inscripciones, "No hay inscripciones para mostrar.");
    }

    /**
     * @param mensaje texto informativo
     */
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    /**
     * @param mensaje descripción del error
     */
    public void mostrarError(String mensaje) {
        System.out.println("ERROR: " + mensaje);
    }

    private String leerMetodoPago() {
        while (true) {
            int opcion = leerEntero("Método de pago (1 = efectivo, 2 = tarjeta, 3 = transferencia): ");
            switch (opcion) {
                case 1 -> {
                    return "efectivo";
                }
                case 2 -> {
                    return "tarjeta";
                }
                case 3 -> {
                    return "transferencia";
                }
                default -> System.out.println("Elija 1, 2 o 3.");
            }
        }
    }

    private void mostrarLista(List<?> elementos, String mensajeVacio) {
        if (elementos.isEmpty()) {
            System.out.println(mensajeVacio);
            return;
        }
        elementos.forEach(System.out::println);
    }

    private String leerTexto(String etiqueta) {
        System.out.print(etiqueta);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String etiqueta) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(etiqueta));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero.");
            }
        }
    }
}
