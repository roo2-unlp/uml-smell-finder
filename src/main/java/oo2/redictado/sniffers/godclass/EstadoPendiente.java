package oo2.redictado.sniffers.godclass;

import org.antlr.v4.runtime.ParserRuleContext;

public class EstadoPendiente extends EstadoDeElemento {

    @Override
    public EstadoDeElemento marcarComoAnalizable(ParserRuleContext declaracion) {
        if (declaracion == null) {
            return this;
        }
        return new EstadoAnalizable(declaracion);
    }

    @Override
    public EstadoDeElemento marcarComoExcluido() {
        return new EstadoExcluido();
    }
}
