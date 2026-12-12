package oo2.redictado.sniffers.godclass;

import java.util.Objects;

import org.antlr.v4.runtime.ParserRuleContext;

public class EstadoAnalizable extends EstadoDeElemento {
    private final ParserRuleContext primeraDeclaracion;

    public EstadoAnalizable(ParserRuleContext primeraDeclaracion) {
        this.primeraDeclaracion = Objects.requireNonNull(
                primeraDeclaracion,
                "La primera declaracion no puede ser nula"
        );
    }

    @Override
    public EstadoDeElemento marcarComoAnalizable(ParserRuleContext declaracion) {
        return this;
    }

    @Override
    public EstadoDeElemento marcarComoExcluido() {
        return new EstadoExcluido();
    }

    @Override
    public boolean esAnalizable() {
        return true;
    }

    @Override
    public ParserRuleContext getPrimeraDeclaracion() {
        return primeraDeclaracion;
    }
}
