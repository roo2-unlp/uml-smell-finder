package oo2.redictado.sniffers.godclass;

public record ConfiguracionGodClass(
        int minimoMetodos,
        int minimoAtributos,
        double factorIqr,
        double factorRelativo
) {
    public ConfiguracionGodClass {
        if (minimoMetodos < 0) {
            throw new IllegalArgumentException("minimoMetodos no puede ser negativo: " + minimoMetodos);
        }
        if (minimoAtributos < 0) {
            throw new IllegalArgumentException("minimoAtributos no puede ser negativo: " + minimoAtributos);
        }
        if (!Double.isFinite(factorIqr) || factorIqr < 0) {
            throw new IllegalArgumentException("factorIqr no puede ser negativo, infinito ni NaN: " + factorIqr);
        }
        if (!Double.isFinite(factorRelativo) || factorRelativo < 0) {
            throw new IllegalArgumentException("factorRelativo no puede ser negativo, infinito ni NaN: " + factorRelativo);
        }
    }
}
