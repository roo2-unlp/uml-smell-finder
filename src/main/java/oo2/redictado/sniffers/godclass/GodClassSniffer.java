package oo2.redictado.sniffers.godclass;

import java.util.List;
import java.util.Objects;

import oo2.redictado.core.SnifferParams;
import oo2.redictado.plantuml.PlantUmlSniffer;
import oo2.redictado.plantuml.PlantUmlVisitor;

public class GodClassSniffer extends PlantUmlSniffer {
    public static final int MINIMO_METODOS_POR_DEFECTO = 7;
    public static final int MINIMO_ATRIBUTOS_POR_DEFECTO = 5;
    public static final double FACTOR_INTERCUARTILICO_POR_DEFECTO = 1.5;
    public static final double FACTOR_RELATIVO_POR_DEFECTO = 2.0;

    private final List<EstrategiaDeteccion> estrategias;

    public GodClassSniffer() {
        this(
                MINIMO_METODOS_POR_DEFECTO,
                MINIMO_ATRIBUTOS_POR_DEFECTO,
                FACTOR_INTERCUARTILICO_POR_DEFECTO,
                FACTOR_RELATIVO_POR_DEFECTO
        );
    }

    public GodClassSniffer(SnifferParams parametros) {
        this(
                parametros.getInt("minimoMetodos", MINIMO_METODOS_POR_DEFECTO),
                parametros.getInt("minimoAtributos", MINIMO_ATRIBUTOS_POR_DEFECTO),
                parametros.getDouble("factorIntercuartilico", FACTOR_INTERCUARTILICO_POR_DEFECTO),
                parametros.getDouble("factorRelativo", FACTOR_RELATIVO_POR_DEFECTO)
        );
    }

    public GodClassSniffer(
            int minimoMetodos,
            int minimoAtributos,
            double factorIntercuartilico,
            double factorRelativo
    ) {
        this(new ConfiguracionGodClass(minimoMetodos, minimoAtributos, factorIntercuartilico, factorRelativo));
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