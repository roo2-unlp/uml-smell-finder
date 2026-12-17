package oo2.redictado.sniffers.classinterfacemismatch;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// Puede ser una clase o una interfaz. Guarda sus operaciones y de quien hereda
public class Clasificador {
    private final String nombre;
    private final List<Operacion> operaciones = new ArrayList<>();
    private final Set<Clasificador> padres = new LinkedHashSet<>();
    private boolean esInterfaz;
    private boolean esAbstracta;

    public Clasificador(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void agregarOperacion(Operacion operacion) {
        operaciones.add(operacion);
    }

    public void agregarPadre(Clasificador padre) {
        padres.add(padre);
    }

    public void marcarComoInterfaz() {
        esInterfaz = true;
    }

    public void marcarComoAbstracta() {
        esAbstracta = true;
    }

    public boolean esInterfaz() {
        return esInterfaz;
    }

    public boolean esClaseConcreta() {
        return !esInterfaz && !esAbstracta;
    }

    // operaciones propias + las de los padres (en una clase las heredadas, en una interfaz las que extiende)
    public List<Operacion> operacionesConHerencia() {
        List<Operacion> todas = new ArrayList<>();
        juntarOperaciones(todas, new HashSet<>());
        return todas;
    }

    private void juntarOperaciones(List<Operacion> todas, Set<Clasificador> visitados) {
        // por si hay ciclos en la herencia
        if (!visitados.add(this)) {
            return;
        }
        todas.addAll(operaciones);
        padres.forEach(padre -> padre.juntarOperaciones(todas, visitados));
    }

    // true si hereda, directa o indirectamente, del clasificador con ese nombre
    public boolean esSubtipoDe(String nombreDelPadre) {
        return esSubtipoDe(nombreDelPadre, new HashSet<>());
    }

    private boolean esSubtipoDe(String nombreDelPadre, Set<Clasificador> visitados) {
        if (!visitados.add(this)) {
            return false;
        }
        for (Clasificador padre : padres) {
            if (padre.getNombre().equals(nombreDelPadre) || padre.esSubtipoDe(nombreDelPadre, visitados)) {
                return true;
            }
        }
        return false;
    }
}
