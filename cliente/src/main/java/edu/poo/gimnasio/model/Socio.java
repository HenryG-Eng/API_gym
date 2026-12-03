package edu.poo.gimnasio.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Representa a un socio del gimnasio tal como lo expone la API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Socio {

    private Integer id;
    private String nombre;
    private String documento;
    private String email;
    private String telefono;
    private boolean activo = true;

    /** Constructor vacío requerido por Jackson. */
    public Socio() {
    }

    /**
     * Crea un socio que aún no está registrado en la API.
     *
     * @param nombre    nombre completo
     * @param documento documento de identidad (único)
     * @param email     correo electrónico
     * @param telefono  número de teléfono
     */
    public Socio(String nombre, String documento, String email, String telefono) {
        this.nombre = nombre;
        this.documento = documento;
        this.email = email;
        this.telefono = telefono;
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

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "[%d] %s - doc %s - %s - %s - %s"
                .formatted(id, nombre, documento, email, telefono, activo ? "activo" : "inactivo");
    }
}
