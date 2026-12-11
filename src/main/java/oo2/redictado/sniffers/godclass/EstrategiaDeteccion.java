package oo2.redictado.sniffers.godclass;

import java.util.List;

public interface EstrategiaDeteccion {
    boolean aplicaA(int cantidadClases);

    List<ClaseMetricas> detectar(List<ClaseMetricas> clases);
}
