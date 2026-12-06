package traductorTexto;

import java.util.ArrayList;
import java.util.*;

public class TraductorListener extends PokemonLogBaseListener implements PokemonLogListener {
    /* Referencias:
       - https://www.w3schools.com/java/java_constructors.asp
    */
    private GeneradorTexto gen_texto;

    public TraductorListener(GeneradorTexto gen_texto) {
        this.gen_texto = gen_texto;
    }

    @Override
    public void enterGameLog(PokemonLogParser.GameLogContext ctx) {
        // Referencia: https://www.geeksforgeeks.org/java/initialize-an-arraylist-in-java/
        gen_texto.ensamblar(GeneradorTexto.Sentencia.INICIO_PARTIDA, new ArrayList<String>(Arrays.asList("l","r")));
    }
}
