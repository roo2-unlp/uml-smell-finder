package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

public class EstadoPendiente extends EstadoAnalisisClase {

    @Override
    public EstadoAnalisisClase marcarComoAnalizable(ParserRuleContext contextoDeclaracion) {
        if (contextoDeclaracion == null) {
            return this;
        }
        return new EstadoAnalizable(contextoDeclaracion);
    }

    @Override
    public EstadoAnalisisClase marcarComoExcluida() {
        return new EstadoExcluida();
    }
}
