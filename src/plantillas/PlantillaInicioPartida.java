package plantillas;

import java.util.ArrayList;
import traductorTexto.Plantilla;

public class PlantillaInicioPartida extends Plantilla {
    @Override
    public String formatear(ArrayList<String> parametros) {
        /* Referencias:
           - https://www.baeldung.com/java-multiline-string
           - https://www.w3schools.com/java/ref_string_format.asp
           - https://stackoverflow.com/questions/878573/does-java-have-support-for-multiline-strings

           Usamos concatenación de cadenas, porque una cadena con triple comillas añade nuevas líneas automáticamente,
           lo cual no queremos.
        */
        String frase = "The battle begins, ladies and gentlemen, on one side of the table, "
         + "we have, %s, on the other one, %s. May the best win!";
        return String.format(frase, parametros.get(0), parametros.get(1));
    }
}
