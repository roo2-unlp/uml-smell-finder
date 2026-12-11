package oo2.redictado.sniffers.godclass;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EvaluadorGodClass {
    private final ConfiguracionGodClass configuracion;
    private final EstrategiaUmbral estrategiaUmbral;

    public EvaluadorGodClass(ConfiguracionGodClass configuracion, EstrategiaUmbral estrategiaUmbral) {
        this.configuracion = Objects.requireNonNull(configuracion, "La configuracion no puede ser nula");
        this.estrategiaUmbral = Objects.requireNonNull(estrategiaUmbral, "La estrategia de umbral no puede ser nula");
    }

    public List<ClaseMetricas> detectar(Collection<ClaseMetricas> clases) {
        List<ClaseMetricas> clasesAnalizables = clases.stream()
                .filter(ClaseMetricas::esAnalizable)
                .toList();

        if (clasesAnalizables.size() < configuracion.minimoClases()) {
            return List.of();
        }

        double umbralNom = calcularUmbralPara(
                clasesAnalizables,
                ClaseMetricas::getCantidadMetodosComportamiento,
                configuracion.minimoMetodos()
        );
        double umbralNoa = calcularUmbralPara(
                clasesAnalizables,
                ClaseMetricas::getCantidadAtributosPropios,
                configuracion.minimoAtributos()
        );

        return clasesAnalizables.stream()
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
        return estrategiaUmbral.calcularUmbral(valores, piso);
    }
}