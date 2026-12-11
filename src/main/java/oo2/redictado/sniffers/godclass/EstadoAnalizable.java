package oo2.redictado.sniffers.godclass;

import java.util.Objects;

import org.antlr.v4.runtime.ParserRuleContext;

public class EstadoAnalizable extends EstadoAnalisisClase {
    private final ParserRuleContext primeraDeclaracion;

    public EstadoAnalizable(ParserRuleContext primeraDeclaracion) {
        this.primeraDeclaracion = Objects.requireNonNull(
                primeraDeclaracion,
                "La primera declaracion no puede ser nula"
        );
    }

    @Override
    public EstadoAnalisisClase marcarComoAnalizable(ParserRuleContext contextoDeclaracion) {
        return this;
    }

    @Override
    public EstadoAnalisisClase marcarComoExcluida() {
        return new EstadoExcluida();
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
