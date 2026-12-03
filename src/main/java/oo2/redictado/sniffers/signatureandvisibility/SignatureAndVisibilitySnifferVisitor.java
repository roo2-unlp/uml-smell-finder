package oo2.redictado.sniffers.signatureandvisibility;

import java.util.HashSet;
import java.util.Set;

import org.antlr.v4.runtime.ParserRuleContext;

import oo2.redictado.plantuml.PlantUmlVisitor;
import oo2.redictado.plantuml.antlr4.PlantUmlParser;

public class SignatureAndVisibilitySnifferVisitor extends PlantUmlVisitor {
    private static final String PUBLIC_MSG = "The diagram has public variables.";
    private static final String NO_VISIBILITY_MSG = "The diagram has variables without visibility.";
    private static final String NO_TYPE_MSG = "The diagram has variables without type.";
    private static final String NO_RETURN_TYPE_MSG = "The diagram has methods without return type.";

    private final Set<String> unsupportedClasses = new HashSet<>();
    private boolean collectingDeclarations;

    @Override
    public Void visitDiagram(PlantUmlParser.DiagramContext ctx) {
        unsupportedClasses.clear();
        collectingDeclarations = true;
        visitChildren(ctx);
        collectingDeclarations = false;
        return visitChildren(ctx);
    }

    @Override
    public Void visitClassDeclaration(PlantUmlParser.ClassDeclarationContext ctx) {
        if (isSupportedKind(ctx)) {
            return visitChildren(ctx);
        }
        if (collectingDeclarations) {
            unsupportedClasses.add(ctx.className().getText());
        }
        return null;
    }

    @Override
    public Void visitMember(PlantUmlParser.MemberContext ctx) {
        if (!collectingDeclarations) {
            checkMember(ctx.visibility(), ctx.memberSignature(), ctx);
        }
        return visitChildren(ctx);
    }

    @Override
    public Void visitMemberExternal(PlantUmlParser.MemberExternalContext ctx) {
        if (!collectingDeclarations && !unsupportedClasses.contains(ctx.className().getText())) {
            checkMember(ctx.visibility(), ctx.memberSignature(), ctx);
        }
        return visitChildren(ctx);
    }

    private void checkMember(PlantUmlParser.VisibilityContext visibility,
                             PlantUmlParser.MemberSignatureContext signature,
                             ParserRuleContext ctx) {
        if (signature.fieldSignature() != null) {
            if (visibility != null && visibility.PLUS() != null) smell(PUBLIC_MSG, ctx);
            if (visibility == null) smell(NO_VISIBILITY_MSG, ctx);
            if (signature.fieldSignature().type().isEmpty()) smell(NO_TYPE_MSG, ctx);
        }
        if (signature.methodSignature() != null && signature.methodSignature().type().isEmpty()) smell(NO_RETURN_TYPE_MSG, ctx);
    }

    private boolean isSupportedKind(PlantUmlParser.ClassDeclarationContext ctx) {
        PlantUmlParser.ClassKindContext kind = ctx.classKind();
        return kind == null || kind.CLASS() != null || kind.INTERFACE() != null;
    }
}