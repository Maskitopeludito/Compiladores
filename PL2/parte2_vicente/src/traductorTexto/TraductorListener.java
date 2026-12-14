package traductorTexto;

import java.util.*;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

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
                nombres_jugadores.add(line_ctx.openingHand().nombre_jugador().getText());
            }

            line_ctx = ctx.setupLine(i);
        }

        crear_accion(Accion.Tipo.INICIO_PARTIDA, nombres_jugadores);
    }

    @Override
    public void enterCoinChoice(PokemonLogParser.CoinChoiceContext ctx) {
        String nombre_jugador = ctx.nombre_jugador().getText();
        String cara_moneda = ctx.getChild(2).getText();
        crear_accion(Accion.Tipo.COIN_CHOICE,
         new ArrayList<>(Arrays.asList(nombre_jugador, cara_moneda)));
    }

    @Override
    public void enterCoinWinner(PokemonLogParser.CoinWinnerContext ctx) {
        String nombre_jugador = ctx.nombre_jugador().getText();
        crear_accion(Accion.Tipo.COIN_WINNER,
            new ArrayList<>(Arrays.asList(nombre_jugador)));
    }

    @Override
    public void enterTurnOrder(PokemonLogParser.TurnOrderContext ctx) {
        String orden = ctx.getChild(4).getText(); // Ya sabemos el nombre del jugador en la regla "coinWinner"
        crear_accion(Accion.Tipo.TURN_ORDER,
            new ArrayList<>(Arrays.asList(orden)));
    }

    @Override
    public void exitTurnOrder(PokemonLogParser.TurnOrderContext ctx) {
        /* Problema: la lista de acciones va en orden cronológico, como enterSetupBlock
           se ejecuta primero, y los dos openingHand() que, por sencillez, se fusionan en la misma plantilla
           de inicio de partida. Como los dos opening hand vienen después de turnOrder, se pueden procesar
           aquí, usando getParent() para obtener el contexto del bloque de setup. Esto es una solución poco elegante.
        */
        PokemonLogParser.SetupBlockContext block_ctx = (PokemonLogParser.SetupBlockContext)ctx.getParent().getParent();
        PokemonLogParser.SetupLineContext line_ctx = block_ctx.setupLine(0);

        for (int i = 0; line_ctx != null; i++) {
            PokemonLogParser.OpeningHandContext hand_ctx = line_ctx.openingHand();

            if (hand_ctx != null) {
                ArrayList<String> adj = new ArrayList<>();
                adj.add(hand_ctx.nombre_jugador().getText());
                adj.add(hand_ctx.DIGITS().getText()); // Cuántas (aunque siempre parece ser 7)

                // +2 porque el elemento justo después del openingHand es un guión con el número de cartas
                ParseTree lista_cartas = block_ctx.getChild(i + 2).getChild(0).getChild(0);
                if (lista_cartas instanceof PokemonLogParser.BulletLineContext) {
                    PokemonLogParser.BulletLineContext lista_cartas_ctx = (PokemonLogParser.BulletLineContext)
                        lista_cartas;
                    // La lista de cartas del oponente no es visible
                    /* Referencias:
                       - https://www.baeldung.com/java-arraylist-include-string-arrays
                       - https://www.geeksforgeeks.org/java/split-string-java-examples/
                       - https://github.com/antlr/antlr4/blob/dev/runtime/Java/src/org/antlr/v4/runtime/ParserRuleContext.java
                    */
                    adj.add(""); // Avanzar en uno el array (para no sobrescribir la cadena con el dígito)
                    for (ParseTree lista_ctx : lista_cartas_ctx.children) {
                        if (lista_ctx instanceof PokemonLogParser.PalabraContext) {
                            String ultimo_nombre_carta = adj.get(adj.size() - 1);
                            adj.set(adj.size() - 1, (ultimo_nombre_carta + " " + lista_ctx.getText()).stripLeading());
                        } else if (lista_ctx instanceof TerminalNode) {
                            TerminalNode coma = (TerminalNode)lista_ctx;
                            if (coma.getSymbol().getText().equals(",")) {
                                // El lexema actual es una coma, avanzar al siguiente índice del array
                                adj.add("");
                            }
                        }
                    }
                }

                crear_accion(Accion.Tipo.OPENING_HAND, adj);
            }

            line_ctx = block_ctx.setupLine(i);
        }
    }
}
