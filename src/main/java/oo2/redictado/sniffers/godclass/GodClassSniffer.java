package oo2.redictado.sniffers.godclass;

import java.util.List;
import java.util.Objects;

import oo2.redictado.core.SnifferParams;
import oo2.redictado.plantuml.PlantUmlSniffer;
import oo2.redictado.plantuml.PlantUmlVisitor;

public class GodClassSniffer extends PlantUmlSniffer {
    public static final int DEFAULT_MIN_METHODS = 7;
    public static final int DEFAULT_MIN_ATTRIBUTES = 5;
    public static final double DEFAULT_IQR_FACTOR = 1.5;
    public static final double DEFAULT_RELATIVE_FACTOR = 2.0;

    private final List<EstrategiaDeteccion> estrategias;

    public GodClassSniffer() {
        this(
                DEFAULT_MIN_METHODS,
                DEFAULT_MIN_ATTRIBUTES,
                DEFAULT_IQR_FACTOR,
                DEFAULT_RELATIVE_FACTOR
        );
    }

    public GodClassSniffer(SnifferParams params) {
        this(
                params.getInt("minMethods", DEFAULT_MIN_METHODS),
                params.getInt("minAttributes", DEFAULT_MIN_ATTRIBUTES),
                params.getDouble("iqrFactor", DEFAULT_IQR_FACTOR),
                params.getDouble("relativeFactor", DEFAULT_RELATIVE_FACTOR)
        );
    }

    public GodClassSniffer(
            int minMethods,
            int minAttributes,
            double iqrFactor,
            double relativeFactor
    ) {
        this(new ConfiguracionGodClass(minMethods, minAttributes, iqrFactor, relativeFactor));
    }

    public GodClassSniffer(ConfiguracionGodClass configuracion) {
        Objects.requireNonNull(configuracion, "La configuracion no puede ser nula");
        this.estrategias = List.of(
                new EstrategiaTukey(configuracion),
                new EstrategiaLeaveOneOut(configuracion)
        );
    }

    public GodClassSniffer(List<EstrategiaDeteccion> estrategias) {
        Objects.requireNonNull(estrategias, "La lista de estrategias no puede ser nula");
        this.estrategias = List.copyOf(estrategias);
    }

    @Override
    protected PlantUmlVisitor createVisitor() {
        EvaluadorGodClass evaluador = new EvaluadorGodClass(estrategias);
        return new GodClassSnifferVisitor(evaluador);
    }
}