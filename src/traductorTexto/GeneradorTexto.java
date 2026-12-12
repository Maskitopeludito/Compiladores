package traductorTexto;

import java.util.*;
import java.util.stream.Collectors;
import plantillas.*;

public class GeneradorTexto {
    /* Referencias:
       - https://codingtechroom.com/question/how-to-use-enums-as-method-parameters-in-java-a-complete-guide
       - https://codingtechroom.com/question/how-to-create-and-access-static-dictionary-in-java
       - https://stackoverflow.com/questions/27380608/import-java-files-from-another-folders
       - https://www.beyondjava.net/should-you-avoid-or-embrace-static
         - "plantillas" ya no es una variable estática, porque es más complejo y menos flexible
    */
    private ArrayList<String> texto_generado; // Guardamos cada sentencia como un elemento en un Array
    private HashMap<Accion.Tipo, Plantilla> plantillas; // Decide qué plantilla utilizar según la sentencia

    public GeneradorTexto() {
        texto_generado = new ArrayList<>();

        plantillas = new HashMap<>();
        plantillas.put(Accion.Tipo.INICIO_PARTIDA, new PlantillaInicioPartida());
    }

    private boolean fusion_en_cola(ArrayDeque<Accion> acciones, ArrayList<Accion.Tipo> fusion) {
        Iterator<Accion.Tipo> fusion_it = fusion.iterator();
        for (Iterator<Accion> acciones_it = acciones.iterator(); acciones_it.hasNext();) {
            if (acciones_it.next().getTipo() != fusion_it.next()) {
                // No es esta fusión
                return false;
            }
        }
        return true;
    }

    private ArrayList<Accion> get_fusion(ArrayDeque<Accion> acciones, ArrayList<ArrayList<Accion.Tipo>> lista_fusiones) {
        // Retornar el objeto Accion, aunque la lista de fusiones solo contenga el tipo
        ArrayList<Accion> acciones_a_fusionar = new ArrayList<>();

        for (ArrayList<Accion.Tipo> fusion : lista_fusiones) {
            if (fusion_en_cola(acciones, fusion)) {
                // Hemos encontrado la fusión a utilizar, añadir las acciones
                // que la componen a acciones_a_fusionar
                Iterator<Accion> acciones_it = acciones.iterator();

                for (int indice = 0; indice < fusion.size(); indice++) {
                    acciones_a_fusionar.add(acciones_it.next());
                }

                return acciones_a_fusionar;
            }
        }

        return null;
    }

    public void generar_texto(ArrayDeque<Accion> acciones) {
           /* Referencias:
              - https://www.w3schools.com/java/java_arraydeque.asp
              - https://www.geeksforgeeks.org/java/arraydeque-in-java/
           */
           while (!acciones.isEmpty()) {
                Accion a_procesar = acciones.remove();

                Plantilla p = plantillas.get(a_procesar.getTipo());
                if (p == null) {
                    System.out.println("Ignorando acción no reconocida: " + a_procesar.getTipo());
                    continue;
                }

                // La lógica para comprobar si hay que hacer fusión usa una búsqueda lineal,
                // por lo tanto, la lista debe estar ordenada de mayor a menor longitud. Al definirse
                // estáticamente, esto es más cómodo que tener que ordenar la lista
                ArrayList<ArrayList<Accion.Tipo>> lista_fusiones = p.getListaFusiones();
                ArrayList<Accion> acciones_a_fusionar = get_fusion(acciones, lista_fusiones);

                if (acciones_a_fusionar != null) {
                    /* Hay que fusionar, pasar una lista con todas las acciones
                     * Referencias:
                     * - https://www.geeksforgeeks.org/dsa/insert-element-at-the-beginning-of-an-array/
                     * - https://www.geeksforgeeks.org/java/arraylist-in-java/
                     * - https://www.programiz.com/java-programming/library/arraylist/clone
                     * - https://www.geeksforgeeks.org/java/copy-elements-of-one-arraylist-to-another-arraylist-in-java/
                     *   - El método 2 evita una advertencia de "unchecked cast" que ocurre al usar clone()
                     */

                    // La lista de fusiones debe incluir a la propia acción
                    ArrayList<Accion> lista_acciones = new ArrayList<>(acciones_a_fusionar);
                    lista_acciones.add(0, a_procesar);

                    texto_generado.add(p.formatear(lista_acciones));

                    // Eliminar las acciones ya fusionadas de la cola
                    for (Accion accion : acciones_a_fusionar) {
                        acciones.remove();
                    }
                } else {
                    texto_generado.add(p.formatear(a_procesar));
                }
           }
    }

    public String get_texto() {
        // Retorna el texto "serializado", es decir, todo en varias líneas separadas por "\n"
        // Referencia: https://www.geeksforgeeks.org/java/convert-arraylist-to-comma-separated-string-in-java/
        String texto = texto_generado.stream().collect(Collectors.joining("\n"));
        return texto;
    }
}
