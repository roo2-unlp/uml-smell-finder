package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class ConfiguracionGodClassTest {

    @Test
    public void constructor_ValoresValidos_CreaConfiguracionConEsosValores() {
        ConfiguracionGodClass configuracion = new ConfiguracionGodClass(7, 5, 1.5, 2.5);

        assertEquals(7, configuracion.minimoMetodos());
        assertEquals(5, configuracion.minimoAtributos());
        assertEquals(1.5, configuracion.factorIntercuartilico());
        assertEquals(2.5, configuracion.factorRelativo());
    }

    @Test
    public void constructor_ValoresEnCero_PermiteLimitesNoNegativos() {
        ConfiguracionGodClass configuracion = new ConfiguracionGodClass(0, 0, 0.0, 0.0);

        assertEquals(0, configuracion.minimoMetodos());
        assertEquals(0, configuracion.minimoAtributos());
        assertEquals(0.0, configuracion.factorIntercuartilico());
        assertEquals(0.0, configuracion.factorRelativo());
    }

    @Test
    public void constructor_MinimoMetodosNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(-1, 5, 1.5, 2.0));
    }

    @Test
    public void constructor_MinimoAtributosNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, -1, 1.5, 2.0));
    }

    @Test
    public void constructor_FactorIntercuartilicoNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, -0.1, 2.0));
    }

    @Test
    public void constructor_FactorIntercuartilicoNaN_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, Double.NaN, 2.0));
    }

    @Test
    public void constructor_FactorIntercuartilicoInfinito_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, Double.POSITIVE_INFINITY, 2.0));
    }

    @Test
    public void constructor_FactorRelativoNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, 1.5, -0.1));
    }

    @Test
    public void constructor_FactorRelativoNaN_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, 1.5, Double.NaN));
    }

    @Test
    public void constructor_FactorRelativoInfinito_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, 1.5, Double.POSITIVE_INFINITY));
    }
}
