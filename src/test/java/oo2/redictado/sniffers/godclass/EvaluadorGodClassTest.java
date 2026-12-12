package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EvaluadorGodClassTest {

    private ClasificadorMetodos clasificador;
    private EvaluadorGodClass evaluador;

    @BeforeEach
    public void setUp() {
        clasificador = new ClasificadorMetodos();
        ConfiguracionGodClass configuracion = new ConfiguracionGodClass(7, 5, 1.5, 2.0);
        evaluador = new EvaluadorGodClass(List.of(
                new EstrategiaTukey(configuracion),
                new EstrategiaLeaveOneOut(configuracion)
        ));
    }

    @Test
    public void detectar_SinClasesAnalizables_RetornaVacio() {
        assertTrue(evaluador.detectar(List.of()).isEmpty());
    }

    @Test
    public void detectar_UnaSolaClaseAnalizableAunqueSeaGrande_RetornaVacio() {
        List<MetricasDeClase> clases = List.of(crearClase("Monolito", 20, 15));

        assertTrue(evaluador.detectar(clases).isEmpty());
    }

    @Test
    public void detectar_EntreDosYCuatroClasesAnalizables_DelegaALeaveOneOut() {
        List<MetricasDeClase> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2)
        );

        List<MetricasDeClase> detectadas = evaluador.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    @Test
    public void detectar_CincoOMasClasesConDispersion_DelegaATukeyYNoALeaveOneOut() {
        // Distribucion TC-13 (n = 9): Tukey da U = (15.5, 12.0) -> solo Escuela.
        // Leave-One-Out con factorRelativo = 2.0 daria falsos positivos en Profesor y Curso.
        List<MetricasDeClase> clases = List.of(
                crearClase("Escuela", 16, 13),
                crearClase("Profesor", 9, 7),
                crearClase("Curso", 8, 6),
                crearClase("Clase1", 5, 4),
                crearClase("Clase2", 4, 3),
                crearClase("Clase3", 3, 2),
                crearClase("Clase4", 3, 2),
                crearClase("Clase5", 2, 1),
                crearClase("Clase6", 1, 1)
        );

        List<MetricasDeClase> detectadas = evaluador.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    @Test
    public void detectar_TiposExcluidosNoCuentanParaCantidadNiSesganMediana() {
        // 3 clases analizables parejas alrededor de (6, 5) y Escuela(10, 8) (no supera 2 * (6, 5) = (12, 10))
        // Mas 3 excluidas chicas que, si entraran al calculo, bajarian la mediana o activarian Tukey
        List<MetricasDeClase> clases = List.of(
                crearClase("Escuela", 10, 8),
                crearClase("Alumno", 6, 5),
                crearClase("Profesor", 6, 5),
                crearClaseExcluida("Evaluable", 1, 0),
                crearClaseExcluida("Turno", 0, 1),
                crearClaseExcluida("Calificable", 1, 0)
        );

        assertTrue(evaluador.detectar(clases).isEmpty());
    }

    private MetricasDeClase crearClase(String nombre, int cantidadDeMetodos, int cantidadDeAtributos) {
        MetricasDeClase metricas = new MetricasDeClase(nombre);
        metricas.marcarComoAnalizable(new ParserRuleContext());
        cargarMiembros(metricas, cantidadDeMetodos, cantidadDeAtributos);
        return metricas;
    }

    private MetricasDeClase crearClaseExcluida(String nombre, int cantidadDeMetodos, int cantidadDeAtributos) {
        MetricasDeClase metricas = new MetricasDeClase(nombre);
        metricas.marcarComoExcluido();
        cargarMiembros(metricas, cantidadDeMetodos, cantidadDeAtributos);
        return metricas;
    }

    private void cargarMiembros(MetricasDeClase metricas, int cantidadDeMetodos, int cantidadDeAtributos) {
        for (int indice = 0; indice < cantidadDeMetodos; indice++) {
            metricas.registrarMetodo("operacion" + indice, 0, clasificador);
        }
        for (int indice = 0; indice < cantidadDeAtributos; indice++) {
            metricas.registrarAtributo();
        }
    }

    private List<String> nombresDe(List<MetricasDeClase> clases) {
        return clases.stream().map(MetricasDeClase::getNombreClase).toList();
    }
}
