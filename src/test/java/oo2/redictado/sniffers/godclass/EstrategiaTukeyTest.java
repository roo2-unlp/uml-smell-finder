package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EstrategiaTukeyTest {

    private ClasificadorMetodos clasificador;
    private EstrategiaTukey estrategia;

    @BeforeEach
    public void setUp() {
        clasificador = new ClasificadorMetodos();
        ConfiguracionGodClass configuracion = new ConfiguracionGodClass(7, 5, 1.5, 2.0);
        estrategia = new EstrategiaTukey(configuracion);
    }

    @Test
    public void aplicaA_CincoOMasClases_RetornaTrueSoloEnEseRango() {
        assertFalse(estrategia.aplicaA(0));
        assertFalse(estrategia.aplicaA(1));
        assertFalse(estrategia.aplicaA(2));
        assertFalse(estrategia.aplicaA(3));
        assertFalse(estrategia.aplicaA(4));
        assertTrue(estrategia.aplicaA(5));
        assertTrue(estrategia.aplicaA(6));
    }

    @Test
    public void detectar_MenosDeCincoClases_RetornaVacio() {
        List<MetricasDeClase> cuatroClases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2),
                crearClase("Curso", 2, 2)
        );

        assertTrue(estrategia.detectar(List.of()).isEmpty());
        assertTrue(estrategia.detectar(cuatroClases).isEmpty());
    }

    @Test
    public void detectar_CincoClasesConUnaGodClass_ReportaGodClass() {
        List<MetricasDeClase> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2),
                crearClase("Curso", 2, 2),
                crearClase("Aula", 2, 2)
        );

        List<MetricasDeClase> detectadas = estrategia.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    private MetricasDeClase crearClase(String nombre, int cantidadDeMetodos, int cantidadDeAtributos) {
        MetricasDeClase metricas = new MetricasDeClase(nombre);
        metricas.marcarComoAnalizable(new ParserRuleContext());
        for (int indice = 0; indice < cantidadDeMetodos; indice++) {
            metricas.registrarMetodo("operacion" + indice, 0, clasificador);
        }
        for (int indice = 0; indice < cantidadDeAtributos; indice++) {
            metricas.registrarAtributo();
        }
        return metricas;
    }

    private List<String> nombresDe(List<MetricasDeClase> clases) {
        return clases.stream().map(MetricasDeClase::getNombreClase).toList();
    }
}
