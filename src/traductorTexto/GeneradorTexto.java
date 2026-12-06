package traductorTexto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;
import plantillas.*;

public class GeneradorTexto {
    /* Referencias:
       - https://www.w3schools.com/java/java_enums.asp
       - https://codingtechroom.com/question/how-to-use-enums-as-method-parameters-in-java-a-complete-guide
       - https://codingtechroom.com/question/how-to-create-and-access-static-dictionary-in-java
       - https://stackoverflow.com/questions/27380608/import-java-files-from-another-folders
    */
    private ArrayList<String> texto_generado; // Guardamos cada sentencia como un elemento en un Array
    private static final HashMap<Sentencia, Plantilla> plantillas; // Decide qué plantilla utilizar según la sentencia

    public enum Sentencia {
        INICIO_PARTIDA
    }

    static {
        plantillas = new HashMap<>();
        plantillas.put(Sentencia.INICIO_PARTIDA, new PlantillaInicioPartida());
    }

    public GeneradorTexto() {
        texto_generado = new ArrayList<>();
    }

    public void ensamblar(Sentencia sentencia, ArrayList<String> parametros) {
        /* Utilizamos "ensamblar" como una metáfora de código máquina,
           una instrucción en ensamblador tiene un opcode (hacer qué), y normalmente, dos operandos (sobre qué)
           en el lenguaje natural, el opcode es un verbo, que en este caso, es el tipo de sentencia. Y los operandos
           son sobre qué entidades se aplican, por ejemplo, INICIO_PARTIDA toma como operandos los nombres de los dos jugadores.
           SACAR_CARTA toma como operandos los nombres de las cartas. Y esta clase se encarga de escribir la frase con el número y artículo adecuado,
           como especifican los requisitos.

           Para generar una sentencia coherente, igual que en lenguaje máquina, utilizaremos unas plantillas, que formatearán el texto correcto.
        */
           Plantilla p = plantillas.get(sentencia);
           texto_generado.add(p.formatear(parametros));
    }

    public String get_texto() {
        // Retorna el texto "serializado", es decir, todo en varias líneas separadas por "\n"
        // Referencia: https://www.geeksforgeeks.org/java/convert-arraylist-to-comma-separated-string-in-java/
        String texto = texto_generado.stream().collect(Collectors.joining("\n"));
        return texto;
    }
}
