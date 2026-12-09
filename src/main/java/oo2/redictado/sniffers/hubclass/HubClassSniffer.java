package oo2.redictado.sniffers.hubclass;

import oo2.redictado.core.SnifferParams;
import oo2.redictado.plantuml.PlantUmlSniffer;
import oo2.redictado.plantuml.PlantUmlVisitor;

/**
 * Sniffer que detecta clases conocidas por muchas otras clases del diagrama (Hub Class).
 */
public class HubClassSniffer extends PlantUmlSniffer {
    public static final int DEFAULT_MINIMUM = 3;
    public static final int DEFAULT_PERCENTAGE = 50;

    private final int minimum;
    private final int percentage;

    public HubClassSniffer() {
        this(DEFAULT_MINIMUM, DEFAULT_PERCENTAGE);
    }

    public HubClassSniffer(SnifferParams params) {
        this(
                params.getInt("minimo", DEFAULT_MINIMUM),
                params.getInt("porcentaje", DEFAULT_PERCENTAGE)
        );
    }

    public HubClassSniffer(int minimum, int percentage) {
        if (minimum < 1) {
            throw new IllegalArgumentException("minimo tiene que ser al menos 1, no " + minimum);
        }
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("porcentaje tiene que estar entre 0 y 100, no " + percentage);
        }
        this.minimum = minimum;
        this.percentage = percentage;
    }

    @Override
    protected PlantUmlVisitor createVisitor() {
        return new HubClassSnifferVisitor(minimum, percentage);
    }
}
