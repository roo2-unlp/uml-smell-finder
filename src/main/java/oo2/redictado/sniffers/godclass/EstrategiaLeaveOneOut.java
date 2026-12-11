package oo2.redictado.sniffers.godclass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public class EstrategiaLeaveOneOut implements EstrategiaDeteccion {
    private static final int MINIMO_CLASES_LOO = 2;
    private static final int MAXIMO_CLASES_EXCLUSIVO = 5;

    private final ConfiguracionGodClass configuracion;

    public EstrategiaLeaveOneOut(ConfiguracionGodClass configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "La configuracion no puede ser nula");
    }

    @Override
    public boolean aplicaA(int cantidadClases) {
        return cantidadClases >= MINIMO_CLASES_LOO && cantidadClases < MAXIMO_CLASES_EXCLUSIVO;
    }

    @Override
    public List<ClaseMetricas> detectar(List<ClaseMetricas> clases) {
        if (clases.size() < MINIMO_CLASES_LOO) {
            return List.of();
        }

        List<ClaseMetricas> detectadas = new ArrayList<>();
        for (int i = 0; i < clases.size(); i++) {
            ClaseMetricas candidata = clases.get(i);
            double umbralNom = calcularUmbralPara(
                    clases,
                    i,
                    ClaseMetricas::getCantidadMetodosComportamiento,
                    configuracion.minimoMetodos()
            );
            double umbralNoa = calcularUmbralPara(
                    clases,
                    i,
                    ClaseMetricas::getCantidadAtributosPropios,
                    configuracion.minimoAtributos()
            );

            if (candidata.superaAmbosUmbrales(umbralNom, umbralNoa)) {
                detectadas.add(candidata);
            }
        }
        return List.copyOf(detectadas);
    }

    private double calcularUmbralPara(
            List<ClaseMetricas> clases,
            int indiceExcluido,
            ToIntFunction<ClaseMetricas> metrica,
            int piso
    ) {
        List<Integer> valoresResto = extraerValoresSinIndice(clases, indiceExcluido, metrica);
        Collections.sort(valoresResto);
        double medianaResto = calcularMediana(valoresResto);
        double umbralRelativo = configuracion.factorRelativo() * medianaResto;
        return Math.max(umbralRelativo, piso);
    }

    private List<Integer> extraerValoresSinIndice(
            List<ClaseMetricas> clases,
            int indiceExcluido,
            ToIntFunction<ClaseMetricas> metrica
    ) {
        List<Integer> valores = new ArrayList<>(clases.size() - 1);
        for (int i = 0; i < clases.size(); i++) {
            if (i != indiceExcluido) {
                valores.add(metrica.applyAsInt(clases.get(i)));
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
