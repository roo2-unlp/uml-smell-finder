package oo2.redictado.sniffers.godclass;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import oo2.redictado.plantuml.PlantUmlVisitor;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.BodyItemContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassBodyContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.ClassDeclarationContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.DiagramContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MemberExternalContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MemberSignatureContext;
import oo2.redictado.plantuml.antlr4.PlantUmlParser.MethodSignatureContext;

public class GodClassSnifferVisitor extends PlantUmlVisitor {
    private final EvaluadorGodClass evaluador;
    private final ClasificadorMetodos clasificadorMetodos;
    private final ExtractorSintacticoPlantUml extractorSintactico;
    private final Map<String, MetricasDeClase> metricasPorClase;

    public GodClassSnifferVisitor(EvaluadorGodClass evaluador) {
        super();
        this.evaluador = Objects.requireNonNull(evaluador, "El evaluador no puede ser nulo");
        this.clasificadorMetodos = new ClasificadorMetodos();
        this.extractorSintactico = new ExtractorSintacticoPlantUml();
        this.metricasPorClase = new LinkedHashMap<>();
    }

    @Override
    public Void visitDiagram(DiagramContext diagrama) {
        visitChildren(diagrama);
        evaluarDiagrama();
        return null;
    }

    @Override
    public Void visitClassDeclaration(ClassDeclarationContext declaracion) {
        String nombreClase = extractorSintactico.extraerNombreClase(declaracion.className());
        MetricasDeClase metricas = obtenerOCrearMetricas(nombreClase);

        if (!extractorSintactico.esDeclaracionAnalizable(declaracion)) {
            metricas.marcarComoExcluido();
            return null;
        }
        metricas.marcarComoAnalizable(declaracion);
        registrarMiembrosDelCuerpo(metricas, declaracion);
        return null;
    }

    @Override
    public Void visitMemberExternal(MemberExternalContext miembroExterno) {
        String nombreClase = extractorSintactico.extraerNombreClase(miembroExterno.className());
        MetricasDeClase metricas = obtenerOCrearMetricas(nombreClase);
        registrarMiembro(metricas, miembroExterno.memberSignature());
        return null;
    }

    private void registrarMiembrosDelCuerpo(MetricasDeClase metricas, ClassDeclarationContext declaracion) {
        ClassBodyContext cuerpo = declaracion.classTail().classBody();
        if (cuerpo == null) {
            return;
        }
        for (BodyItemContext item : cuerpo.bodyItem()) {
            if (item.member() != null) {
                registrarMiembro(metricas, item.member().memberSignature());
            }
        }
    }

    private void registrarMiembro(MetricasDeClase metricas, MemberSignatureContext firma) {
        if (firma.fieldSignature() != null) {
            metricas.registrarAtributo();
        } else if (firma.methodSignature() != null) {
            MethodSignatureContext metodo = firma.methodSignature();
            String nombreMetodo = extractorSintactico.extraerNombreMetodo(metodo);
            int cantidadParametros = extractorSintactico.contarParametros(metodo);
            metricas.registrarMetodo(nombreMetodo, cantidadParametros, clasificadorMetodos);
        }
    }

    private void evaluarDiagrama() {
        for (MetricasDeClase godClass : evaluador.detectar(metricasPorClase.values())) {
            reportarGodClass(godClass);
        }
    }

    private void reportarGodClass(MetricasDeClase metricas) {
        smell("God Class: " + metricas.getNombreClase(), metricas.getPrimeraDeclaracion());
    }

    private MetricasDeClase obtenerOCrearMetricas(String nombreClase) {
        return metricasPorClase.computeIfAbsent(nombreClase, MetricasDeClase::new);
    }
}