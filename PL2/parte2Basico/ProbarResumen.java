import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.*;

/** Pruebas adicionales del resumen: requieren el lexer/parser generado por ANTLR. */
public class ProbarResumen {
    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    private static LogExtractor analizar(String file) throws Exception {
        String texto = Files.readString(Path.of(file), StandardCharsets.UTF_8);
        if (!texto.endsWith("\n") && !texto.endsWith("\r")) texto += "\n";
        PokemonLogLexer lexer = new PokemonLogLexer(CharStreams.fromString(texto));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PokemonLogParser parser = new PokemonLogParser(tokens);
        ParseTree tree = parser.gameLog();
        tokens.fill();
        require(parser.getNumberOfSyntaxErrors() == 0, file + ": errores sintácticos");
        for (Token t:tokens.getTokens())
            require(t.getType() != PokemonLogLexer.INVALID_LINE,
                    file + ": línea desconocida " + t.getLine());
        LogExtractor ex = new LogExtractor();
        ParseTreeWalker.DEFAULT.walk(ex,tree);
        return ex;
    }
    private static void comprobar(String file, String ganador, int turnos) throws Exception {
        LogExtractor ex = analizar(file);
        require(Objects.equals(ex.winner, ganador), file + ": ganador esperado " + ganador);
        require(ex.turns.size() == turnos, file + ": se esperaban " + turnos + " turnos");
        require(ex.players.size() == 2, file + ": deben aparecer dos jugadores");
        for (LogExtractor.PlayerState p: ex.players.values()) {
            require(p.prizesTaken >= 0 && p.prizesTaken <= 6, "premios imposibles: " + p.name);
            require(p.kosInflicted >= 0 && p.kosSuffered >= 0, "KOs imposibles");
            require(p.handCount == null || p.knownHand.size() <= p.handCount,
                    "más nombres conocidos que cartas en mano: " + p.name);
            require(p.damageDone >= 0, "daño negativo: " + p.name);
        }
        Map<String,Object> r=ex.summary();
        for(String key:List.of("ganador","numeroTurnos","turnos","jugadores"))
            require(r.containsKey(key),file+": falta "+key);
        System.out.println("OK resumen: " + file + " | turnos: " + turnos + " | ganador: " + ganador);
    }
    public static void main(String[] args) throws Exception {
        comprobar("DrCompiler_Log_1.txt","DrCompiler",10);
        comprobar("DrCompiler_Log_2.txt","DrCompiler",3);
        comprobar("DrCompiler_Log_3.txt","User82738",32);
        comprobar("DrCompiler_Log_4.txt","User82738",10);
        comprobar("DrCompiler_Log_7.txt","userprueba",30);
        comprobar("DrCompiler_Log_8.txt","User82738",31);
        comprobar("DrCompiler_Log_6.txt","User82738",15);
        LogExtractor nuevo = analizar("DrCompiler_Log_7.txt");
        long elecciones = nuevo.turns.stream().flatMap(t -> t.events.stream())
            .filter(e -> "AtaqueElegido".equals(e.get("node"))).count();
        require(elecciones == 2, "log7: deben registrarse dos ataques elegidos");
        require("userprueba".equals(nuevo.winner),"log7: ganador por concesion");
        LogExtractor ocho = analizar("DrCompiler_Log_8.txt");
        long roboYBanca = ocho.turns.stream().flatMap(t -> t.events.stream())
            .filter(e -> "RoboYBanca".equals(e.get("node"))).count();
        long contadores = ocho.turns.stream().flatMap(t -> t.events.stream())
            .filter(e -> "ContadoresDano".equals(e.get("node"))).count();
        require(roboYBanca==1,"log8: falta el evento de robar y colocar en banca");
        require(contadores==1,"log8: faltan los contadores de daño");
        LogExtractor a = analizar("DrCompiler_Log_1.txt");
        require(a.players.get("DrCompiler").prizesTaken==6,"DrCompiler debe llevar seis premios");
        require(a.players.get("DudeJaden").kosInflicted==3,"DudeJaden debe causar tres KOs");
        LogExtractor b = analizar("DrCompiler_Log_3.txt");
        require(b.players.get("User82738").kosInflicted==5,"User82738 debe causar cinco KOs");
        LogExtractor c = analizar("DrCompiler_Log_4.txt");
        require(c.players.get("NotDrag0n").mulligans==1,"Mulligan no registrado");
        require(c.players.get("NotDrag0n").turnTimeouts==1,"Tiempo agotado no registrado");
        LogExtractor d = analizar("DrCompiler_Log_6.txt");
        require(d.players.get("User82738").mulligans==2,"log6: deben registrarse dos mulligans acumulados");
        require(d.players.get("User82738").prizesTaken==6,"log6: User82738 debe tomar 6 premios");
        boolean hayResistencia = d.turns.stream().flatMap(t -> t.events.stream()).anyMatch(e -> {
            Object datos=e.get("datos");
            return datos instanceof Map && ((Map<?,?>)datos).containsKey("reduccionResistencia");
        });
        require(hayResistencia,"log6: falta el atributo de resistencia en el AST");
        System.out.println("RESULTADO: 7/7 resúmenes y verificaciones adicionales correctas.");
    }
}
