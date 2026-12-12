package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.antlr.v4.runtime.ParserRuleContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MetricasDeClaseTest {

    private MetricasDeClase metricas;
    private ClasificadorMetodos clasificador;

    @BeforeEach
    public void setUp() {
        metricas = new MetricasDeClase("Escuela");
        clasificador = new ClasificadorMetodos();
    }

    @Test
    public void estadoInicial_RecienCreada_NoEsAnalizableYSinDeclaracion() {
        assertFalse(metricas.esAnalizable());
        assertNull(metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoAnalizable_DesdePendienteConDeclaracionValida_TransicionaAAnalizable() {
        ParserRuleContext primeraDeclaracion = new ParserRuleContext();

        metricas.marcarComoAnalizable(primeraDeclaracion);

        assertTrue(metricas.esAnalizable());
        assertSame(primeraDeclaracion, metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoAnalizable_DesdePendienteConDeclaracionNula_PermanecePendiente() {
        metricas.marcarComoAnalizable(null);

        assertFalse(metricas.esAnalizable());
        assertNull(metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoAnalizable_RedeclaracionEnEstadoAnalizable_EsIdempotenteYConservaPrimeraDeclaracion() {
        ParserRuleContext primeraDeclaracion = new ParserRuleContext();
        ParserRuleContext segundaDeclaracion = new ParserRuleContext();

        metricas.marcarComoAnalizable(primeraDeclaracion);
        metricas.marcarComoAnalizable(segundaDeclaracion);

        assertTrue(metricas.esAnalizable());
        assertSame(primeraDeclaracion, metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoExcluido_DesdePendiente_TransicionaAExcluido() {
        metricas.marcarComoExcluido();

        assertFalse(metricas.esAnalizable());
        assertNull(metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoExcluido_DesdeAnalizable_TransicionaAExcluido() {
        metricas.marcarComoAnalizable(new ParserRuleContext());

        metricas.marcarComoExcluido();

        assertFalse(metricas.esAnalizable());
        assertNull(metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoAnalizable_DesdeExcluido_EsEstadoAbsorbenteYNoAlteraEstado() {
        metricas.marcarComoExcluido();

        metricas.marcarComoAnalizable(new ParserRuleContext());

        assertFalse(metricas.esAnalizable());
        assertNull(metricas.getPrimeraDeclaracion());
    }

    @Test
    public void marcarComoExcluido_DesdeExcluido_EsIdempotente() {
        metricas.marcarComoExcluido();
        metricas.marcarComoExcluido();

        assertFalse(metricas.esAnalizable());
        assertNull(metricas.getPrimeraDeclaracion());
    }

    @Test
    public void registrarMetodo_MezclaDeComportamientoConstructorYAccesores_SoloIncrementaComportamiento() {
        metricas.registrarMetodo("Escuela", 1, clasificador);
        metricas.registrarMetodo("getNombre", 0, clasificador);
        metricas.registrarMetodo("isAbierta", 0, clasificador);
        metricas.registrarMetodo("setNombre", 1, clasificador);
        metricas.registrarMetodo("inscribirAlumno", 2, clasificador);
        metricas.registrarMetodo("calcularPromedioGeneral", 0, clasificador);

        assertEquals(2, metricas.getCantidadMetodosComportamiento());
    }

    @Test
    public void superaAmbosUmbrales_SuperaEstrictamenteMetodosYAtributos_RetornaTrue() {
        registrarMetodosDeComportamiento(8);
        registrarAtributos(6);

        assertTrue(metricas.superaAmbosUmbrales(7.0, 5.0));
        assertTrue(metricas.superaAmbosUmbrales(7.5, 5.125));
    }

    @Test
    public void superaAmbosUmbrales_ValoresIgualesALosUmbrales_RetornaFalsePorDesigualdadEstricta() {
        registrarMetodosDeComportamiento(7);
        registrarAtributos(5);

        assertFalse(metricas.superaAmbosUmbrales(7.0, 5.0));
        assertFalse(metricas.superaAmbosUmbrales(7.0, 4.0));
        assertFalse(metricas.superaAmbosUmbrales(6.0, 5.0));
    }

    @Test
    public void superaAmbosUmbrales_SuperaSoloMetodos_RetornaFalse() {
        registrarMetodosDeComportamiento(10);
        registrarAtributos(3);

        assertFalse(metricas.superaAmbosUmbrales(7.0, 5.0));
    }

    @Test
    public void superaAmbosUmbrales_SuperaSoloAtributos_RetornaFalse() {
        registrarMetodosDeComportamiento(3);
        registrarAtributos(10);

        assertFalse(metricas.superaAmbosUmbrales(7.0, 5.0));
    }

    private void registrarMetodosDeComportamiento(int cantidad) {
        for (int indice = 0; indice < cantidad; indice++) {
            metricas.registrarMetodo("operacion" + indice, 0, clasificador);
        }
    }

    private void registrarAtributos(int cantidad) {
        for (int indice = 0; indice < cantidad; indice++) {
            metricas.registrarAtributo();
        }
    }
}
