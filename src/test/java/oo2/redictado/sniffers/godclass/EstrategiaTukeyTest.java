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
        ConfiguracionGodClass config = new ConfiguracionGodClass(7, 5, 1.5, 2.0);
        estrategia = new EstrategiaTukey(config);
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
        List<ClaseMetricas> cuatroClases = List.of(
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
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2),
                crearClase("Curso", 2, 2),
                crearClase("Aula", 2, 2)
        );

        List<ClaseMetricas> detectadas = estrategia.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    private ClaseMetricas crearClase(String nombre, int nom, int noa) {
        ClaseMetricas metricas = new ClaseMetricas(nombre);
        metricas.marcarComoAnalizable(new ParserRuleContext());
        for (int i = 0; i < nom; i++) {
            metricas.registrarMetodo("operacion" + i, 0, clasificador);
        }
        for (int i = 0; i < noa; i++) {
            metricas.incrementarAtributos();
        }
        return metricas;
    }

    private List<String> nombresDe(List<ClaseMetricas> clases) {
        return clases.stream().map(ClaseMetricas::getNombreClase).toList();
    }
}
