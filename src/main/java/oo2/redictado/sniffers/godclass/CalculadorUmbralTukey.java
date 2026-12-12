package oo2.redictado.sniffers.godclass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class CalculadorUmbralTukey {
    private static final double PRIMER_CUARTIL = 0.25;
    private static final double TERCER_CUARTIL = 0.75;

    private final double factorIntercuartilico;

    CalculadorUmbralTukey(double factorIntercuartilico) {
        this.factorIntercuartilico = factorIntercuartilico;
    }

    double calcularUmbral(List<Integer> valores, int umbralMinimo) {
        if (valores.isEmpty()) {
            return umbralMinimo;
        }

        List<Integer> valoresOrdenados = new ArrayList<>(valores);
        Collections.sort(valoresOrdenados);

        double primerCuartil = calcularPercentil(valoresOrdenados, PRIMER_CUARTIL);
        double tercerCuartil = calcularPercentil(valoresOrdenados, TERCER_CUARTIL);
        double rangoIntercuartilico = tercerCuartil - primerCuartil;
        double cercaSuperiorDeTukey = tercerCuartil + (factorIntercuartilico * rangoIntercuartilico);

        return Math.max(cercaSuperiorDeTukey, umbralMinimo);
    }

    private double calcularPercentil(List<Integer> valoresOrdenados, double percentil) {
        double posicion = percentil * (valoresOrdenados.size() - 1);
        int indiceInferior = (int) Math.floor(posicion);
        int indiceSuperior = (int) Math.ceil(posicion);

        if (indiceInferior == indiceSuperior) {
            return valoresOrdenados.get(indiceInferior);
        }

        double fraccion = posicion - indiceInferior;
        int valorInferior = valoresOrdenados.get(indiceInferior);
        int valorSuperior = valoresOrdenados.get(indiceSuperior);

        return valorInferior + fraccion * (valorSuperior - valorInferior);
    }
}