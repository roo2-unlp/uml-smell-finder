package oo2.redictado.sniffers.classinterfacemismatch;

import java.util.Objects;

// Parametro de una operacion. Si en el diagrama no tiene tipo, queda en null
public record Parametro(String nombre, String tipo) {

    // los tipos se comparan tal como estan escritos: uno sin tipo solo coincide con otro sin tipo
    public boolean tieneTipoCompatibleCon(Parametro otro) {
        return Objects.equals(tipo, otro.tipo());
    }

    @Override
    public String toString() {
        return tipo == null ? nombre : nombre + " : " + tipo;
    }
}
