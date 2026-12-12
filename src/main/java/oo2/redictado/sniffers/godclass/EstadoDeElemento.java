package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

public abstract class EstadoDeElemento {

    public abstract EstadoDeElemento marcarComoAnalizable(ParserRuleContext declaracion);

    public abstract EstadoDeElemento marcarComoExcluido();

    public boolean esAnalizable() {
        return false;
    }

    public ParserRuleContext getPrimeraDeclaracion() {
        return null;
    }
}
