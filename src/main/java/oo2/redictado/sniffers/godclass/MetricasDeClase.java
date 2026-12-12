package oo2.redictado.sniffers.godclass;

import java.util.Objects;

import org.antlr.v4.runtime.ParserRuleContext;

public class MetricasDeClase {
    private final String nombreClase;
    private EstadoDeElemento estado;
    private int cantidadMetodosComportamiento;
    private int cantidadAtributosPropios;

    public MetricasDeClase(String nombreClase) {
        this.nombreClase = Objects.requireNonNull(nombreClase, "El nombre de la clase no puede ser nulo");
        this.estado = new EstadoPendiente();
    }

    public void marcarComoAnalizable(ParserRuleContext declaracion) {
        this.estado = this.estado.marcarComoAnalizable(declaracion);
    }

    public void marcarComoExcluido() {
        this.estado = this.estado.marcarComoExcluido();
    }

    public void registrarAtributo() {
        this.cantidadAtributosPropios++;
    }

    public void registrarMetodo(String nombreMetodo, int cantidadParametros, ClasificadorMetodos clasificador) {
        if (clasificador.esMetodoDeComportamiento(nombreMetodo, cantidadParametros, this.nombreClase)) {
            this.cantidadMetodosComportamiento++;
        }
    }

    public boolean superaAmbosUmbrales(double umbralDeMetodos, double umbralDeAtributos) {
        return this.cantidadMetodosComportamiento > umbralDeMetodos
                && this.cantidadAtributosPropios > umbralDeAtributos;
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
