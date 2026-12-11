package oo2.redictado.sniffers.godclass;

import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EstrategiaTukey implements EstrategiaDeteccion {
    private static final int MINIMO_CLASES_TUKEY = 5;

    private final ConfiguracionGodClass configuracion;
    private final CalculadorUmbralTukey calculador;

    public EstrategiaTukey(ConfiguracionGodClass configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "La configuracion no puede ser nula");
        this.calculador = new CalculadorUmbralTukey(configuracion.factorIqr());
    }

    @Override
    public boolean aplicaA(int cantidadClases) {
        return cantidadClases >= MINIMO_CLASES_TUKEY;
    }

    @Override
    public List<ClaseMetricas> detectar(List<ClaseMetricas> clases) {
        if (!aplicaA(clases.size())) {
            return List.of();
        }

        double umbralNom = calcularUmbralPara(
                clases,
                ClaseMetricas::getCantidadMetodosComportamiento,
                configuracion.minimoMetodos()
        );
        double umbralNoa = calcularUmbralPara(
                clases,
                ClaseMetricas::getCantidadAtributosPropios,
                configuracion.minimoAtributos()
        );

        return clases.stream()
                .filter(metricas -> metricas.superaAmbosUmbrales(umbralNom, umbralNoa))
                .toList();
    }

    private double calcularUmbralPara(
            List<ClaseMetricas> clases,
            ToIntFunction<ClaseMetricas> metrica,
            int piso
    ) {
        List<Integer> valores = clases.stream()
                .map(metrica::applyAsInt)
                .toList();
        return calculador.calcularUmbral(valores, piso);
    }
}
