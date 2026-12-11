package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class ConfiguracionGodClassTest {

    @Test
    public void constructor_ValoresValidos_CreaConfiguracionConEsosValores() {
        ConfiguracionGodClass config = new ConfiguracionGodClass(7, 5, 1.5, 2.5);

        assertEquals(7, config.minimoMetodos());
        assertEquals(5, config.minimoAtributos());
        assertEquals(1.5, config.factorIqr());
        assertEquals(2.5, config.factorRelativo());
    }

    @Test
    public void constructor_ValoresEnCero_PermiteLimitesNoNegativos() {
        ConfiguracionGodClass config = new ConfiguracionGodClass(0, 0, 0.0, 0.0);

        assertEquals(0, config.minimoMetodos());
        assertEquals(0, config.minimoAtributos());
        assertEquals(0.0, config.factorIqr());
        assertEquals(0.0, config.factorRelativo());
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
    public void constructor_FactorIqrNegativo_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, -0.1, 2.0));
    }

    @Test
    public void constructor_FactorIqrNaN_LanzaIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ConfiguracionGodClass(7, 5, Double.NaN, 2.0));
    }

    @Test
    public void constructor_FactorIqrInfinito_LanzaIllegalArgumentException() {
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
