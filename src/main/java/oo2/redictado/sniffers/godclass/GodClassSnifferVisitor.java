package oo2.redictado.sniffers.godclass;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import oo2.redictado.plantuml.PlantUmlVisitor;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.BodyItemContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassBodyContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassDeclarationContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassNameContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MemberExternalContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MemberSignatureContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MethodSignatureContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.StereotypeContext;

public class GodClassSnifferVisitor extends PlantUmlVisitor {
    private final EvaluadorGodClass evaluador;
    private final ClasificadorMetodos clasificadorMetodos;
    private final Map<String, ClaseMetricas> metricasPorClase;

    public GodClassSnifferVisitor(EvaluadorGodClass evaluador) {
        super();
        this.evaluador = Objects.requireNonNull(evaluador, "El evaluador no puede ser nulo");
        this.clasificadorMetodos = new ClasificadorMetodos();
        this.metricasPorClase = new LinkedHashMap<>();
    }

    @Override
    public Void visitDiagram(DiagramContext ctx) {
        visitChildren(ctx);
        evaluarDiagrama();
        return null;
    }

    @Override
    public Void visitClassDeclaration(ClassDeclarationContext ctx) {
        String nombreClase = extraerNombreClase(ctx.className());
        ClaseMetricas metricas = obtenerOCrearMetricas(nombreClase);

        if (!esDeclaracionAnalizable(ctx)) {
            metricas.marcarComoExcluida();
            return visitChildren(ctx);
        }

        metricas.marcarComoAnalizable(ctx);
        recolectarMiembrosDelCuerpo(ctx.classTail().classBody(), metricas);
        return visitChildren(ctx);
    }

    @Override
    public Void visitMemberExternal(MemberExternalContext ctx) {
        String nombreClase = extraerNombreClase(ctx.className());
        ClaseMetricas metricas = obtenerOCrearMetricas(nombreClase);
        procesarFirmaDeMiembro(ctx.memberSignature(), metricas);
        return visitChildren(ctx);
    }

    private void evaluarDiagrama() {
        for (ClaseMetricas godClass : evaluador.detectar(metricasPorClase.values())) {
            reportarGodClass(godClass);
        }
    }

    private void reportarGodClass(ClaseMetricas metricas) {
        smell("God Class: " + metricas.getNombreClase(), metricas.getPrimeraDeclaracion());
    }

    private ClaseMetricas obtenerOCrearMetricas(String nombreClase) {
        return metricasPorClase.computeIfAbsent(nombreClase, ClaseMetricas::new);
    }

    private boolean esDeclaracionAnalizable(ClassDeclarationContext ctx) {
        boolean esClaseOAbstracta = ctx.classKind() != null
                ? ctx.classKind().CLASS() != null
                : ctx.ABSTRACT() != null;

        if (!esClaseOAbstracta) {
            return false;
        }

        StereotypeContext estereotipo = ctx.classTail().stereotype();
        if (estereotipo != null && tieneEstereotipoInterfaz(estereotipo)) {
            return false;
        }

        return true;
    }

    private boolean tieneEstereotipoInterfaz(StereotypeContext estereotipo) {
        String textoNormalizado = estereotipo.getText().replaceAll("\\s+", "");
        return "<<interface>>".equalsIgnoreCase(textoNormalizado);
    }

    private void recolectarMiembrosDelCuerpo(ClassBodyContext cuerpo, ClaseMetricas metricas) {
        if (cuerpo == null) {
            return;
        }
        for (BodyItemContext item : cuerpo.bodyItem()) {
            if (item.member() != null) {
                procesarFirmaDeMiembro(item.member().memberSignature(), metricas);
            }
        }
    }

    private void procesarFirmaDeMiembro(MemberSignatureContext firma, ClaseMetricas metricas) {
        if (firma.fieldSignature() != null) {
            metricas.incrementarAtributos();
        } else if (firma.methodSignature() != null) {
            MethodSignatureContext metodo = firma.methodSignature();
            String nombreMetodo = metodo.IDENTIFIER().getText();
            int cantidadParametros = metodo.paramList() == null ? 0 : metodo.paramList().param().size();
            metricas.registrarMetodo(nombreMetodo, cantidadParametros, clasificadorMetodos);
        }
    }

    private String extraerNombreClase(ClassNameContext ctx) {
        if (ctx.STRING() != null) {
            String textoCrudo = ctx.STRING().getText();
            return textoCrudo.substring(1, textoCrudo.length() - 1);
        }
        return ctx.IDENTIFIER().getText();
    }
}