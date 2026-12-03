package edu.poo.gimnasio.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Representa la inscripción de un socio a un plan tal como la expone la API.
 * Las fechas se manejan como texto en formato AAAA-MM-DD.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Inscripcion {

    private Integer id;

    @JsonProperty("fecha_inicio")
    private String fechaInicio;

    @JsonProperty("fecha_fin")
    private String fechaFin;

    @JsonProperty("monto_pagado")
    private int montoPagado;

    @JsonProperty("metodo_pago")
    private String metodoPago;

    private boolean activa = true;

    @JsonProperty("socio_id")
    private int socioId;

    @JsonProperty("plan_id")
    private int planId;

    /** Constructor vacío requerido por Jackson. */
    public Inscripcion() {
    }

    /**
     * Crea una inscripción que aún no está registrada en la API.
     *
     * @param fechaInicio fecha de inicio (AAAA-MM-DD)
     * @param fechaFin    fecha de fin (AAAA-MM-DD)
     * @param montoPagado monto pagado en pesos colombianos
     * @param metodoPago  efectivo, tarjeta o transferencia
     * @param socioId     identificador del socio
     * @param planId      identificador del plan
     */
    public Inscripcion(String fechaInicio, String fechaFin, int montoPagado,
                       String metodoPago, int socioId, int planId) {
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.montoPagado = montoPagado;
        this.metodoPago = metodoPago;
        this.socioId = socioId;
        this.planId = planId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(int montoPagado) {
        this.montoPagado = montoPagado;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public int getSocioId() {
        return socioId;
    }

    public void setSocioId(int socioId) {
        this.socioId = socioId;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    @Override
    public String toString() {
        return "[%d] socio %d - plan %d - %s a %s - $%d (%s) - %s"
                .formatted(id, socioId, planId, fechaInicio, fechaFin, montoPagado,
                        metodoPago, activa ? "activa" : "finalizada");
    }
}
