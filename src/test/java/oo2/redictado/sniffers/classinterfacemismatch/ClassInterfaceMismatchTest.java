package oo2.redictado.sniffers.classinterfacemismatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import oo2.redictado.core.AromaReport;
import oo2.redictado.core.PlainTextFormatter;
import oo2.redictado.core.SmellFinder;
import oo2.redictado.plantuml.PlantUml;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;

public class ClassInterfaceMismatchTest {

    private SmellFinder<DiagramContext> finder;

    @BeforeEach
    public void setUp() {
        finder = new SmellFinder<>(new PlantUml(), new ClassInterfaceMismatchSniffer());
    }

    @Test
    public void testReportaOperacionAusente() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                  + guardar(entidad : Entidad) : void
                }
                class RepositorioIncompleto {
                  + guardar(entidad : Entidad) : void
                }
                Repositorio <|.. RepositorioIncompleto
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        // como la operacion no esta, se marca la linea de la realizacion
        assertContainsAroma(report, 9, "RepositorioIncompleto realiza Repositorio, pero no ofrece buscar(id : String) : Entidad (operación ausente)");
    }

    @Test
    public void testReportaFirmaIncompatible() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioConFirmaIncompatible {
                  + buscar(id : Integer) : Entidad
                }
                Repositorio <|.. RepositorioConFirmaIncompatible
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioConFirmaIncompatible realiza Repositorio, pero buscar(id : Integer) : Entidad no coincide con buscar(id : String) : Entidad (firma incompatible)");
    }

    @Test
    public void testReportaVisibilidadReducida() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioConVisibilidadReducida {
                  - buscar(id : String) : Entidad
                }
                Repositorio <|.. RepositorioConVisibilidadReducida
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioConVisibilidadReducida realiza Repositorio, pero buscar(id : String) : Entidad tiene visibilidad privada y la interfaz la declara pública (visibilidad reducida)");
    }

    @Test
    public void testReportaOperacionEstatica() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioConOperacionEstatica {
                  + {static} buscar(id : String) : Entidad
                }
                Repositorio <|.. RepositorioConOperacionEstatica
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioConOperacionEstatica realiza Repositorio, pero buscar(id : String) : Entidad es estática y la interfaz requiere una operación de instancia (estaticidad incompatible)");
    }

    @Test
    public void testReportaOperacionAbstractaEnClaseConcreta() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioConOperacionAbstracta {
                  + {abstract} buscar(id : String) : Entidad
                }
                Repositorio <|.. RepositorioConOperacionAbstracta
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioConOperacionAbstracta realiza Repositorio, pero buscar(id : String) : Entidad está declarada abstracta en una clase concreta (implementación diferida)");
    }

    @Test
    public void testReportaRetornoIncompatible() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioConRetornoIncompatible {
                  + buscar(id : String) : String
                }
                Repositorio <|.. RepositorioConRetornoIncompatible
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioConRetornoIncompatible realiza Repositorio, pero buscar(id : String) : String no tiene un retorno compatible con Entidad (retorno incompatible)");
    }

    @Test
    public void testReportaTodosLosProblemasDeUnaOperacion() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioConVariosProblemas {
                  - {static} buscar(id : String) : String
                }
                Repositorio <|.. RepositorioConVariosProblemas
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        // es privada, estatica y con otro retorno: sale un aroma por cada problema, todos en la misma linea
        assertEquals(3, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioConVariosProblemas realiza Repositorio, pero buscar(id : String) : String tiene visibilidad privada y la interfaz la declara pública (visibilidad reducida)");
        assertContainsAroma(report, 6, "RepositorioConVariosProblemas realiza Repositorio, pero buscar(id : String) : String es estática y la interfaz requiere una operación de instancia (estaticidad incompatible)");
        assertContainsAroma(report, 6, "RepositorioConVariosProblemas realiza Repositorio, pero buscar(id : String) : String no tiene un retorno compatible con Entidad (retorno incompatible)");
    }

    @Test
    public void testParametroSinTipoContraUnoConTipoEsFirmaIncompatible() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioSinTipos {
                  + buscar(id) : Entidad
                }
                Repositorio <|.. RepositorioSinTipos
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        // la interfaz pide String y la clase no dice nada: la firma no coincide
        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioSinTipos realiza Repositorio, pero buscar(id) : Entidad no coincide con buscar(id : String) : Entidad (firma incompatible)");
    }

    @Test
    public void testParametrosSinTipoEnAmbosLadosNoSeReporta() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id) : Entidad
                }
                class RepositorioMemoria {
                  + buscar(codigo) : Entidad
                }
                Repositorio <|.. RepositorioMemoria
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        // un parametro sin tipo es valido en PlantUML, no se reporta por si mismo
        assertFalse(report.stinks());
        assertEquals(0, report.getAromas().size());
    }

    @Test
    public void testDistintaCantidadDeParametrosEsFirmaIncompatible() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(id : String) : Entidad
                }
                class RepositorioSinParametros {
                  + buscar() : Entidad
                }
                Repositorio <|.. RepositorioSinParametros
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertContainsAroma(report, 6, "RepositorioSinParametros realiza Repositorio, pero buscar() : Entidad no coincide con buscar(id : String) : Entidad (firma incompatible)");
    }

    @Test
    public void testParametroVacioEsErrorDeSintaxis() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  + buscar(,) : Entidad
                }
                @enduml
                """;

        // la gramatica no acepta un parametro vacio, el framework corta antes de llegar al sniffer
        assertThrows(IllegalArgumentException.class, () -> finder.sniff(code));
    }

    @Test
    public void testContratoCumplidoHueleBien() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  +buscar(id : String) : Entidad
                }
                class RepositorioMemoria {
                  +buscar(id : String) : Entidad
                  +limpiar() : void
                }
                Repositorio <|.. RepositorioMemoria
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
        assertEquals(0, report.getAromas().size());
        assertEquals("The diagram smells good.\n", new PlainTextFormatter().format(report));
    }

    @Test
    public void testAceptaOperacionHeredadaYNombreDeParametroDistinto() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  +buscar(id : String) : Entidad
                }
                class RepositorioBase {
                  +buscar(codigo : String) : Entidad
                }
                class RepositorioMemoria
                RepositorioBase <|-- RepositorioMemoria
                Repositorio <|.. RepositorioMemoria
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
        assertEquals(0, report.getAromas().size());
    }

    @Test
    public void testClaseAbstractaPuedeDiferirLaImplementacion() {
        String code = """
                @startuml
                class Repositorio <<interface>> {
                  +buscar(id : String) : Entidad
                }
                abstract class RepositorioBase
                Repositorio <|.. RepositorioBase
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
        assertEquals(0, report.getAromas().size());
    }

    @Test
    public void testAceptaRetornoDeTipoSubtipo() {
        String code = """
                @startuml
                class Animal
                class Perro
                Animal <|-- Perro
                class Fabrica <<interface>> {
                  +crear() : Animal
                }
                class FabricaDePerros {
                  +crear() : Perro
                }
                Fabrica <|.. FabricaDePerros
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
        assertEquals(0, report.getAromas().size());
    }

    private void assertContainsAroma(AromaReport report, int line, String message) {
        assertTrue(report.getAromas().stream().anyMatch(aroma ->
                "ClassInterfaceMismatchSniffer".equals(aroma.name())
                        && line == aroma.line()
                        && message.equals(aroma.message())),
                "No se encontró el aroma esperado en la línea " + line + ": " + message);
    }
}
