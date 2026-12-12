package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import oo2.redictado.core.Aroma;
import oo2.redictado.core.AromaReport;
import oo2.redictado.core.SmellFinder;
import oo2.redictado.core.SnifferParams;
import oo2.redictado.plantuml.PlantUml;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;

public class GodClassSnifferTest {

    private static final Path DIRECTORIO_RECURSOS = Path.of("src/test/resources/godclass");

    private SmellFinder<DiagramContext> buscador;

    @BeforeEach
    public void setUp() {
        buscador = new SmellFinder<>(new PlantUml(), new GodClassSniffer());
    }

    private String leerDiagrama(String nombreArchivo) throws IOException {
        return Files.readString(DIRECTORIO_RECURSOS.resolve(nombreArchivo));
    }

    @Test
    public void sniff_CincoClasesConUnicaGodClass_ReportaAromaGodClass() throws IOException {
        String diagrama = leerDiagrama("tc12_n_5_unica_god_class.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("God Class: Escuela", aroma.message());
    }

    @Test
    public void sniff_VariasClasesGrandesPeroSoloUnaSuperaCercaDeTukey_ReportaSoloLaClaseSuperior() throws IOException {
        String diagrama = leerDiagrama("tc13_varias_grandes_una_superior.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("God Class: Escuela", aroma.message());
    }

    @Test
    public void sniff_DosGodClassesAnomalas_ReportaAmbasClasesEnOrdenDeDeclaracion() throws IOException {
        String diagrama = leerDiagrama("tc14_dos_god_classes.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(2, reporte.getAromas().size());

        Aroma primerAroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", primerAroma.name());
        assertEquals(2, primerAroma.line());
        assertEquals("God Class: Escuela", primerAroma.message());

        Aroma segundoAroma = reporte.getAromas().get(1);
        assertEquals("GodClassSniffer", segundoAroma.name());
        assertEquals(20, segundoAroma.line());
        assertEquals("God Class: Secretaria", segundoAroma.message());
    }

    @Test
    public void sniff_ConMinimoPersonalizadoMasBajo_ReportaAromaGodClass() throws IOException {
        SnifferParams parametros = new SnifferParams(Map.of(
                "minimoMetodos", "6",
                "minimoAtributos", "4",
                "factorIntercuartilico", "1.5"
        ));
        SmellFinder<DiagramContext> buscadorPersonalizado = new SmellFinder<>(
                new PlantUml(),
                new GodClassSniffer(parametros)
        );
        assertTrue(parametros.unused().isEmpty());
        String diagrama = leerDiagrama("tc10_piso_estricto.puml");

        AromaReport reporte = buscadorPersonalizado.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        assertEquals("God Class: Escuela", reporte.getAromas().getFirst().message());
    }

    @Test
    public void sniff_ClaseEnLimiteYFactorIntercuartilicoMenorPorParametro_ReportaAromaGodClass() throws IOException {
        SnifferParams parametros = new SnifferParams(Map.of("factorIntercuartilico", "1.0"));
        SmellFinder<DiagramContext> buscadorPersonalizado = new SmellFinder<>(
                new PlantUml(),
                new GodClassSniffer(parametros)
        );
        String diagrama = leerDiagrama("tc11_cerca_tukey_exacta.puml");

        AromaReport reporte = buscadorPersonalizado.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("God Class: Escuela", aroma.message());
    }

    @Test
    public void sniff_DiagramaVacio_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc01_vacio.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_DiagramaConSintaxisCorrupta_LanzaIllegalArgumentException() throws IOException {
        String diagrama = leerDiagrama("tc02_sintaxis_corrupta.puml");

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> buscador.sniff(diagrama)
        );
        assertEquals("Syntax error", excepcion.getMessage());
    }

    @Test
    public void sniff_UnicaClaseVacia_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc03_clase_vacia.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_CuatroClasesConUnaClaseGrande_ReportaAromaGodClassConLeaveOneOut() throws IOException {
        String diagrama = leerDiagrama("tc04_n_menor_5_clase_grande.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("God Class: Escuela", aroma.message());
    }

    @Test
    public void sniff_CuatroClasesAnalizablesConTiposExcluidos_ReportaSoloLaGodClassAnalizableConLeaveOneOut() throws IOException {
        String diagrama = leerDiagrama("tc05_n_menor_5_tipos_excluidos.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", aroma.name());
        assertEquals(13, aroma.line());
        assertEquals("God Class: Escuela", aroma.message());
    }

    @Test
    public void sniff_RangoIntercuartilicoCeroConClaseDebajoDelUmbralMinimo_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc06_iqr_cero_piso.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_DataClassSoloConConstructorGettersYSetters_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc07_data_class.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_ClaseQueSuperaSoloUmbralDeMetodos_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc08_solo_nom.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_ClaseQueSuperaSoloUmbralDeAtributos_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc09_solo_noa.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_ClaseConValoresIgualesAlUmbralMinimo_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc10_piso_estricto.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_ClaseConValoresIgualesALaCercaDeTukeyExacta_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc11_cerca_tukey_exacta.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_ClaseConRelacionesSalientesEtiquetadasEnElMinimoDeAtributos_NoCuentaRelacionesComoAtributos() throws IOException {
        String diagrama = leerDiagrama("tc15_relaciones_no_cuentan_noa.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_UnicaClaseAnalizableGrandeConTiposExcluidos_RetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc16_unica_clase_analizable_con_excluidos.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_TresClasesAnalizablesYTiposExcluidosPequenos_NoSesganLaMedianaYRetornaSinAromas() throws IOException {
        String diagrama = leerDiagrama("tc17_excluidos_pequenos_no_sesgan_mediana.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertFalse(reporte.stinks());
        assertTrue(reporte.getAromas().isEmpty());
    }

    @Test
    public void sniff_DosClasesConUnaGodClass_ReportaAromaConLeaveOneOut() throws IOException {
        String diagrama = leerDiagrama("tc18_n_2_unica_god_class.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("GodClassSniffer", aroma.name());
        assertEquals(2, aroma.line());
        assertEquals("God Class: Escuela", aroma.message());
    }

    @Test
    public void sniff_ClaseConMiembrosDeclaradosFueraDelCuerpo_ContabilizaMiembrosExternosYReportaAroma() throws IOException {
        String diagrama = leerDiagrama("tc19_miembros_fuera_del_cuerpo.puml");

        AromaReport reporte = buscador.sniff(diagrama);

        assertTrue(reporte.stinks());
        assertEquals(1, reporte.getAromas().size());
        Aroma aroma = reporte.getAromas().getFirst();
        assertEquals("God Class: Escuela", aroma.message());
        assertEquals(2, aroma.line());
    }

    @Test
    public void sniff_FactorRelativoMayorConfiguradoConSnifferParams_EvitaReporteQueOcurriaConFactorPorDefecto() throws IOException {
        String diagrama = leerDiagrama("tc20_factor_relativo_leave_one_out.puml");

        AromaReport reportePorDefecto = buscador.sniff(diagrama);
        assertTrue(reportePorDefecto.stinks());
        assertEquals(1, reportePorDefecto.getAromas().size());
        assertEquals("God Class: Escuela", reportePorDefecto.getAromas().getFirst().message());

        SnifferParams parametros = new SnifferParams(Map.of("factorRelativo", "2.5"));
        SmellFinder<DiagramContext> buscadorConservador = new SmellFinder<>(
                new PlantUml(),
                new GodClassSniffer(parametros)
        );
        assertTrue(parametros.unused().isEmpty());

        AromaReport reporteConservador = buscadorConservador.sniff(diagrama);
        assertFalse(reporteConservador.stinks());
        assertTrue(reporteConservador.getAromas().isEmpty());
    }
}
