package traductorTexto;

import java.util.*;

public class TraductorListener extends PokemonLogBaseListener implements PokemonLogListener {
    /* Referencias:
       - https://www.w3schools.com/java/java_constructors.asp
       - https://www.w3schools.com/java/java_queue.asp
       - https://www.w3schools.com/java/java_arraydeque.asp

       Diseño:
       Utilizamos una cola, cada plantilla registra una lista de acciones que se pueden
       fusionar con esa misma, en ese caso, la plantilla se encarga de generar el texto para todas esas acciones.
       Entre acción y acción, una clase Nexo decide cómo juntar las frases, ya sea con una coma u otro elemento sintáctico

       La ventaja de usar una cola, es que no es necesario añadir lógica en el Listener para omitir el procesamiento de acciones
       que hayan sido fusionadas, sino que simplemente, se retiran de la cola al mismo tiempo.
    */
    private GeneradorTexto gen_texto;
    private ArrayDeque<Accion> acciones_por_procesar; // Almacena las acciones cuyo texto aún no ha sido generado

    public TraductorListener(GeneradorTexto gen_texto) {
        this.gen_texto = gen_texto;
        this.acciones_por_procesar = new ArrayDeque<>();
    }

    public ArrayDeque<Accion> get_lista_acciones() {
        return acciones_por_procesar;
    }

    private void crear_accion(Accion.Tipo tipo, ArrayList<String> adjetivos) {
        acciones_por_procesar.add(new Accion(tipo, adjetivos));
    }

    @Override
    public void enterSetupBlock(PokemonLogParser.SetupBlockContext ctx) {
        /* Referencias:
         * - https://www.geeksforgeeks.org/java/initialize-an-arraylist-in-java/
         * - https://www.baeldung.com/java-antlr (5.3)
         */
        int INDICE_DRAW_CARD_1 = 3; // Nombre de jugador 1
        int INDICE_DRAW_CARD_2 = 5; // Nombre de jugador 2

        // El nombre del jugador es la primera palabra de la regla openingHand
        String nombre_jugador_1 = ctx.setupLine(INDICE_DRAW_CARD_1).openingHand().P().getText();
        String nombre_jugador_2 = ctx.setupLine(INDICE_DRAW_CARD_2).openingHand().P().getText();

        crear_accion(Accion.Tipo.INICIO_PARTIDA,
         new ArrayList<>(Arrays.asList(nombre_jugador_1, nombre_jugador_2)));
    }

    @Override
    public void enterCoinChoice(PokemonLogParser.CoinChoiceContext ctx) {
        String nombre_jugador = ctx.getChild(0).getText();
        String cara_moneda = ctx.getChild(2).getText();
        crear_accion(Accion.Tipo.COIN_CHOICE,
         new ArrayList<>(Arrays.asList(nombre_jugador, cara_moneda)));
    }

    @Override
    public void enterCoinWinner(PokemonLogParser.CoinWinnerContext ctx) {
        String nombre_jugador = ctx.getChild(0).getText();
        crear_accion(Accion.Tipo.COIN_WINNER,
            new ArrayList<>(Arrays.asList(nombre_jugador)));
    }

    @Override
    public void enterTurnOrder(PokemonLogParser.TurnOrderContext ctx) {
        String orden = ctx.getChild(4).getText(); // Ya sabemos el nombre del jugador en la regla "coinWinner"
        crear_accion(Accion.Tipo.TURN_ORDER,
            new ArrayList<>(Arrays.asList(orden)));
    }
}
