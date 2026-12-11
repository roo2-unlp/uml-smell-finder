package oo2.redictado.sniffers.godclass;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ClasificadorMetodosTest {

    private ClasificadorMetodos clasificador;

    @BeforeEach
    public void setUp() {
        clasificador = new ClasificadorMetodos();
    }

    @Test
    public void esMetodoDeComportamiento_ConstructorSinParametros_RetornaFalse() {
        assertFalse(clasificador.esMetodoDeComportamiento("Alumno", 0, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_ConstructorConParametros_RetornaFalse() {
        assertFalse(clasificador.esMetodoDeComportamiento("Alumno", 2, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_GetterConCeroParametros_RetornaFalse() {
        assertFalse(clasificador.esMetodoDeComportamiento("getNombre", 0, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_GetterConParametros_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("getNotaPorMateria", 1, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_GetterBooleanoIsConCeroParametros_RetornaFalse() {
        assertFalse(clasificador.esMetodoDeComportamiento("isActivo", 0, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_GetterBooleanoIsConParametros_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("isInscriptoEn", 1, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_MetodoConPrefijoHas_SeConsideraComportamientoSegunEspecificacionActual() {
        assertTrue(clasificador.esMetodoDeComportamiento("hasPermiso", 0, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_SetterConUnParametro_RetornaFalse() {
        assertFalse(clasificador.esMetodoDeComportamiento("setNombre", 1, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_SetterSinParametros_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("setDefault", 0, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_SetterConDosParametros_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("setCoordenadas", 2, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_MetodosDeNegocio_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("calcularPromedio", 0, "Alumno"));
        assertTrue(clasificador.esMetodoDeComportamiento("inscribirEnCurso", 2, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_PrefijosSinSufijo_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("get", 0, "Alumno"));
        assertTrue(clasificador.esMetodoDeComportamiento("is", 0, "Alumno"));
        assertTrue(clasificador.esMetodoDeComportamiento("set", 1, "Alumno"));
    }

    @Test
    public void esMetodoDeComportamiento_PrefijosSinMayusculaPosterior_RetornaTrue() {
        assertTrue(clasificador.esMetodoDeComportamiento("getaway", 0, "Alumno"));
        assertTrue(clasificador.esMetodoDeComportamiento("isolate", 0, "Alumno"));
        assertTrue(clasificador.esMetodoDeComportamiento("settle", 1, "Alumno"));
    }
}
