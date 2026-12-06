import java.util.ArrayList;
import java.util.stream.Collectors;

public class GeneradorTexto {
    /* Referencias:
       - https://www.w3schools.com/java/java_enums.asp
       - https://codingtechroom.com/question/how-to-use-enums-as-method-parameters-in-java-a-complete-guide
    */
    private ArrayList<String> texto_generado; // Guardamos cada sentencia como un elemento en un Array

    public enum Sentencia {
        INICIO_PARTIDA
    }

    public void ensamblar(Sentencia sentencia) {
        /* Utilizamos "ensamblar" como una metáfora de código máquina,
           una instrucción en ensamblador tiene un opcode (hacer qué), y normalmente, dos operandos (sobre qué)
           en el lenguaje natural, el opcode es un verbo, que en este caso, es el tipo de sentencia. Y los operandos
           son sobre qué entidades se aplican, por ejemplo, INICIO_PARTIDA toma como operandos los nombres de los dos jugadores.
           SACAR_CARTA toma como operandos los nombres de las cartas. Y esta clase se encarga de escribir la frase con el número y artículo adecuado,
           como especifican los requisitos. */
    }

    public String get_texto() {
        // Retorna el texto "serializado", es decir, todo en varias líneas separadas por "\n"
        // Referencia: https://www.geeksforgeeks.org/java/convert-arraylist-to-comma-separated-string-in-java/
        String texto = texto_generado.stream().collect(Collectors.joining("\n"));
        return texto;
    }
}
