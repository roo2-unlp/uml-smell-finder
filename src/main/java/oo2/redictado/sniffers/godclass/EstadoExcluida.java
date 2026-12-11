package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

public class EstadoExcluida extends EstadoAnalisisClase {

    @Override
    public EstadoAnalisisClase marcarComoAnalizable(ParserRuleContext contextoDeclaracion) {
        return this;
    }

    @Override
    public EstadoAnalisisClase marcarComoExcluida() {
        return this;
    }
}
