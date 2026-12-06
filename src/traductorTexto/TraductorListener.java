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
    public void enterSetupBlock(PokemonLogParser.SetupBlockContext ctx) {
        // Referencia: https://www.geeksforgeeks.org/java/initialize-an-arraylist-in-java/
        int INDICE_DRAW_CARD_1 = 4; // Nombre de jugador 1
        int INDICE_DRAW_CARD_2 = 6; // Nombre de jugador 2

        String nombre_jugador_1 = ctx.getChild(INDICE_DRAW_CARD_1).getChild(0).getChild(0).getText(); // El nombre del jugador es la primera palabra de la regla openingHand
        String nombre_jugador_2 = ctx.getChild(INDICE_DRAW_CARD_2).getChild(0).getChild(0).getText();

        gen_texto.ensamblar(GeneradorTexto.Sentencia.INICIO_PARTIDA,
         new ArrayList<String>(Arrays.asList(nombre_jugador_1, nombre_jugador_2)));
    }
}
