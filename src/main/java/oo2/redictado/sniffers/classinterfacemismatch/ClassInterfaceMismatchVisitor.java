package oo2.redictado.sniffers.classinterfacemismatch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.antlr.v4.runtime.ParserRuleContext;

import oo2.redictado.plantuml.PlantUmlVisitor;
import oo2.redictado.plantuml.antlr4.PlantUmlParser;

// Primero recorre todo el diagrama juntando clases, interfaces y relaciones.
// Recien al final le pide a cada realizacion que controle si la clase cumple la interfaz.
public class ClassInterfaceMismatchVisitor extends PlantUmlVisitor {
    private final Map<String, Clasificador> clasificadores = new LinkedHashMap<>();
    private final Map<String, Realizacion> realizaciones = new LinkedHashMap<>();

    @Override
    public Void visitDiagram(PlantUmlParser.DiagramContext ctx) {
        visitChildren(ctx);
        realizaciones.values().forEach(realizacion -> realizacion.verificar(this));
        return null;
    }

    @Override
    public Void visitClassDeclaration(PlantUmlParser.ClassDeclarationContext ctx) {
        Clasificador clasificador = clasificador(nombreDe(ctx.className()));
        if (esInterfaz(ctx)) {
            clasificador.marcarComoInterfaz();
        }
        if (esAbstracta(ctx)) {
            clasificador.marcarComoAbstracta();
        }
        PlantUmlParser.ClassTailContext cola = ctx.classTail();
        if (cola.extendsClause() != null) {
            cola.extendsClause().typeList().type().forEach(tipo -> clasificador.agregarPadre(clasificador(nombreDe(tipo))));
        }
        if (cola.implementsClause() != null) {
            cola.implementsClause().typeList().type().forEach(tipo ->
                    registrarRealizacion(clasificador.getNombre(), nombreDe(tipo), cola.implementsClause()));
        }
        if (cola.classBody() != null) {
            for (PlantUmlParser.BodyItemContext item : cola.classBody().bodyItem()) {
                PlantUmlParser.MemberContext miembro = item.member();
                if (miembro != null) {
                    agregarOperacion(clasificador, miembro.visibility(), miembro.memberModifier(), miembro.memberSignature());
                }
            }
        }
        return visitChildren(ctx);
    }

    @Override
    public Void visitMemberExternal(PlantUmlParser.MemberExternalContext ctx) {
        agregarOperacion(clasificador(nombreDe(ctx.className())), ctx.visibility(), ctx.memberModifier(), ctx.memberSignature());
        return visitChildren(ctx);
    }

    @Override
    public Void visitRelationship(PlantUmlParser.RelationshipContext ctx) {
        String flecha = ctx.ARROW().getText();
        String izquierda = nombreDe(ctx.relEndpoint(0).className());
        String derecha = nombreDe(ctx.relEndpoint(1).className());
        String padre;
        String hijo;
        // <|-- o <|.. : el padre es el de la izquierda. --|> o ..|> : el de la derecha
        if (flecha.startsWith("<|")) {
            padre = izquierda;
            hijo = derecha;
        } else if (flecha.endsWith("|>")) {
            padre = derecha;
            hijo = izquierda;
        } else {
            return visitChildren(ctx);
        }
        // con puntos es realizacion, con guiones es herencia
        if (flecha.contains(".")) {
            registrarRealizacion(hijo, padre, ctx);
        } else {
            clasificador(hijo).agregarPadre(clasificador(padre));
        }
        return visitChildren(ctx);
    }

    // ---- lo que usan las realizaciones ----

    // la realizacion avisa por aca cada incumplimiento que encuentra
    void reportar(String mensaje, ParserRuleContext donde) {
        smell(mensaje, donde);
    }

    // para el retorno: el visitor es el que conoce todos los tipos del diagrama por nombre
    boolean esSubtipo(String tipo, String posiblePadre) {
        Clasificador clasificador = clasificadores.get(tipo);
        return clasificador != null && clasificador.esSubtipoDe(posiblePadre);
    }

    // ---- recoleccion ----

    private Clasificador clasificador(String nombre) {
        return clasificadores.computeIfAbsent(nombre, Clasificador::new);
    }

    private void registrarRealizacion(String clase, String interfaz, ParserRuleContext dondeSeDeclara) {
        realizaciones.putIfAbsent(clase + " -> " + interfaz,
                new Realizacion(clasificador(clase), clasificador(interfaz), dondeSeDeclara));
    }

    private void agregarOperacion(Clasificador clasificador, PlantUmlParser.VisibilityContext visibilidad,
            List<PlantUmlParser.MemberModifierContext> modificadores, PlantUmlParser.MemberSignatureContext firma) {
        PlantUmlParser.MethodSignatureContext metodo = firma.methodSignature();
        if (metodo == null) {
            return; // si es un atributo no nos interesa
        }
        List<Parametro> parametros = new ArrayList<>();
        if (metodo.paramList() != null) {
            metodo.paramList().param().forEach(param -> parametros.add(new Parametro(
                    param.IDENTIFIER().getText(), param.type() == null ? null : param.type().getText())));
        }
        clasificador.agregarOperacion(new Operacion(
                metodo.IDENTIFIER().getText(),
                parametros,
                tipoDeRetorno(metodo),
                visibilidad == null ? null : visibilidad.getText(),
                modificadores.stream().anyMatch(m -> m.STATIC_MOD() != null),
                modificadores.stream().anyMatch(m -> m.ABSTRACT_MOD() != null),
                metodo));
    }

    // puede venir como nombre() : Tipo o como Tipo nombre()
    private String tipoDeRetorno(PlantUmlParser.MethodSignatureContext metodo) {
        if (metodo.COLON() != null) {
            return metodo.type(metodo.type().size() - 1).getText();
        }
        return metodo.type().isEmpty() ? null : metodo.type(0).getText();
    }

    private boolean esInterfaz(PlantUmlParser.ClassDeclarationContext ctx) {
        if (ctx.classKind() != null && ctx.classKind().INTERFACE() != null) {
            return true;
        }
        PlantUmlParser.StereotypeContext estereotipo = ctx.classTail().stereotype();
        return estereotipo != null && estereotipo.getText().toLowerCase().contains("interface");
    }

    private boolean esAbstracta(PlantUmlParser.ClassDeclarationContext ctx) {
        return ctx.ABSTRACT() != null || ctx.classModifier().stream().anyMatch(m -> m.ABSTRACT() != null);
    }

    private String nombreDe(PlantUmlParser.ClassNameContext ctx) {
        return ctx.getText().replace("\"", "");
    }

    private String nombreDe(PlantUmlParser.TypeContext ctx) {
        return ctx.IDENTIFIER().getText();
    }
}
