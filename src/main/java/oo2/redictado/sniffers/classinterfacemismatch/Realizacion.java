package oo2.redictado.sniffers.classinterfacemismatch;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

// Clase que dice implementar una interfaz. Sabe controlar si la clase cumple el contrato
// y le avisa al visitor cada incumplimiento que encuentra
public class Realizacion {
    private final Clasificador clase;
    private final Clasificador interfaz;
    private final ParserRuleContext dondeSeDeclara;

    public Realizacion(Clasificador clase, Clasificador interfaz, ParserRuleContext dondeSeDeclara) {
        this.clase = clase;
        this.interfaz = interfaz;
        this.dondeSeDeclara = dondeSeDeclara;
    }

    public void verificar(ClassInterfaceMismatchVisitor visitor) {
        // las abstractas y los implements sobre algo que no es interfaz no se analizan
        if (!interfaz.esInterfaz() || !clase.esClaseConcreta()) {
            return;
        }
        List<Operacion> disponibles = clase.operacionesConHerencia();
        for (Operacion requerida : interfaz.operacionesConHerencia()) {
            verificarOperacion(requerida, disponibles, visitor);
        }
    }

    // ausente y firma incompatible dan un solo aroma. Si la firma coincide, va un aroma por cada problema
    private void verificarOperacion(Operacion requerida, List<Operacion> disponibles, ClassInterfaceMismatchVisitor visitor) {
        String inicio = clase.getNombre() + " realiza " + interfaz.getNombre() + ", pero ";

        List<Operacion> conElMismoNombre = disponibles.stream().filter(requerida::tieneElMismoNombreQue).toList();
        if (conElMismoNombre.isEmpty()) {
            // 4.1 no hay ninguna con ese nombre: se marca la linea de la realizacion
            visitor.reportar(inicio + "no ofrece " + requerida + " (operación ausente)", dondeSeDeclara);
            return;
        }

        List<Operacion> conLaMismaFirma = conElMismoNombre.stream().filter(requerida::tieneLaMismaFirmaQue).toList();
        if (conLaMismaFirma.isEmpty()) {
            // 4.2 esta el nombre pero ninguna version tiene los mismos parametros
            Operacion ofrecida = conElMismoNombre.get(0);
            visitor.reportar(inicio + ofrecida + " no coincide con " + requerida + " (firma incompatible)", ofrecida.dondeSeDeclara());
            return;
        }

        // si alguna sobrecarga cumple todo, esta bien
        if (conLaMismaFirma.stream().anyMatch(ofrecida -> problemasEntre(requerida, ofrecida, visitor).isEmpty())) {
            return;
        }
        Operacion ofrecida = conLaMismaFirma.get(0);
        for (String problema : problemasEntre(requerida, ofrecida, visitor)) {
            visitor.reportar(inicio + ofrecida + " " + problema, ofrecida.dondeSeDeclara());
        }
    }

    // junta todos los problemas que tiene la operacion (4.3 a 4.6). Si cumple, la lista queda vacia
    private List<String> problemasEntre(Operacion requerida, Operacion ofrecida, ClassInterfaceMismatchVisitor visitor) {
        List<String> problemas = new ArrayList<>();
        if (ofrecida.tieneVisibilidadMasRestringidaQue(requerida)) {
            problemas.add("tiene visibilidad " + ofrecida.nombreDeLaVisibilidad() + " y la interfaz la declara "
                    + requerida.nombreDeLaVisibilidad() + " (visibilidad reducida)");
        }
        if (ofrecida.esEstatica() && !requerida.esEstatica()) {
            problemas.add("es estática y la interfaz requiere una operación de instancia (estaticidad incompatible)");
        }
        if (ofrecida.esAbstracta()) {
            problemas.add("está declarada abstracta en una clase concreta (implementación diferida)");
        }
        if (!retornoCompatible(requerida.retorno(), ofrecida.retorno(), visitor)) {
            problemas.add("no tiene un retorno compatible con " + requerida.retorno() + " (retorno incompatible)");
        }
        return problemas;
    }

    // vale el mismo tipo o un subtipo segun las herencias del diagrama. Si falta alguno, no se reporta
    private boolean retornoCompatible(String requerido, String ofrecido, ClassInterfaceMismatchVisitor visitor) {
        if (requerido == null || ofrecido == null || requerido.equals(ofrecido)) {
            return true;
        }
        return visitor.esSubtipo(ofrecido, requerido);
    }
}
