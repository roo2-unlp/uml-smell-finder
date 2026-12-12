package oo2.redictado.sniffers.godclass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EstrategiaLeaveOneOut implements EstrategiaDeteccion {
    private static final int CANTIDAD_MINIMA_DE_CLASES = 2;
    private static final int CANTIDAD_MAXIMA_EXCLUSIVA_DE_CLASES = 5;

    private final ConfiguracionGodClass configuracion;

    public EstrategiaLeaveOneOut(ConfiguracionGodClass configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "La configuracion no puede ser nula");
    }

    @Override
    public boolean aplicaA(int cantidadDeClases) {
        return cantidadDeClases >= CANTIDAD_MINIMA_DE_CLASES
                && cantidadDeClases < CANTIDAD_MAXIMA_EXCLUSIVA_DE_CLASES;
    }

    @Override
    public List<MetricasDeClase> detectar(List<MetricasDeClase> clases) {
        if (clases.size() < CANTIDAD_MINIMA_DE_CLASES) {
            return List.of();
        }

        List<MetricasDeClase> detectadas = new ArrayList<>();
        for (int indiceCandidata = 0; indiceCandidata < clases.size(); indiceCandidata++) {
            MetricasDeClase candidata = clases.get(indiceCandidata);
            double umbralDeMetodos = calcularUmbralPara(
                    clases,
                    indiceCandidata,
                    MetricasDeClase::getCantidadMetodosComportamiento,
                    configuracion.minimoMetodos()
            );
            double umbralDeAtributos = calcularUmbralPara(
                    clases,
                    indiceCandidata,
                    MetricasDeClase::getCantidadAtributosPropios,
                    configuracion.minimoAtributos()
            );

            if (candidata.superaAmbosUmbrales(umbralDeMetodos, umbralDeAtributos)) {
                detectadas.add(candidata);
            }
        }
        return List.copyOf(detectadas);
    }

    private double calcularUmbralPara(
            List<MetricasDeClase> clases,
            int indiceExcluido,
            ToIntFunction<MetricasDeClase> extractorDeMetrica,
            int umbralMinimo
    ) {
        List<Integer> valoresDeOtrasClases = extraerValoresSinIndice(clases, indiceExcluido, extractorDeMetrica);
        Collections.sort(valoresDeOtrasClases);
        double medianaDeOtrasClases = calcularMediana(valoresDeOtrasClases);
        double umbralRelativo = configuracion.factorRelativo() * medianaDeOtrasClases;
        return Math.max(umbralRelativo, umbralMinimo);
    }

    private List<Integer> extraerValoresSinIndice(
            List<MetricasDeClase> clases,
            int indiceExcluido,
            ToIntFunction<MetricasDeClase> extractorDeMetrica
    ) {
        List<Integer> valores = new ArrayList<>(clases.size() - 1);
        for (int indice = 0; indice < clases.size(); indice++) {
            if (indice != indiceExcluido) {
                valores.add(extractorDeMetrica.applyAsInt(clases.get(indice)));
            }
        }
        return valores;
    }

    private double calcularMediana(List<Integer> valoresOrdenados) {
        int cantidad = valoresOrdenados.size();
        int mitad = cantidad / 2;
        if (cantidad % 2 == 1) {
            return valoresOrdenados.get(mitad);
        }
        return (valoresOrdenados.get(mitad - 1) + valoresOrdenados.get(mitad)) / 2.0;
    }
}
