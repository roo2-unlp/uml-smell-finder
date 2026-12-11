package oo2.redictado.sniffers.godclass;

import java.util.Objects;

import org.antlr.v4.runtime.ParserRuleContext;

public class ClaseMetricas {
    private final String nombreClase;
    private EstadoAnalisisClase estado;
    private int cantidadMetodosComportamiento;
    private int cantidadAtributosPropios;

    public ClaseMetricas(String nombreClase) {
        this.nombreClase = Objects.requireNonNull(nombreClase, "El nombre de la clase no puede ser nulo");
        this.estado = new EstadoPendiente();
    }

    public void marcarComoAnalizable(ParserRuleContext contextoDeclaracion) {
        this.estado = this.estado.marcarComoAnalizable(contextoDeclaracion);
    }

    public void marcarComoExcluida() {
        this.estado = this.estado.marcarComoExcluida();
    }

    public void incrementarAtributos() {
        this.cantidadAtributosPropios++;
    }

    public void registrarMetodo(String nombreMetodo, int cantidadParametros, ClasificadorMetodos clasificador) {
        if (clasificador.esMetodoDeComportamiento(nombreMetodo, cantidadParametros, this.nombreClase)) {
            this.cantidadMetodosComportamiento++;
        }
    }

    public boolean superaAmbosUmbrales(double umbralNom, double umbralNoa) {
        return this.cantidadMetodosComportamiento > umbralNom
                && this.cantidadAtributosPropios > umbralNoa;
    }

    public String getNombreClase() {
        return nombreClase;
    }

    public ParserRuleContext getPrimeraDeclaracion() {
        return this.estado.getPrimeraDeclaracion();
    }

    public boolean esAnalizable() {
        return this.estado.esAnalizable();
    }

    public int getCantidadMetodosComportamiento() {
        return cantidadMetodosComportamiento;
    }

    public int getCantidadAtributosPropios() {
        return cantidadAtributosPropios;
    }
}