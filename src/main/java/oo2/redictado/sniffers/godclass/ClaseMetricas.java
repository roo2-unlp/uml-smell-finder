package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

class ClaseMetricas {
    private final String nombreClase;
    private ParserRuleContext primeraDeclaracion;
    private boolean analizable;
    private boolean excluida;
    private int cantidadMetodosComportamiento;
    private int cantidadAtributosPropios;

    ClaseMetricas(String nombreClase) {
        this.nombreClase = nombreClase;
    }

    void marcarComoAnalizable(ParserRuleContext contextoDeclaracion) {
        if (this.excluida) {
            return;
        }
        if (this.primeraDeclaracion == null) {
            this.primeraDeclaracion = contextoDeclaracion;
        }
        this.analizable = true;
    }

    void marcarComoExcluida() {
        this.excluida = true;
        this.analizable = false;
    }

    void incrementarAtributos() {
        this.cantidadAtributosPropios++;
    }

    void incrementarMetodos() {
        this.cantidadMetodosComportamiento++;
    }

    String getNombreClase() {
        return nombreClase;
    }

    ParserRuleContext getPrimeraDeclaracion() {
        return primeraDeclaracion;
    }

    boolean esAnalizable() {
        return analizable && !excluida && primeraDeclaracion != null;
    }

    int getCantidadMetodosComportamiento() {
        return cantidadMetodosComportamiento;
    }

    int getCantidadAtributosPropios() {
        return cantidadAtributosPropios;
    }
}