package oo2.redictado.sniffers.signatureandvisibility;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import oo2.redictado.core.AromaReport;
import oo2.redictado.core.SmellFinder;
import oo2.redictado.plantuml.PlantUml;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;

public class SignatureAndVisibilityTest {
    SmellFinder<DiagramContext> finder;

    @BeforeEach
    public void setUp() {
        finder = new SmellFinder<>(new PlantUml(), new SignatureAndVisibilitySniffer());
    }

    // ---------- Variables públicas dentro de una clase: formas de definirlas ----------

    @Test
    public void testPublicVariableWithTypeAfterColon() {
        String code = """
               @startuml
               class Prueba {
                   + nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("SignatureAndVisibilitySniffer", report.getAromas().get(0).name());
    }

    @Test
    public void testPublicVariableWithTypeBeforeName() {
        String code = """
               @startuml
               class Prueba {
                   + int numero
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPublicVariableWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   + saldo
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        // OJO: cuando se integre "variables sin tipo", este caso va a reportar también ese olor (pasa a 2 aromas).
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPublicStaticVariable() {
        String code = """
               @startuml
               class Prueba {
                   + {static} contador : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPublicVariableWithGenericType() {
        String code = """
               @startuml
               class Prueba {
                   + lista : List<String>
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPublicVariableWithArrayType() {
        String code = """
               @startuml
               class Prueba {
                   + ids : int[]
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables públicas dentro de otros tipos de declaración soportados ----------

    @Test
    public void testPublicVariableInInterface() {
        String code = """
               @startuml
               interface Prueba {
                   + nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPublicVariableInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba {
                   + nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPublicVariableInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba {
                   + nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin visibilidad dentro de una clase: formas de definirlas ----------

    @Test
    public void testVariableWithoutVisibilityWithTypeAfterColon() {
        String code = """
               @startuml
               class Prueba {
                   nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("SignatureAndVisibilitySniffer", report.getAromas().get(0).name());
    }

    @Test
    public void testVariableWithoutVisibilityWithTypeBeforeName() {
        String code = """
               @startuml
               class Prueba {
                   String data
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutVisibilityAndWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   saldo
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        // OJO: cuando se integre "variables sin tipo", este caso va a reportar también ese olor (pasa a 2 aromas).
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testStaticVariableWithoutVisibility() {
        String code = """
               @startuml
               class Prueba {
                   {static} contador : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutVisibilityWithGenericType() {
        String code = """
               @startuml
               class Prueba {
                   lista : List<String>
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutVisibilityWithArrayType() {
        String code = """
               @startuml
               class Prueba {
                   ids : int[]
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin visibilidad dentro de otros tipos de declaración soportados ----------

    @Test
    public void testVariableWithoutVisibilityInInterface() {
        String code = """
               @startuml
               interface Prueba {
                   nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutVisibilityInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba {
                   nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutVisibilityInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba {
                   nombre : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables públicas definidas fuera de la clase (la clase se declara antes) ----------

    @Test
    public void testExternalPublicVariableWithTypeAfterColon() {
        String code = """
               @startuml
               class Prueba
               Prueba : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableWithoutType() {
        String code = """
               @startuml
               class Prueba
               Prueba : + alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        // OJO: cuando se integre "variables sin tipo", este caso va a reportar también ese olor (pasa a 2 aromas).
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableWithTypeBeforeName() {
        String code = """
               @startuml
               class Prueba
               Prueba : + String alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableInInterface() {
        String code = """
               @startuml
               interface Prueba
               Prueba : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba
               Prueba : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba
               Prueba : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin visibilidad definidas fuera de la clase (la clase se declara antes) ----------

    @Test
    public void testExternalVariableWithoutVisibilityWithTypeAfterColon() {
        String code = """
               @startuml
               class Prueba
               Prueba : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityAndWithoutType() {
        String code = """
               @startuml
               class Prueba
               Prueba : alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        // OJO: cuando se integre "variables sin tipo", este caso va a reportar también ese olor (pasa a 2 aromas).
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityWithTypeBeforeName() {
        String code = """
               @startuml
               class Prueba
               Prueba : String alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityInInterface() {
        String code = """
               @startuml
               interface Prueba
               Prueba : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba
               Prueba : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba
               Prueba : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables públicas definidas fuera de la clase: orden de declaración ----------

    @Test
    public void testExternalPublicVariableOfUndeclaredClassIsReportedAsClass() {
        String code = """
               @startuml
               Cuenta : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableWithClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : + alias : String
               class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableWithInterfaceDeclaredAfter() {
        String code = """
               @startuml
               Prueba : + alias : String
               interface Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableWithAbstractClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : + alias : String
               abstract class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableOfClassWithBody() {
        String code = """
               @startuml
               class Prueba {
                   - saldo : double
               }
               Prueba : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalPublicVariableOfEnumDeclaredBeforeIsIgnored() {
        String code = """
               @startuml
               enum Prueba
               Prueba : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalPublicVariableOfEnumDeclaredAfterIsIgnored() {
        String code = """
               @startuml
               Prueba : + alias : String
               enum Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalPublicVariableOnlyForSupportedKinds() {
        String code = """
               @startuml
               enum Estado
               class Cuenta
               Estado : + alias : String
               Cuenta : + alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    // ---------- Variables sin visibilidad definidas fuera de la clase: orden de declaración ----------

    @Test
    public void testExternalVariableWithoutVisibilityOfUndeclaredClassIsReportedAsClass() {
        String code = """
               @startuml
               Cuenta : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityWithClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : alias : String
               class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityWithInterfaceDeclaredAfter() {
        String code = """
               @startuml
               Prueba : alias : String
               interface Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityWithAbstractClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : alias : String
               abstract class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityOfClassWithBody() {
        String code = """
               @startuml
               class Prueba {
                   - saldo : double
               }
               Prueba : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutVisibilityOfEnumDeclaredBeforeIsIgnored() {
        String code = """
               @startuml
               enum Prueba
               Prueba : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalVariableWithoutVisibilityOfEnumDeclaredAfterIsIgnored() {
        String code = """
               @startuml
               Prueba : alias : String
               enum Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalVariableWithoutVisibilityOnlyForSupportedKinds() {
        String code = """
               @startuml
               enum Estado
               class Cuenta
               Estado : alias : String
               Cuenta : alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    // ---------- Variables sin tipo dentro de una clase: formas de definirlas ----------

    // Tests de variables sin tipo (con visibilidad, sin visibilidad, estáticas, etc.)

    // ---------- Variables sin tipo dentro de otros tipos de declaración soportados ----------

    // Tests de variables sin tipo en interface, abstract y abstract class

    // ---------- Variables sin tipo definidas fuera de la clase (la clase se declara antes) ----------

    // Tests de variables sin tipo definidas con 'Clase : ...'

    // ---------- Variables sin tipo definidas fuera de la clase: orden de declaración ----------

    // Tests de variables sin tipo con la clase declarada después, sin declarar, con cuerpo y de tipos no soportados

    // ---------- Casos que no deben reportarse como variables sin tipo ----------

    // Tests de variables con tipo después de los dos puntos, con tipo antes del nombre, con tipo genérico o arreglo

    // ---------- Métodos sin tipo de retorno dentro de una clase: formas de definirlos ----------

    // Tests de métodos sin tipo de retorno (con y sin visibilidad, estáticos, con parámetros, etc.)

    // ---------- Métodos sin tipo de retorno dentro de otros tipos de declaración soportados ----------

    // Tests de métodos sin tipo de retorno en interface, abstract y abstract class

    // ---------- Métodos sin tipo de retorno definidos fuera de la clase (la clase se declara antes) ----------

    // Tests de métodos sin tipo de retorno definidos con 'Clase : ...'

    // ---------- Métodos sin tipo de retorno definidos fuera de la clase: orden de declaración ----------

    // Tests de métodos sin tipo de retorno con la clase declarada después, sin declarar, con cuerpo y de tipos no soportados

    // ---------- Casos que no deben reportarse como métodos sin tipo de retorno ----------

    // Tests de métodos con tipo de retorno después de los dos puntos o antes del nombre, y variables

    // ---------- Casos que no deben reportarse dentro de una clase ----------

    @Test
    public void testPrivateVariableIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - valor : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testProtectedVariableIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   # dato : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testPackageVariableIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   ~ dato : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testPrivateStaticVariableIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - {static} contador : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testPublicMethodWithReturnTypeIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   + getVariable() : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithoutVisibilityWithReturnTypeAfterColonIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   calcular() : double
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithoutVisibilityWithReturnTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   int calcular()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithoutVisibilityNorReturnTypeIsNotReportedAsVariable() {
        String code = """
               @startuml
               class Prueba {
                   calcular()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        // OJO: cuando se integre "métodos sin tipo de retorno", este caso va a reportar también ese olor (pasa a 1 aroma).
        assertFalse(report.stinks());
    }

    // ---------- Casos que no deben reportarse fuera de la clase ----------

    @Test
    public void testExternalPublicMethodWithReturnTypeIsNotReported() {
        String code = """
               @startuml
               class Prueba
               Prueba : + getVariable() : int
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalMethodWithoutVisibilityWithReturnTypeIsNotReported() {
        String code = """
               @startuml
               class Prueba
               Prueba : calcular() : double
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalPublicMethodWithoutReturnTypeIsNotReportedAsVariable() {
        String code = """
               @startuml
               class Prueba
               Prueba : + getVariable()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        // OJO: cuando se integre "métodos sin tipo de retorno", este caso va a reportar también ese olor (pasa a 1 aroma).
        assertFalse(report.stinks());
    }

    @Test
    public void testExternalPrivateVariableIsNotReported() {
        String code = """
               @startuml
               class Prueba
               Prueba : - alias : String
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    // ---------- Tipos de declaración que la heurística no contempla ----------

    @Test
    public void testVariablesInEnumAreIgnored() {
        String code = """
               @startuml
               enum Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInEntityAreIgnored() {
        String code = """
               @startuml
               entity Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInAnnotationAreIgnored() {
        String code = """
               @startuml
               annotation Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInExceptionAreIgnored() {
        String code = """
               @startuml
               exception Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInMetaclassAreIgnored() {
        String code = """
               @startuml
               metaclass Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInStereotypeAreIgnored() {
        String code = """
               @startuml
               stereotype Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInProtocolAreIgnored() {
        String code = """
               @startuml
               protocol Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariablesInStructAreIgnored() {
        String code = """
               @startuml
               struct Prueba {
                   + nombre : String
                   alias : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    // ---------- Diagramas con varios elementos ----------

    @Test
    public void testOnlyThePublicVariableIsReported() {
        String code = """
               @startuml
               class Cuenta {
                   +saldo : double
                   -pin : int
                   # alias : String
                   +getSaldo() : double
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testOnlyTheVariableWithoutVisibilityIsReported() {
        String code = """
               @startuml
               class Cuenta {
                   -saldo : double
                   -pin : int
                   alias : String
                   +getSaldo() : double
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    @Test
    public void testSeveralPublicVariablesInOneClass() {
        String code = """
               @startuml
               class Cuenta {
                   +saldo : double
                   +alias : String
                   +limite : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(3, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has public variables.", report.getAromas().get(1).message());
        assertEquals(4, report.getAromas().get(1).line());
        assertEquals("The diagram has public variables.", report.getAromas().get(2).message());
        assertEquals(5, report.getAromas().get(2).line());
    }

    @Test
    public void testSeveralVariablesWithoutVisibilityInOneClass() {
        String code = """
               @startuml
               class Cuenta {
                   saldo : double
                   alias : String
                   limite : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(3, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(1).message());
        assertEquals(4, report.getAromas().get(1).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(2).message());
        assertEquals(5, report.getAromas().get(2).line());
    }

    @Test
    public void testPublicAndWithoutVisibilityVariablesInOneClassAreReportedInOrder() {
        String code = """
               @startuml
               class Cuenta {
                   +saldo : double
                   -pin : int
                   alias : String
                   +getSaldo() : double
                   +limite : int
                   codigo : String
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(4, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(1).message());
        assertEquals(5, report.getAromas().get(1).line());
        assertEquals("The diagram has public variables.", report.getAromas().get(2).message());
        assertEquals(7, report.getAromas().get(2).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(3).message());
        assertEquals(8, report.getAromas().get(3).line());
    }

    @Test
    public void testSeveralClasses() {
        String code = """
               @startuml
               class A {
                   +x : int
               }
               class B {
                   y : int
               }
               interface C {
                   +z : int
                   w : int
               }
               enum D {
                   +q : int
                   r : int
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(4, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(1).message());
        assertEquals(6, report.getAromas().get(1).line());
        assertEquals("The diagram has public variables.", report.getAromas().get(2).message());
        assertEquals(9, report.getAromas().get(2).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(3).message());
        assertEquals(10, report.getAromas().get(3).line());
    }

    @Test
    public void testBodyAndExternalVariablesTogether() {
        String code = """
               @startuml
               class Cuenta {
                   +saldo : double
                   pin : int
               }
               Cuenta : + alias : String
               Cuenta : codigo : int
               Cuenta : - limite : int
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(4, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(1).message());
        assertEquals(4, report.getAromas().get(1).line());
        assertEquals("The diagram has public variables.", report.getAromas().get(2).message());
        assertEquals(6, report.getAromas().get(2).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(3).message());
        assertEquals(7, report.getAromas().get(3).line());
    }

    @Test
    public void testNoteIsIgnored() {
        String code = """
               @startuml
               class Cuenta {
                   -saldo : double
               }
               note right of Cuenta
                   + saldo : double
                   alias : String
               end note
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testClassWithEmptyBodyHasNoSmells() {
        String code = """
               @startuml
               class Prueba {
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testEmptyDiagramHasNoSmells() {
        String code = """
               @startuml
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    // ---------- Combinaciones de los cuatro olores en un mismo diagrama ----------

    // Tests donde aparezcan juntos olores de visibilidad, de tipo y de retorno (por ejemplo, '+ saldo' es público y sin tipo a la vez)

    @Test
    public void testSyntaxError() {
        String code = "class Prueba { + saldo }";
        assertThrows(IllegalArgumentException.class, () -> finder.sniff(code));
    }
}