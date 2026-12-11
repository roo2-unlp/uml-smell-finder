package oo2.redictado.sniffers.godclass;

public class ClasificadorMetodos {

    public boolean esMetodoDeComportamiento(String nombreMetodo, int cantidadParametros, String nombreClase) {
        if (esConstructor(nombreMetodo, nombreClase)) {
            return false;
        }
        if (esGetter(nombreMetodo, cantidadParametros) || esGetterBooleano(nombreMetodo, cantidadParametros)) {
            return false;
        }
        return !esSetter(nombreMetodo, cantidadParametros);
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
}
