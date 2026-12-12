package oo2.redictado.sniffers.godclass;

import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EstrategiaTukey implements EstrategiaDeteccion {
    private static final int CANTIDAD_MINIMA_DE_CLASES = 5;

    private final ConfiguracionGodClass configuracion;
    private final CalculadorUmbralTukey calculador;

    public EstrategiaTukey(ConfiguracionGodClass configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "La configuracion no puede ser nula");
        this.calculador = new CalculadorUmbralTukey(configuracion.factorIntercuartilico());
    }

    @Override
    public boolean aplicaA(int cantidadDeClases) {
        return cantidadDeClases >= CANTIDAD_MINIMA_DE_CLASES;
    }

    @Override
    public List<MetricasDeClase> detectar(List<MetricasDeClase> clases) {
        if (!aplicaA(clases.size())) {
            return List.of();
        }

        double umbralDeMetodos = calcularUmbralPara(
                clases,
                MetricasDeClase::getCantidadMetodosComportamiento,
                configuracion.minimoMetodos()
        );
        double umbralDeAtributos = calcularUmbralPara(
                clases,
                MetricasDeClase::getCantidadAtributosPropios,
                configuracion.minimoAtributos()
        );

        return clases.stream()
                .filter(clase -> clase.superaAmbosUmbrales(umbralDeMetodos, umbralDeAtributos))
                .toList();
    }

    private double calcularUmbralPara(
            List<MetricasDeClase> clases,
            ToIntFunction<MetricasDeClase> extractorDeMetrica,
            int umbralMinimo
    ) {
        List<Integer> valores = clases.stream()
                .map(extractorDeMetrica::applyAsInt)
                .toList();
        return calculador.calcularUmbral(valores, umbralMinimo);
    }
}
