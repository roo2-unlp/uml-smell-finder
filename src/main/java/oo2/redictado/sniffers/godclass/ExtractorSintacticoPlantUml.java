package oo2.redictado.sniffers.godclass;

import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassDeclarationContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassNameContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassTailContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MethodSignatureContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.StereotypeContext;

class ExtractorSintacticoPlantUml {

    String extraerNombreClase(ClassNameContext ctx) {
        if (ctx.STRING() != null) {
            String textoCrudo = ctx.STRING().getText();
            return textoCrudo.substring(1, textoCrudo.length() - 1);
        }
        return ctx.IDENTIFIER().getText();
    }

    boolean esDeclaracionAnalizable(ClassDeclarationContext ctx) {
        if (!esClaseOAbstracta(ctx)) {
            return false;
        }
        ClassTailContext cola = ctx.classTail();
        if (cola == null) {
            return true;
        }
        return !tieneEstereotipoInterfaz(cola.stereotype());
    }

    String extraerNombreMetodo(MethodSignatureContext ctx) {
        return ctx.IDENTIFIER().getText();
    }

    int contarParametros(MethodSignatureContext ctx) {
        return ctx.paramList() == null ? 0 : ctx.paramList().param().size();
    }

    private boolean esClaseOAbstracta(ClassDeclarationContext ctx) {
        if (ctx.classKind() != null) {
            return ctx.classKind().CLASS() != null;
        }
        return ctx.ABSTRACT() != null;
    }

    private boolean tieneEstereotipoInterfaz(StereotypeContext estereotipo) {
        if (estereotipo == null) {
            return false;
        }
        String textoNormalizado = estereotipo.getText().replaceAll("\\s+", "");
        return "<<interface>>".equalsIgnoreCase(textoNormalizado);
    }
}