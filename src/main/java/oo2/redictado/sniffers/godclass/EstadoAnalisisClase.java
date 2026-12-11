package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

public abstract class EstadoAnalisisClase {

    public abstract EstadoAnalisisClase marcarComoAnalizable(ParserRuleContext contextoDeclaracion);

    public abstract EstadoAnalisisClase marcarComoExcluida();

    public boolean esAnalizable() {
        return false;
    }

    public ParserRuleContext getPrimeraDeclaracion() {
        return null;
    }
}
