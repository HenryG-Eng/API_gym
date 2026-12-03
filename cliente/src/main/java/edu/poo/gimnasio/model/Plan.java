package edu.poo.gimnasio.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa un plan de membresía tal como lo expone la API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Plan {

    private Integer id;
    private String nombre;
    private String descripcion;
    private int precio;

    @JsonProperty("duracion_dias")
    private int duracionDias;

    private boolean activo = true;

    /** Constructor vacío requerido por Jackson. */
    public Plan() {
    }

    /**
     * Crea un plan que aún no está registrado en la API.
     *
     * @param nombre       nombre del plan (único)
     * @param descripcion  descripción breve
     * @param precio       precio en pesos colombianos
     * @param duracionDias duración de la membresía en días
     */
    public Plan(String nombre, String descripcion, int precio, int duracionDias) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.duracionDias = duracionDias;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public int getDuracionDias() {
        return duracionDias;
    }

    public void setDuracionDias(int duracionDias) {
        this.duracionDias = duracionDias;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "[%d] %s - %s - $%d COP - %d días - %s"
                .formatted(id, nombre, descripcion, precio, duracionDias, activo ? "activo" : "inactivo");
    }
}
