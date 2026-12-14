package traductorTexto;

import java.util.ArrayList;

public abstract class Plantilla {
    /* Referencias:
       - https://www.geeksforgeeks.org/java/abstract-classes-in-java/
       - https://codingtechroom.com/question/java-unique-static-fields-abstract-class
    */
    protected ArrayList<ArrayList<Accion.Tipo>> lista_fusiones;
    public abstract ArrayList<ArrayList<Accion.Tipo>> getListaFusiones();

    // Ambos métodos son opcionales
    // Referencia: https://codingtechroom.com/question/optional-methods-in-abstract-class
    public String formatear(ArrayList<Accion> lista_acciones) {return "";}
    public String formatear(Accion accion) {return "";}
}
