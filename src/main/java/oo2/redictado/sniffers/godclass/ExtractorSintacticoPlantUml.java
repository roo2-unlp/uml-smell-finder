package oo2.redictado.sniffers.godclass;

import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassDeclarationContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassNameContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassTailContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MethodSignatureContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.StereotypeContext;

class ExtractorSintacticoPlantUml {

    String extraerNombreClase(ClassNameContext nombreDeClase) {
        if (nombreDeClase.STRING() != null) {
            String textoCrudo = nombreDeClase.STRING().getText();
            return textoCrudo.substring(1, textoCrudo.length() - 1);
        }
        return nombreDeClase.IDENTIFIER().getText();
    }

    boolean esDeclaracionAnalizable(ClassDeclarationContext declaracion) {
        if (!esClaseOAbstracta(declaracion)) {
            return false;
        }
        ClassTailContext detalleDeDeclaracion = declaracion.classTail();
        if (detalleDeDeclaracion == null) {
            return true;
        }
        return !tieneEstereotipoInterfaz(detalleDeDeclaracion.stereotype());
    }

    String extraerNombreMetodo(MethodSignatureContext firmaDeMetodo) {
        return firmaDeMetodo.IDENTIFIER().getText();
    }

    int contarParametros(MethodSignatureContext firmaDeMetodo) {
        return firmaDeMetodo.paramList() == null ? 0 : firmaDeMetodo.paramList().param().size();
    }

    private boolean esClaseOAbstracta(ClassDeclarationContext declaracion) {
        if (declaracion.classKind() != null) {
            return declaracion.classKind().CLASS() != null;
        }
        return declaracion.ABSTRACT() != null;
    }

    private boolean tieneEstereotipoInterfaz(StereotypeContext estereotipo) {
        if (estereotipo == null) {
            return false;
        }
        String textoNormalizado = estereotipo.getText().replaceAll("\\s+", "");
        return "<<interface>>".equalsIgnoreCase(textoNormalizado);
    }
}