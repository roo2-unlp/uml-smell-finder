package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class EstrategiaLeaveOneOutTest {

    private ClasificadorMetodos clasificador;
    private EstrategiaLeaveOneOut estrategia;

    @BeforeEach
    public void setUp() {
        clasificador = new ClasificadorMetodos();
        ConfiguracionGodClass config = new ConfiguracionGodClass(7, 5, 1.5, 2.0);
        estrategia = new EstrategiaLeaveOneOut(config);
    }

    @Test
    public void aplicaA_EntreDosYCuatroClases_RetornaTrueSoloEnEseRango() {
        assertFalse(estrategia.aplicaA(0));
        assertFalse(estrategia.aplicaA(1));
        assertTrue(estrategia.aplicaA(2));
        assertTrue(estrategia.aplicaA(3));
        assertTrue(estrategia.aplicaA(4));
        assertFalse(estrategia.aplicaA(5));
        assertFalse(estrategia.aplicaA(6));
    }

    @Test
    public void detectar_MenosDeDosClases_RetornaVacio() {
        assertTrue(estrategia.detectar(List.of()).isEmpty());
        assertTrue(estrategia.detectar(List.of(crearClase("Monolito", 20, 15))).isEmpty());
    }

    @Test
    public void detectar_DosClasesConUnaGodClass_ReportaGodClass() {
        // n = 2: Escuela(12, 10) vs Alumno(2, 2) -> U = (max(4, 7), max(4, 5)) = (7, 5)
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2)
        );

        List<ClaseMetricas> detectadas = estrategia.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    @Test
    public void detectar_DosClasesEnLimiteExactoDeDosTercios_NoReportaPorDesigualdadEstricta() {
        // n = 2: Escuela(10, 8) vs Alumno(5, 4) -> U = (2.0 * 5, 2.0 * 4) = (10, 8)
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 10, 8),
                crearClase("Alumno", 5, 4)
        );

        assertTrue(estrategia.detectar(clases).isEmpty());
    }

    @Test
    public void detectar_TresClasesConMedianaParDelResto_ReportaGodClass() {
        // n = 3: Escuela(12, 10), Alumno(2, 2), Profesor(4, 3)
        // Resto para Escuela: NOM [2, 4] -> mediana 3.0 -> U_NOM = 7; NOA [2, 3] -> mediana 2.5 -> U_NOA = 5
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 4, 3)
        );

        List<ClaseMetricas> detectadas = estrategia.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    @Test
    public void detectar_TresClasesConMedianaFraccionariaExactaEnUmbral_RespetaDesigualdadEstricta() {
        // Resto NOM [4, 5] -> mediana 4.5 -> U_NOM = 9.0; Resto NOA [3, 4] -> mediana 3.5 -> U_NOA = 7.0
        List<ClaseMetricas> enLimite = List.of(
                crearClase("Escuela", 9, 7),
                crearClase("Alumno", 4, 3),
                crearClase("Profesor", 5, 4)
        );
        List<ClaseMetricas> porEncima = List.of(
                crearClase("Escuela", 10, 8),
                crearClase("Alumno", 4, 3),
                crearClase("Profesor", 5, 4)
        );

        assertTrue(estrategia.detectar(enLimite).isEmpty());
        assertEquals(List.of("Escuela"), nombresDe(estrategia.detectar(porEncima)));
    }

    @Test
    public void detectar_TresClasesConDosGrandesYUnaChica_NoReportaPorLimiteAsumido() {
        // n = 3: [12, 12, 2] -> resto [2, 12], mediana 7 -> 2 * 7 = 14 > 12
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Secretaria", 12, 10),
                crearClase("Alumno", 2, 2)
        );

        assertTrue(estrategia.detectar(clases).isEmpty());
    }

    @Test
    public void detectar_CuatroClasesConUnaGodClass_ReportaGodClass() {
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2),
                crearClase("Curso", 2, 2)
        );

        List<ClaseMetricas> detectadas = estrategia.detectar(clases);

        assertEquals(List.of("Escuela"), nombresDe(detectadas));
    }

    @Test
    public void detectar_CuatroClasesConDosGodClasses_ReportaAmbasEnOrdenDeDeclaracion() {
        // n = 4: [12, 2, 12, 2] -> para cada clase grande, el resto [2, 2, 12] tiene mediana 2
        // Verifica ademas que la exclusion es por indice y no por valor
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 12, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Secretaria", 12, 10),
                crearClase("Profesor", 2, 2)
        );

        List<ClaseMetricas> detectadas = estrategia.detectar(clases);

        assertEquals(List.of("Escuela", "Secretaria"), nombresDe(detectadas));
    }

    @Test
    public void detectar_DiagramaParejoGrande_NoGeneraFalsosPositivos() {
        // n = 4: NOM [9, 9, 9, 10], NOA [7, 7, 7, 8] -> U = (18, 14)
        List<ClaseMetricas> clases = List.of(
                crearClase("A", 9, 7),
                crearClase("B", 9, 7),
                crearClase("C", 9, 7),
                crearClase("D", 10, 8)
        );

        assertTrue(estrategia.detectar(clases).isEmpty());
    }

    @Test
    public void detectar_ClasesVaciasEnElResto_NoDividePorCeroYAplicaPiso() {
        // Resto = [0, 0] -> 2.0 * 0 = 0 -> actua el piso (7, 5)
        List<ClaseMetricas> superaPiso = List.of(
                crearClase("Escuela", 8, 6),
                crearClase("Vacia1", 0, 0),
                crearClase("Vacia2", 0, 0)
        );
        List<ClaseMetricas> debajoDelPiso = List.of(
                crearClase("Chica", 5, 4),
                crearClase("Vacia1", 0, 0),
                crearClase("Vacia2", 0, 0)
        );

        assertEquals(List.of("Escuela"), nombresDe(estrategia.detectar(superaPiso)));
        assertTrue(estrategia.detectar(debajoDelPiso).isEmpty());
    }

    @Test
    public void detectar_ClaseQueSuperaSoloUnaMetrica_NoSeReporta() {
        List<ClaseMetricas> soloNom = List.of(
                crearClase("Escuela", 12, 5),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2)
        );
        List<ClaseMetricas> soloNoa = List.of(
                crearClase("Escuela", 7, 10),
                crearClase("Alumno", 2, 2),
                crearClase("Profesor", 2, 2)
        );

        assertTrue(estrategia.detectar(soloNom).isEmpty());
        assertTrue(estrategia.detectar(soloNoa).isEmpty());
    }

    @Test
    public void detectar_FactorRelativoPersonalizado_AjustaUmbralRelativo() {
        // Resto mediana (5, 4): con k = 2.0 -> U = (10, 8) reporta (11, 9); con k = 2.5 -> U = (12.5, 10) no reporta
        List<ClaseMetricas> clases = List.of(
                crearClase("Escuela", 11, 9),
                crearClase("Alumno", 5, 4),
                crearClase("Profesor", 5, 4),
                crearClase("Curso", 5, 4)
        );
        EstrategiaLeaveOneOut estrategiaConservadora = new EstrategiaLeaveOneOut(
                new ConfiguracionGodClass(7, 5, 1.5, 2.5)
        );

        assertEquals(List.of("Escuela"), nombresDe(estrategia.detectar(clases)));
        assertTrue(estrategiaConservadora.detectar(clases).isEmpty());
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
