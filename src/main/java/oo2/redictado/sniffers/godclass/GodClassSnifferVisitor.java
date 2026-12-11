package oo2.redictado.sniffers.godclass;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import oo2.redictado.plantuml.PlantUmlVisitor;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassDeclarationContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.FieldSignatureContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MemberExternalContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MethodSignatureContext;

public class GodClassSnifferVisitor extends PlantUmlVisitor {
    private final EvaluadorGodClass evaluador;
    private final ClasificadorMetodos clasificadorMetodos;
    private final ExtractorSintacticoPlantUml extractorAst;
    private final Map<String, ClaseMetricas> metricasPorClase;

    private ClaseMetricas claseActual;

    public GodClassSnifferVisitor(EvaluadorGodClass evaluador) {
        super();
        this.evaluador = Objects.requireNonNull(evaluador, "El evaluador no puede ser nulo");
        this.clasificadorMetodos = new ClasificadorMetodos();
        this.extractorAst = new ExtractorSintacticoPlantUml();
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
        String nombreClase = extractorAst.extraerNombreClase(ctx.className());
        ClaseMetricas metricas = obtenerOCrearMetricas(nombreClase);

        ClaseMetricas claseAnterior = this.claseActual;
        try {
            if (extractorAst.esDeclaracionAnalizable(ctx)) {
                metricas.marcarComoAnalizable(ctx);
                this.claseActual = metricas;
            } else {
                metricas.marcarComoExcluida();
                this.claseActual = null;
            }
            return visitChildren(ctx);
        } finally {
            this.claseActual = claseAnterior;
        }
    }

    @Override
    public Void visitMemberExternal(MemberExternalContext ctx) {
        String nombreClase = extractorAst.extraerNombreClase(ctx.className());
        ClaseMetricas metricas = obtenerOCrearMetricas(nombreClase);

        ClaseMetricas claseAnterior = this.claseActual;
        try {
            this.claseActual = metricas;
            return visitChildren(ctx);
        } finally {
            this.claseActual = claseAnterior;
        }
    }

    @Override
    public Void visitFieldSignature(FieldSignatureContext ctx) {
        if (claseActual != null) {
            claseActual.incrementarAtributos();
        }
        return null;
    }

    @Override
    public Void visitMethodSignature(MethodSignatureContext ctx) {
        if (claseActual != null) {
            String nombreMetodo = extractorAst.extraerNombreMetodo(ctx);
            int cantidadParametros = extractorAst.contarParametros(ctx);
            claseActual.registrarMetodo(nombreMetodo, cantidadParametros, clasificadorMetodos);
        }
        return null;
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
}