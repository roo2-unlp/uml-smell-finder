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

    public List<MetricasDeClase> detectar(Collection<MetricasDeClase> clases) {
        List<MetricasDeClase> clasesAnalizables = clases.stream()
                .filter(MetricasDeClase::esAnalizable)
                .toList();

        return estrategias.stream()
                .filter(estrategia -> estrategia.aplicaA(clasesAnalizables.size()))
                .findFirst()
                .map(estrategia -> estrategia.detectar(clasesAnalizables))
                .orElse(List.of());
    }
}