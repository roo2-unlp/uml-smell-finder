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

        assertEquals(2, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(1).message());
        assertEquals(3, report.getAromas().get(1).line());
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

        assertEquals(2, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(1).message());
        assertEquals(3, report.getAromas().get(1).line());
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

        assertEquals(2, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(1).message());
        assertEquals(3, report.getAromas().get(1).line());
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

        assertEquals(2, report.getAromas().size());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(1).message());
        assertEquals(3, report.getAromas().get(1).line());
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
    // '+ saldo' y 'saldo' ya están cubiertos por testPublicVariableWithoutType y testVariableWithoutVisibilityAndWithoutType.

    @Test
    public void testPrivateVariableWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   - variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("SignatureAndVisibilitySniffer", report.getAromas().get(0).name());
    }

    @Test
    public void testProtectedVariableWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   # variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testPackageVariableWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   ~variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testStaticVariableWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   - {static} contador
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutTypeWithInitialValue() {
        String code = """
               @startuml
               class Prueba {
                   - pin = 1234
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin tipo dentro de otros tipos de declaración soportados ----------

    @Test
    public void testVariableWithoutTypeInInterface() {
        String code = """
               @startuml
               interface Prueba {
                   - variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutTypeInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba {
                   - variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testVariableWithoutTypeInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba {
                   - variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin tipo definidas fuera de la clase (la clase se declara antes) ----------
    // 'Prueba : + alias' y 'Prueba : alias' ya están cubiertos por testExternalPublicVariableWithoutType y testExternalVariableWithoutVisibilityAndWithoutType.

    @Test
    public void testExternalVariableWithoutType() {
        String code = """
               @startuml
               class Prueba
               Prueba : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeWithInitialValue() {
        String code = """
               @startuml
               class Prueba
               Prueba : - pin = 1234
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeInInterface() {
        String code = """
               @startuml
               interface Prueba
               Prueba : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba
               Prueba : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba
               Prueba : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin tipo definidas fuera de la clase: orden de declaración ----------

    @Test
    public void testExternalVariableWithoutTypeOfUndeclaredClassIsReportedAsClass() {
        String code = """
               @startuml
               Cuenta : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeWithClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : - alias
               class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeWithInterfaceDeclaredAfter() {
        String code = """
               @startuml
               Prueba : - alias
               interface Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeWithAbstractClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : - alias
               abstract class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeOfClassWithBody() {
        String code = """
               @startuml
               class Prueba {
                   - saldo : double
               }
               Prueba : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalVariableWithoutTypeOfEnumDeclaredBeforeIsIgnored() {
        String code = """
               @startuml
               enum Prueba
               Prueba : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalVariableWithoutTypeOfEnumDeclaredAfterIsIgnored() {
        String code = """
               @startuml
               Prueba : - alias
               enum Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalVariableWithoutTypeOnlyForSupportedKinds() {
        String code = """
               @startuml
               enum Estado
               class Cuenta
               Estado : - alias
               Cuenta : - alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    // ---------- Casos que no deben reportarse como variables sin tipo ----------
    // '- valor : int' y 'Prueba : - alias : String' ya están cubiertos por testPrivateVariableIsNotReported y testExternalPrivateVariableIsNotReported.

    @Test
    public void testVariableWithTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - int variable
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariableWithGenericTypeAfterColonIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - lista : List<String>
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariableWithGenericTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - List<String> lista
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariableWithArrayTypeAfterColonIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - ids : int[]
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariableWithArrayTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - int[] ids
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariableWithTypeAndInitialValueIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   - pin : int = 1234
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalVariableWithTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba
               Prueba : - String alias
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithUntypedParameterIsNotReportedAsVariableWithoutType() {
        String code = """
               @startuml
               class Prueba {
                   - setX(x) : void
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    // ---------- Métodos sin tipo de retorno dentro de una clase: formas de definirlos ----------
    // 'calcular()' ya está cubierto por testMethodWithoutVisibilityNorReturnTypeIsNotReportedAsVariable.

    @Test
    public void testPublicMethodWithoutReturnType() {
        String code = """
               @startuml
               class Prueba {
                   + method()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("SignatureAndVisibilitySniffer", report.getAromas().get(0).name());
    }

    @Test
    public void testPrivateMethodWithoutReturnType() {
        String code = """
               @startuml
               class Prueba {
                   - method()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testProtectedMethodWithoutReturnType() {
        String code = """
               @startuml
               class Prueba {
                   # method()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testMethodWithoutReturnTypeWithTypedParameters() {
        String code = """
               @startuml
               class Prueba {
                   + calcular(int a, int b)
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testMethodWithoutReturnTypeWithParameterTypeAfterColon() {
        String code = """
               @startuml
               class Prueba {
                   + setX(x : int)
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testMethodWithoutReturnTypeWithUntypedParameter() {
        String code = """
               @startuml
               class Prueba {
                   + setY(y)
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testAbstractMethodWithoutReturnType() {
        String code = """
               @startuml
               class Prueba {
                   + {abstract} validar()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testStaticMethodWithoutReturnType() {
        String code = """
               @startuml
               class Prueba {
                   + {static} crear()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Métodos sin tipo de retorno dentro de otros tipos de declaración soportados ----------

    @Test
    public void testMethodWithoutReturnTypeInInterface() {
        String code = """
               @startuml
               interface Prueba {
                   + method()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testMethodWithoutReturnTypeInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba {
                   + method()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testMethodWithoutReturnTypeInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba {
                   + method()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Métodos sin tipo de retorno definidos fuera de la clase (la clase se declara antes) ----------
    // 'Prueba : + getVariable()' ya está cubierto por testExternalPublicMethodWithoutReturnTypeIsNotReportedAsVariable.

    @Test
    public void testExternalMethodWithoutVisibilityNorReturnType() {
        String code = """
               @startuml
               class Prueba
               Prueba : metodo()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeWithParameters() {
        String code = """
               @startuml
               class Prueba
               Prueba : + calcular(int a, int b)
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeInInterface() {
        String code = """
               @startuml
               interface Prueba
               Prueba : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeInAbstractWithoutClassKeyword() {
        String code = """
               @startuml
               abstract Prueba
               Prueba : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeInAbstractClass() {
        String code = """
               @startuml
               abstract class Prueba
               Prueba : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Métodos sin tipo de retorno definidos fuera de la clase: orden de declaración ----------

    @Test
    public void testExternalMethodWithoutReturnTypeOfUndeclaredClassIsReportedAsClass() {
        String code = """
               @startuml
               Cuenta : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeWithClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : + method()
               class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeWithInterfaceDeclaredAfter() {
        String code = """
               @startuml
               Prueba : + method()
               interface Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeWithAbstractClassDeclaredAfter() {
        String code = """
               @startuml
               Prueba : + method()
               abstract class Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeOfClassWithBody() {
        String code = """
               @startuml
               class Prueba {
                   - saldo : double
               }
               Prueba : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeOfEnumDeclaredBeforeIsIgnored() {
        String code = """
               @startuml
               enum Prueba
               Prueba : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeOfEnumDeclaredAfterIsIgnored() {
        String code = """
               @startuml
               Prueba : + method()
               enum Prueba
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalMethodWithoutReturnTypeOnlyForSupportedKinds() {
        String code = """
               @startuml
               enum Estado
               class Cuenta
               Estado : + method()
               Cuenta : + method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(5, report.getAromas().get(0).line());
    }

    // ---------- Casos que no deben reportarse como métodos sin tipo de retorno ----------
    // '+ getVariable() : int', 'calcular() : double', 'int calcular()' y sus versiones externas ya están cubiertos en 'Casos que no deben reportarse'.

    @Test
    public void testMethodWithVoidReturnTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   + void guardar(String ruta)
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithVoidReturnTypeAfterColonIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   + method() : void
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithGenericReturnTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   + List<String> listar()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithGenericReturnTypeAfterColonIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   + listar() : List<String>
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMethodWithArrayReturnTypeIsNotReported() {
        String code = """
               @startuml
               class Prueba {
                   + int[] ids()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testExternalMethodWithReturnTypeBeforeNameIsNotReported() {
        String code = """
               @startuml
               class Prueba
               Prueba : + int method()
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testVariableWithoutTypeIsNotReportedAsMethod() {
        String code = """
               @startuml
               class Prueba {
                   - nombre
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
    }

    // ---------- Variables sin tipo y métodos sin tipo de retorno en tipos de declaración que la heurística no contempla ----------

    @Test
    public void testMembersWithoutTypeInEnumAreIgnored() {
        String code = """
               @startuml
               enum Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInEntityAreIgnored() {
        String code = """
               @startuml
               entity Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInAnnotationAreIgnored() {
        String code = """
               @startuml
               annotation Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInExceptionAreIgnored() {
        String code = """
               @startuml
               exception Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInMetaclassAreIgnored() {
        String code = """
               @startuml
               metaclass Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInStereotypeAreIgnored() {
        String code = """
               @startuml
               stereotype Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInProtocolAreIgnored() {
        String code = """
               @startuml
               protocol Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testMembersWithoutTypeInStructAreIgnored() {
        String code = """
               @startuml
               struct Prueba {
                   - data
                   + metodo()
               }
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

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

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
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

        assertEquals(1, report.getAromas().size());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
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
    public void testFourSmellsInOneClassAreReportedInOrder() {
        String code = """
               @startuml
               class Cuenta {
                   +saldo
                   alias
                   -pin : int
                   +depositar(monto : double)
                   +getSaldo() : double
               }
               Cuenta : codigo : int
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(6, report.getAromas().size());
        assertEquals("The diagram has public variables.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(1).message());
        assertEquals(3, report.getAromas().get(1).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(2).message());
        assertEquals(4, report.getAromas().get(2).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(3).message());
        assertEquals(4, report.getAromas().get(3).line());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(4).message());
        assertEquals(6, report.getAromas().get(4).line());
        assertEquals("The diagram has variables without visibility.", report.getAromas().get(5).message());
        assertEquals(9, report.getAromas().get(5).line());
    }

    @Test
    public void testSmellsInSeveralClassesWithExternalMembers() {
        String code = """
               @startuml
               class A {
                   - x
               }
               interface B {
                   +calcular()
               }
               enum C {
                   y
                   +listar()
               }
               D : + z
               C : + w
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertEquals(4, report.getAromas().size());
        assertEquals("The diagram has variables without type.", report.getAromas().get(0).message());
        assertEquals(3, report.getAromas().get(0).line());
        assertEquals("The diagram has methods without return type.", report.getAromas().get(1).message());
        assertEquals(6, report.getAromas().get(1).line());
        assertEquals("The diagram has public variables.", report.getAromas().get(2).message());
        assertEquals(12, report.getAromas().get(2).line());
        assertEquals("The diagram has variables without type.", report.getAromas().get(3).message());
        assertEquals(12, report.getAromas().get(3).line());
    }

    @Test
    public void testCleanClassHasNoSmells() {
        String code = """
               @startuml
               class Cuenta {
                   -saldo : double
                   -int pin
                   # alias : List<String>
                   +depositar(monto : double) : void
                   +int getPin()
               }
               Cuenta : - codigo : int
               Cuenta : + getCodigo() : int
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testNoteWithMembersWithoutTypeIsIgnored() {
        String code = """
               @startuml
               class Cuenta {
                   -saldo : double
               }
               note right of Cuenta
                   - alias
                   + calcular()
               end note
               @enduml
               """;
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testSyntaxError() {
        String code = "class Prueba { + saldo }";
        assertThrows(IllegalArgumentException.class, () -> finder.sniff(code));
    }
}