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
        ArrayList<String> nombres_jugadores = new ArrayList<>();
        PokemonLogParser.SetupLineContext line_ctx = ctx.setupLine(0);

        for (int i = 0; line_ctx != null; i++) {
            // Recorrer todo el bloque de setup buscando las barajas de inicio
            // esto es más robusto que tener los índices en el código, ya que podrían variar
            if (line_ctx.openingHand() != null) {
                // Si es baraja de inicio, el nombre del jugador es la primera palabra (token P)
                nombres_jugadores.add(line_ctx.openingHand().P().getText());
            }

            line_ctx = ctx.setupLine(i);
        }

        crear_accion(Accion.Tipo.INICIO_PARTIDA, nombres_jugadores);
    }

    @Override
    public void enterCoinChoice(PokemonLogParser.CoinChoiceContext ctx) {
        String nombre_jugador = ctx.P().getText();
        String cara_moneda = ctx.getChild(2).getText();
        crear_accion(Accion.Tipo.COIN_CHOICE,
         new ArrayList<>(Arrays.asList(nombre_jugador, cara_moneda)));
    }

    @Override
    public void enterCoinWinner(PokemonLogParser.CoinWinnerContext ctx) {
        String nombre_jugador = ctx.P().getText();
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
