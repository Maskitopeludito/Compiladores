package traductorTexto;

import java.util.ArrayList;

public abstract class Plantilla {
    /* Referencias:
       - https://www.geeksforgeeks.org/java/abstract-classes-in-java/
    */
    protected static ArrayList<ArrayList<Accion.Tipo>> lista_fusiones;
    public ArrayList<ArrayList<Accion.Tipo>> getListaFusiones() {
        return lista_fusiones;
    }

    // Ambos métodos son opcionales
    // Referencia: https://codingtechroom.com/question/optional-methods-in-abstract-class
    public String formatear(ArrayList<Accion> lista_acciones) {return "";}
    public String formatear(Accion accion) {return "";}
}
