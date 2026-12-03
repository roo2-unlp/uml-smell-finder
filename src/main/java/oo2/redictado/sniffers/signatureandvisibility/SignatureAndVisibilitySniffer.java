package oo2.redictado.sniffers.signatureandvisibility;

import oo2.redictado.plantuml.PlantUmlSniffer;
import oo2.redictado.plantuml.PlantUmlVisitor;

/**
 * Sniffer that detects public variables, variables without visibility,
 * variables without type and methods without return type.
 */
public class SignatureAndVisibilitySniffer extends PlantUmlSniffer {
    @Override
    protected PlantUmlVisitor createVisitor() {
        return new SignatureAndVisibilitySnifferVisitor() {};
    }
}