package oo2.redictado.sniffers.godclass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class CalculadorUmbralTukey implements EstrategiaUmbral{
    private static final double PERCENTIL_Q1 = 0.25;
    private static final double PERCENTIL_Q3 = 0.75;

    private final double factorIqr;

    CalculadorUmbralTukey(double factorIqr) {
        this.factorIqr = factorIqr;
    }

    @Override 
    public double calcularUmbral(List<Integer> valores, int piso) {
        if (valores.isEmpty()) {
            return piso;
        }

        List<Integer> valoresOrdenados = new ArrayList<>(valores);
        Collections.sort(valoresOrdenados);

        double q1 = calcularPercentil(valoresOrdenados, PERCENTIL_Q1);
        double q3 = calcularPercentil(valoresOrdenados, PERCENTIL_Q3);
        double iqr = q3 - q1;
        double cercaSuperior = q3 + (factorIqr * iqr);

        return Math.max(cercaSuperior, piso);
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