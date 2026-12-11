package oo2.redictado.sniffers.godclass;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public class EvaluadorGodClass {
    private final List<EstrategiaDeteccion> estrategias;

    public EvaluadorGodClass(List<EstrategiaDeteccion> estrategias) {
        Objects.requireNonNull(estrategias, "La lista de estrategias no puede ser nula");
        this.estrategias = List.copyOf(estrategias);
    }

    public List<ClaseMetricas> detectar(Collection<ClaseMetricas> clases) {
        List<ClaseMetricas> clasesAnalizables = clases.stream()
                .filter(ClaseMetricas::esAnalizable)
                .toList();

        return estrategias.stream()
                .filter(estrategia -> estrategia.aplicaA(clasesAnalizables.size()))
                .findFirst()
                .map(estrategia -> estrategia.detectar(clasesAnalizables))
                .orElse(List.of());
    }
}