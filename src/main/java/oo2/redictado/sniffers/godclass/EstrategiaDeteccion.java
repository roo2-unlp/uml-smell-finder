package oo2.redictado.sniffers.godclass;

import java.util.List;

public interface EstrategiaDeteccion {
    boolean aplicaA(int cantidadDeClases);

    List<MetricasDeClase> detectar(List<MetricasDeClase> clases);
}
