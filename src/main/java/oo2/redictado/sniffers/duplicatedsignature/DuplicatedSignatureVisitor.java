package oo2.redictado.sniffers.duplicatedsignature;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.antlr.v4.runtime.ParserRuleContext;

import oo2.redictado.plantuml.PlantUmlVisitor;
import oo2.redictado.plantuml.antlr4.PlantUmlParser;

/**
 * Reporta un aroma cuando subclases de una misma superclase declaran un método
 * con la misma firma y la superclase no declara ese método.
 *
 * El visitor guarda las clases, las superclases y los métodos mientras recorre
 * el diagrama. Busca las firmas duplicadas al final del recorrido. Espera al
 * final porque una flecha de herencia puede aparecer antes que las clases.
 *
 * El visitor guarda las clases y las firmas como texto (String). Dos firmas son
 * iguales si su texto es igual.
 */
public class DuplicatedSignatureVisitor extends PlantUmlVisitor {

    // Superclases de cada clase.
    // Ejemplo: "Auto" -> {"Vehiculo"}
    private final Map<String, Set<String>> superclasesDeCadaClase = new LinkedHashMap<>();

    // Métodos de cada clase. La clave es la firma y el valor es el nodo del
    // método en el árbol. El nodo da la línea del aroma.
    // Ejemplo: "Auto" -> {"arrancarMotor() : void" -> nodo}
    private final Map<String, Map<String, ParserRuleContext>> metodosDeCadaClase = new LinkedHashMap<>();

    // Nombres de las interfaces del diagrama. El sniffer no las analiza.
    // Ejemplo: {"Conducible"}
    private final Set<String> interfaces = new HashSet<>();

    // Clase que el visitor recorre en este momento.
    private String claseActual;

    @Override
    public Void visitDiagram(PlantUmlParser.DiagramContext ctx) {
        visitChildren(ctx);
        this.buscarFirmasDuplicadas();
        return null;
    }

    // class Auto extends Vehiculo { ... }
    @Override
    public Void visitClassDeclaration(PlantUmlParser.ClassDeclarationContext ctx) {
        this.claseActual = this.nombre(ctx.className());
        if (this.esInterfaz(ctx)) {
            this.interfaces.add(this.claseActual);
        }

        PlantUmlParser.ExtendsClauseContext extendsClause = ctx.classTail().extendsClause();
        if (extendsClause != null) {
            for (PlantUmlParser.TypeContext superclase : extendsClause.typeList().type()) {
                this.agregarSuperclase(this.claseActual, superclase.IDENTIFIER().getText());
            }
        }
        return visitChildren(ctx);
    }

    // interface Conducible o class Conducible <<interface>>
    private boolean esInterfaz(PlantUmlParser.ClassDeclarationContext ctx) {
        if (ctx.classKind() != null && ctx.classKind().INTERFACE() != null) {
            return true;
        }
        PlantUmlParser.StereotypeContext estereotipo = ctx.classTail().stereotype();
        return estereotipo != null && estereotipo.getText().equals("<<interface>>");
    }

    // Auto : +arrancarMotor() : void
    @Override
    public Void visitMemberExternal(PlantUmlParser.MemberExternalContext ctx) {
        this.claseActual = this.nombre(ctx.className());
        return visitChildren(ctx);
    }

    // +arrancarMotor() : void
    @Override
    public Void visitMethodSignature(PlantUmlParser.MethodSignatureContext ctx) {
        String firma = this.firma(ctx);

        if (!this.metodosDeCadaClase.containsKey(this.claseActual)) {
            this.metodosDeCadaClase.put(this.claseActual, new LinkedHashMap<>());
        }
        Map<String, ParserRuleContext> metodosDeLaClase = this.metodosDeCadaClase.get(this.claseActual);

        // Si la clase declara la misma firma dos veces, el visitor guarda solo el
        // primer método.
        if (!metodosDeLaClase.containsKey(firma)) {
            metodosDeLaClase.put(firma, ctx);
        }
        return null;
    }

    @Override
    public Void visitRelationship(PlantUmlParser.RelationshipContext ctx) {
        String flecha = ctx.ARROW().getText();
        String izquierda = this.nombre(ctx.relEndpoint(0).className());
        String derecha = this.nombre(ctx.relEndpoint(1).className());

        boolean superclaseALaIzquierda = flecha.startsWith("<|") && flecha.endsWith("-");
        boolean superclaseALaDerecha = flecha.startsWith("-") && flecha.endsWith("|>");

        if (superclaseALaIzquierda) {
            this.agregarSuperclase(derecha, izquierda);
        } else if (superclaseALaDerecha) {
            this.agregarSuperclase(izquierda, derecha);
        }
        return null;
    }

    private void agregarSuperclase(String subclase, String superclase) {
        if (!this.superclasesDeCadaClase.containsKey(subclase)) {
            this.superclasesDeCadaClase.put(subclase, new LinkedHashSet<>());
        }
        this.superclasesDeCadaClase.get(subclase).add(superclase);
    }

    /**
     * Devuelve la firma del método como texto.
     * Ejemplo: "cargarCombustible(Real) : Real"
     *
     * La firma tiene el nombre, los tipos de los parámetros y el tipo de retorno.
     * No tiene los nombres de los parámetros ni la visibilidad. Si el método no
     * tiene tipo de retorno, la firma usa "void".
     */
    private String firma(PlantUmlParser.MethodSignatureContext ctx) {
        String nombre = ctx.IDENTIFIER().getText();

        List<String> tipos = new ArrayList<>();
        if (ctx.paramList() != null) {
            for (PlantUmlParser.ParamContext parametro : ctx.paramList().param()) {
                tipos.add(this.tipo(parametro));
            }
        }

        String retorno = "void";
        if (!ctx.type().isEmpty()) {
            int ultimo = ctx.type().size() - 1;
            retorno = ctx.type(ultimo).getText();
        }

        return nombre + "(" + String.join(", ", tipos) + ") : " + retorno;
    }

    private String tipo(PlantUmlParser.ParamContext parametro) {
        // En cargar(Real), la gramática lee "Real" como el nombre del parámetro.
        // En ese caso, el visitor usa ese nombre como el tipo.
        if (parametro.type() != null) {
            return parametro.type().getText();
        }
        return parametro.IDENTIFIER().getText();
    }

    // Devuelve el nombre de la clase sin comillas.
    // Ejemplo: "Cuenta Corriente" -> Cuenta Corriente
    private String nombre(PlantUmlParser.ClassNameContext ctx) {
        return ctx.getText().replace("\"", "");
    }

    private void buscarFirmasDuplicadas() {
        Map<String, List<String>> subclasesDeCadaSuperclase = this.subclasesPorSuperclase();
        for (String superclase : subclasesDeCadaSuperclase.keySet()) {
            List<String> subclases = subclasesDeCadaSuperclase.get(superclase);
            this.compararSubclases(superclase, subclases);
        }
    }

    /**
     * Devuelve las subclases de cada superclase. Para eso, invierte el mapa de
     * superclases.
     * Ejemplo: {"Auto" -> {"Vehiculo"}, "Moto" -> {"Vehiculo"}}
     * pasa a {"Vehiculo" -> ["Auto", "Moto"]}
     *
     * Una clase con más de una superclase no cuenta como subclase. Una interfaz
     * no cuenta como subclase ni como superclase.
     */
    private Map<String, List<String>> subclasesPorSuperclase() {
        Map<String, List<String>> subclasesDeCadaSuperclase = new LinkedHashMap<>();
        for (String clase : this.superclasesDeCadaClase.keySet()) {
            Set<String> superclasesDeLaClase = this.superclasesDeCadaClase.get(clase);
            if (superclasesDeLaClase.size() != 1) {
                continue;
            }
            String unicaSuperclase = superclasesDeLaClase.iterator().next();
            if (this.interfaces.contains(clase) || this.interfaces.contains(unicaSuperclase)) {
                continue;
            }

            if (!subclasesDeCadaSuperclase.containsKey(unicaSuperclase)) {
                subclasesDeCadaSuperclase.put(unicaSuperclase, new ArrayList<>());
            }
            subclasesDeCadaSuperclase.get(unicaSuperclase).add(clase);
        }
        return subclasesDeCadaSuperclase;
    }

    /**
     * Revisa cada firma de las subclases una sola vez. Reporta un aroma si dos o
     * más subclases declaran un método con esa firma y la superclase no lo declara.
     */
    private void compararSubclases(String superclase, List<String> subclases) {
        Set<String> firmasRevisadas = new HashSet<>();
        for (String subclase : subclases) {
            for (String firma : this.metodosDe(subclase).keySet()) {
                if (firmasRevisadas.contains(firma)) {
                    continue;
                }
                firmasRevisadas.add(firma);

                List<String> conLaFirma = this.subclasesConLaFirma(subclases, firma);
                boolean hayDuplicado = conLaFirma.size() >= 2;
                if (hayDuplicado && !this.superclaseTieneLaFirma(superclase, firma)) {
                    this.reportar(superclase, firma, conLaFirma);
                }
            }
        }
    }

    // Devuelve las subclases que declaran un método con la firma.
    // containsKey compara el texto de las firmas.
    private List<String> subclasesConLaFirma(List<String> subclases, String firma) {
        List<String> resultado = new ArrayList<>();
        for (String subclase : subclases) {
            if (this.metodosDe(subclase).containsKey(firma)) {
                resultado.add(subclase);
            }
        }
        return resultado;
    }

    private boolean superclaseTieneLaFirma(String superclase, String firma) {
        return this.metodosDe(superclase).containsKey(firma);
    }

    // Reporta el aroma en la línea del método de la primera subclase.
    private void reportar(String superclase, String firma, List<String> conLaFirma) {
        String mensaje = "Firma duplicada: " + firma + " en " + this.enumerar(conLaFirma)
                + ", y no está en " + superclase;
        ParserRuleContext lugar = this.metodosDe(conLaFirma.get(0)).get(firma);
        this.smell(mensaje, lugar);
    }

    // Devuelve un mapa vacío si la clase no tiene métodos.
    private Map<String, ParserRuleContext> metodosDe(String clase) {
        return this.metodosDeCadaClase.getOrDefault(clase, Map.of());
    }

    /**
     * Une los nombres en un texto.
     * Ejemplo: ["Auto", "Moto", "Camion"] -> "Auto, Moto y Camion"
     */
    private String enumerar(List<String> nombres) {
        int ultimo = nombres.size() - 1;
        return String.join(", ", nombres.subList(0, ultimo)) + " y " + nombres.get(ultimo);
    }
}
