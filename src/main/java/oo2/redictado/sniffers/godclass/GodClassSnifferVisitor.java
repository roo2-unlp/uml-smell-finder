package oo2.redictado.sniffers.godclass;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;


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
    private final int minimoClases;
    private final int minimoMetodos;
    private final int minimoAtributos;
    private final double factorIqr;
    private final Map<String, ClaseMetricas> metricasPorClase;

    public GodClassSnifferVisitor(int minimoClases, int minimoMetodos, int minimoAtributos, double factorIqr) {
        super();
        this.minimoClases = minimoClases;
        this.minimoMetodos = minimoMetodos;
        this.minimoAtributos = minimoAtributos;
        this.factorIqr = factorIqr;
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
        List<ClaseMetricas> clasesAnalizables = obtenerClasesAnalizables();
        if (clasesAnalizables.size() < minimoClases) {
            return;
        }

        CalculadorUmbralTukey calculador = new CalculadorUmbralTukey(factorIqr);

        List<Integer> listaNom = clasesAnalizables.stream()
                .map(ClaseMetricas::getCantidadMetodosComportamiento)
                .toList();
        List<Integer> listaNoa = clasesAnalizables.stream()
                .map(ClaseMetricas::getCantidadAtributosPropios)
                .toList();

        double umbralNom = calculador.calcularUmbral(listaNom, minimoMetodos);
        double umbralNoa = calculador.calcularUmbral(listaNoa, minimoAtributos);

        for (ClaseMetricas metricas : clasesAnalizables) {
            if (superaAmbosUmbrales(metricas, umbralNom, umbralNoa)) {
                reportarGodClass(metricas);
            }
        }
    }
    private List<ClaseMetricas> obtenerClasesAnalizables() {
        return metricasPorClase.values().stream()
                .filter(ClaseMetricas::esAnalizable)
                .toList();
    }

    private boolean superaAmbosUmbrales(ClaseMetricas metricas, double umbralNom, double umbralNoa) {
        return metricas.getCantidadMetodosComportamiento() > umbralNom
                && metricas.getCantidadAtributosPropios() > umbralNoa;
    }

    private void reportarGodClass(ClaseMetricas metricas) {
      smell("La clase " + metricas.getNombreClase() + " es una posible God Class.", metricas.getPrimeraDeclaracion());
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
            if (esMetodoDeComportamiento(metodo, metricas.getNombreClase())) {
                metricas.incrementarMetodos();
            }
        }
    }

    private boolean esMetodoDeComportamiento(MethodSignatureContext metodo, String nombreClase) {
        String nombreMetodo = metodo.IDENTIFIER().getText();
        int cantidadParametros = metodo.paramList() == null ? 0 : metodo.paramList().param().size();

        if (esConstructor(nombreMetodo, nombreClase)) {
            return false;
        }
        if (esGetter(nombreMetodo, cantidadParametros) || esGetterBooleano(nombreMetodo, cantidadParametros)) {
            return false;
        }
        if (esSetter(nombreMetodo, cantidadParametros)) {
            return false;
        }
        return true;
    }

    private boolean esConstructor(String nombreMetodo, String nombreClase) {
        return nombreMetodo.equals(nombreClase);
    }

    private boolean esGetter(String nombreMetodo, int cantidadParametros) {
        return cantidadParametros == 0 && tienePrefijoSeguidoDeMayuscula(nombreMetodo, "get");
    }

    private boolean esGetterBooleano(String nombreMetodo, int cantidadParametros) {
        return cantidadParametros == 0 && tienePrefijoSeguidoDeMayuscula(nombreMetodo, "is");
    }

    private boolean esSetter(String nombreMetodo, int cantidadParametros) {
        return cantidadParametros == 1 && tienePrefijoSeguidoDeMayuscula(nombreMetodo, "set");
    }

    private boolean tienePrefijoSeguidoDeMayuscula(String nombreMetodo, String prefijo) {
        return nombreMetodo.startsWith(prefijo)
                && nombreMetodo.length() > prefijo.length()
                && Character.isUpperCase(nombreMetodo.charAt(prefijo.length()));
    }

    private String extraerNombreClase(ClassNameContext ctx) {
        if (ctx.STRING() != null) {
            String textoCrudo = ctx.STRING().getText();
            return textoCrudo.substring(1, textoCrudo.length() - 1);
        }
        return ctx.IDENTIFIER().getText();
    }
}