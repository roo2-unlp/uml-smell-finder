package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

public class EstadoExcluido extends EstadoDeElemento {

    @Override
    public EstadoDeElemento marcarComoAnalizable(ParserRuleContext declaracion) {
        return this;
    }

    @Override
    public EstadoDeElemento marcarComoExcluido() {
        return this;
    }
}
