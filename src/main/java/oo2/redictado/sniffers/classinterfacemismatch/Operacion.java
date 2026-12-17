package oo2.redictado.sniffers.classinterfacemismatch;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.antlr.v4.runtime.ParserRuleContext;

// Una operacion ya sacada del arbol (nombre, parametros, retorno, etc).
// La visibilidad, static y abstract los guardamos para las otras heuristicas
public record Operacion(String nombre, List<Parametro> parametros, String retorno, String visibilidad,
        boolean esEstatica, boolean esAbstracta, ParserRuleContext dondeSeDeclara) {

    public boolean tieneElMismoNombreQue(Operacion otra) {
        return nombre.equals(otra.nombre());
    }

    // misma firma = mismo nombre, misma cantidad de parametros y mismos tipos en el mismo orden
    // (los nombres no importan)
    public boolean tieneLaMismaFirmaQue(Operacion otra) {
        if (!tieneElMismoNombreQue(otra) || parametros.size() != otra.parametros().size()) {
            return false;
        }
        for (int i = 0; i < parametros.size(); i++) {
            if (!parametros.get(i).tieneTipoCompatibleCon(otra.parametros().get(i))) {
                return false;
            }
        }
        return true;
    }

    // escala de la documentacion: + > ~ > # > -
    private static final Map<String, Integer> NIVEL_DE_VISIBILIDAD = Map.of("+", 4, "~", 3, "#", 2, "-", 1);
    private static final Map<String, String> NOMBRES_DE_VISIBILIDAD =
            Map.of("+", "pública", "~", "de paquete", "#", "protegida", "-", "privada");

    // si falta la visibilidad en alguno de los dos lados no se reporta
    public boolean tieneVisibilidadMasRestringidaQue(Operacion otra) {
        if (visibilidad == null || otra.visibilidad() == null) {
            return false;
        }
        return NIVEL_DE_VISIBILIDAD.get(visibilidad) < NIVEL_DE_VISIBILIDAD.get(otra.visibilidad());
    }

    public String nombreDeLaVisibilidad() {
        return NOMBRES_DE_VISIBILIDAD.get(visibilidad);
    }

    @Override
    public String toString() {
        String lista = parametros.stream().map(Parametro::toString).collect(Collectors.joining(", "));
        String firma = nombre + "(" + lista + ")";
        return retorno == null ? firma : firma + " : " + retorno;
    }
}
