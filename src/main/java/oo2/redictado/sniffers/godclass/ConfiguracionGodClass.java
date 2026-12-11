package oo2.redictado.sniffers.godclass;

public record ConfiguracionGodClass(
        int minimoClases,
        int minimoMetodos,
        int minimoAtributos,
        double factorIqr
) {
    public ConfiguracionGodClass {
        if (minimoClases < 0) {
            throw new IllegalArgumentException("minimoClases no puede ser negativo: " + minimoClases);
        }
        if (minimoMetodos < 0) {
            throw new IllegalArgumentException("minimoMetodos no puede ser negativo: " + minimoMetodos);
        }
        if (minimoAtributos < 0) {
            throw new IllegalArgumentException("minimoAtributos no puede ser negativo: " + minimoAtributos);
        }
        if (Double.isNaN(factorIqr) || factorIqr < 0) {
            throw new IllegalArgumentException("factorIqr no puede ser negativo ni NaN: " + factorIqr);
        }
    }
}
