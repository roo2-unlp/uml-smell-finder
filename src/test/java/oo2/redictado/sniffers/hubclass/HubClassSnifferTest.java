package oo2.redictado.sniffers.hubclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import oo2.redictado.UmlSmellFinder;
import oo2.redictado.core.Aroma;
import oo2.redictado.core.AromaReport;
import oo2.redictado.core.SmellFinder;
import oo2.redictado.plantuml.PlantUml;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;

public class HubClassSnifferTest {
    private SmellFinder<DiagramContext> finder;

    @BeforeEach
    public void setUp() {
        finder = new SmellFinder<>(new PlantUml(), new HubClassSniffer());
    }

    @Test
    public void testDiagramaVacio() {
        String code = """
                @startuml
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testUnaSolaClase() {
        String code = """
                @startuml
                class H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testClasesQueNoSeConocen() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testConocidaPorElMinimoEsHub() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C {
                    +obtener() : H
                }
                class D
                class E
                class F
                A ..> H
                B --> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conocen 3 clases.", aroma.message());
    }

    @Test
    public void testConocidaPorUnaMenosQueElMinimo() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                A ..> H
                B --> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testSuperaElMinimoPeroNoLlegaALaMitad() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                class I
                class J
                A --> H
                B o-- H
                C *-- H
                D ..> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testConocidaPorLaMitadEnUnDiagramaGrande() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                class I
                class J
                class K
                A --> H
                B o-- H
                C *-- H
                D ..> H
                E --> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conocen 5 clases.", aroma.message());
    }

    @Test
    public void testVariasReferenciasDesdeUnaClaseCuentanUnaVez() {
        String code = """
                @startuml
                class H
                class A {
                    -principal : H
                    -respaldo : H
                    +convertir(x : H) : H
                }
                class B
                class C
                class D
                class E
                class F
                A --> H
                B ..> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
    }

    @Test
    public void testAsociacionDirigidaCuenta() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                A --> H
                B --> H
                C --> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conocen 3 clases.", aroma.message());
    }

    @Test
    public void testDependenciaCuenta() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                A ..> H
                B ..> H
                C ..> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conocen 3 clases.", aroma.message());
    }

    @Test
    public void test10AgregacionHaciaHCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                A o-- H
                B o-- H
                C o-- H
                @enduml
                """, 3);
    }

    @Test
    public void test11ComposicionHaciaHCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                A *-- H
                B *-- H
                C *-- H
                @enduml
                """, 3);
    }

    @Test
    public void test12TipoDeAtributoCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A {
                    -dato : H
                }
                class B {
                    -dato : H
                }
                class C {
                    -dato : H
                }
                @enduml
                """, 3);
    }

    @Test
    public void test13TipoDeParametroCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A {
                    +procesar(dato : H) : void
                }
                class B {
                    +procesar(dato : H) : void
                }
                class C {
                    +procesar(dato : H) : void
                }
                @enduml
                """, 3);
    }

    @Test
    public void test14TipoDeRetornoCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A {
                    +crear() : H
                }
                class B {
                    +crear() : H
                }
                class C {
                    +crear() : H
                }
                @enduml
                """, 3);
    }

    @Test
    public void test15HerenciaConFlechaNoCuenta() {
        assertNoHub("""
                @startuml
                class H
                class A
                class B
                class C
                H <|-- A
                H <|-- B
                H <|-- C
                @enduml
                """);
    }

    @Test
    public void test16HerenciaConExtendsNoCuenta() {
        assertNoHub("""
                @startuml
                class H
                class A extends H
                class B extends H
                class C extends H
                @enduml
                """);
    }

    @Test
    public void test17ImplementacionDeInterfazNoCuenta() {
        assertNoHub("""
                @startuml
                interface H
                class A implements H
                class B implements H
                class C implements H
                @enduml
                """);
    }

    @Test
    public void test18AutorreferenciaNoCuenta() {
        assertNoHub("""
                @startuml
                class H
                class A
                class B
                class C
                A --> H
                B --> H
                H --> H
                @enduml
                """);
    }

    @Test
    public void test19RelacionesSalientesNoCuentan() {
        assertNoHub("""
                @startuml
                class H
                class A
                class B
                class C
                H --> A
                H --> B
                H --> C
                @enduml
                """);
    }

    @Test
    public void test20ReferenciasDeTiposDistintosDesdeClasesDistintasCuentan() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B {
                    -dato : H
                }
                class C {
                    +procesar(dato : H) : void
                }
                A o-- H
                @enduml
                """, 3);
    }

    @Test
    public void test21VariasFormasDeReferenciaDesdeUnaClaseCuentanUnaVez() {
        assertNoHub("""
                @startuml
                class H
                class A {
                    -dato : H
                    +procesar(dato : H) : H
                }
                class B
                class C
                A --> H
                A o-- H
                A ..> H
                @enduml
                """);
    }

    @Test
    public void test22DetectaVariasHubClassesEnElMismoDiagrama() {
        String code = """
                @startuml
                class H1
                class H2
                class A
                class B
                class C
                class D
                class E
                class F
                A --> H1
                B --> H1
                C --> H1
                D --> H1
                C --> H2
                D --> H2
                E --> H2
                F --> H2
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(2, report.getAromas().size());
        assertEquals("H1 es una Hub Class: la conocen 4 clases.", report.getAromas().get(0).message());
        assertEquals(2, report.getAromas().get(0).line());
        assertEquals("H2 es una Hub Class: la conocen 4 clases.", report.getAromas().get(1).message());
        assertEquals(3, report.getAromas().get(1).line());
    }

    @Test
    public void test23ErrorDeTipeoEnElDiagrama() {
        String code = """
                @startuml
                clas H
                @enduml
                """;

        assertThrows(IllegalArgumentException.class, () -> finder.sniff(code));
    }

    @Test
    public void test24AgregacionConRomboALaDerechaCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                H --o A
                H --o B
                H --o C
                @enduml
                """, 3);
    }

    @Test
    public void test25ComposicionConRomboALaDerechaCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                H --* A
                H --* B
                H --* C
                @enduml
                """, 3);
    }

    @Test
    public void test26RelacionEnAmbasDireccionesCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                A <--> H
                B <--> H
                C <--> H
                @enduml
                """, 3);
    }

    @Test
    public void test27FlechaHaciaLaIzquierdaCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                H <-- A
                H <-- B
                H <-- C
                @enduml
                """, 3);
    }

    @Test
    public void test28DependenciaConFlechaHaciaLaIzquierdaCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                H <.. A
                H <.. B
                H <.. C
                @enduml
                """, 3);
    }

    @Test
    public void test29RelacionesConDireccionIndicadaCuentan() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                A -up-> H
                B -left-> H
                C -down-> H
                @enduml
                """, 3);
    }

    @Test
    public void test30RelacionesConMultiplicidadYEtiquetaCuentan() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                A "1" --> "*" H : usa
                B "1" o-- "*" H : contiene
                C "1" ..> "*" H : depende
                @enduml
                """, 3);
    }

    @Test
    public void test31NombreCitadoYAliasCuentanComoLaClaseDeclarada() {
        String code = """
                @startuml
                class "Hub Central" as H
                class A
                class B
                class C
                A --> H
                B --> "Hub Central"
                C ..> H
                @enduml
                """;

        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("Hub Central es una Hub Class: la conocen 3 clases.", aroma.message());
    }

    @Test
    public void test32MiembrosExternosConTipoHCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A
                class B
                class C
                A : -dato : H
                B : +procesar(dato : H) : void
                C : +obtener() : H
                @enduml
                """, 3);
    }

    @Test
    public void test33TipoHAnidadoEnGenericosCuenta() {
        assertHubDetected("""
                @startuml
                class H
                class A {
                    -datos : List<Map<String, H> >
                }
                class B {
                    +procesar(datos : List<H>) : void
                }
                class C {
                    +obtener() : Map<String, H >
                }
                @enduml
                """, 3);
    }

    @Test
    public void test34MinimoDefinidoPorParametro() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                A ..> H
                B --> H
                @enduml
                """;

        assertHubDetectedWith("HubClassSniffer:minimo=2", code, 2);
    }

    @Test
    public void test35MinimoMasAltoQueLaMitad() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                class I
                class J
                class K
                A --> H
                B o-- H
                C *-- H
                D ..> H
                E --> H
                @enduml
                """;

        assertFalse(sniffWith("HubClassSniffer:minimo=6", code).stinks());
    }

    @Test
    public void test36PorcentajeDefinidoPorParametro() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                class I
                class J
                A --> H
                B o-- H
                C *-- H
                D ..> H
                @enduml
                """;

        assertHubDetectedWith("HubClassSniffer:porcentaje=40", code, 4);
    }

    @Test
    public void test37MinimoYPorcentajeJuntos() {
        String code = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                class I
                class J
                A --> H
                B o-- H
                @enduml
                """;

        assertHubDetectedWith("HubClassSniffer:minimo=2:porcentaje=20", code, 2);
    }

    @Test
    public void test38SinParametrosUsaLaMitadYUnMinimoDe3() {
        String conocidaPor3 = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                A --> H
                B ..> H
                C *-- H
                @enduml
                """;
        String conocidaPor4 = """
                @startuml
                class H
                class A
                class B
                class C
                class D
                class E
                class F
                class G
                A --> H
                B ..> H
                C *-- H
                D o-- H
                @enduml
                """;

        assertFalse(sniffWith("HubClassSniffer", conocidaPor3).stinks());
        assertHubDetectedWith("HubClassSniffer", conocidaPor4, 4);
    }

    @Test
    public void test39ParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> UmlSmellFinder.catalog().sniffers("HubClassSniffer:minimo=0"));
        assertThrows(IllegalArgumentException.class, () -> UmlSmellFinder.catalog().sniffers("HubClassSniffer:porcentaje=101"));
        assertThrows(IllegalArgumentException.class, () -> UmlSmellFinder.catalog().sniffers("HubClassSniffer:porcentaje=-1"));
        assertThrows(IllegalArgumentException.class, () -> UmlSmellFinder.catalog().sniffers("HubClassSniffer:minimo=tres"));
        assertThrows(IllegalArgumentException.class, () -> UmlSmellFinder.catalog().sniffers("HubClassSniffer:minimos=2"));
    }

    @Test
    public void test40ConocidaPorUnaSolaClase() {
        String code = """
                @startuml
                class H
                class A
                class B
                A --> H
                @enduml
                """;

        AromaReport report = sniffWith("HubClassSniffer:minimo=1", code);

        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conoce 1 clase.", aroma.message());
    }

    private AromaReport sniffWith(String spec, String code) {
        return new SmellFinder<>(new PlantUml(), UmlSmellFinder.catalog().sniffers(spec)).sniff(code);
    }

    private void assertHubDetectedWith(String spec, String code, int knownBy) {
        AromaReport report = sniffWith(spec, code);

        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conocen " + knownBy + " clases.", aroma.message());
    }

    private void assertHubDetected(String code, int knownBy) {
        AromaReport report = finder.sniff(code);

        assertTrue(report.stinks());
        assertEquals(1, report.getAromas().size());
        Aroma aroma = report.getAromas().get(0);
        assertEquals("HubClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("H es una Hub Class: la conocen " + knownBy + " clases.", aroma.message());
    }

    private void assertNoHub(String code) {
        AromaReport report = finder.sniff(code);

        assertFalse(report.stinks());
        assertTrue(report.getAromas().isEmpty());
    }
}
