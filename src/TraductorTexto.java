import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CharStream;

public class TraductorTexto {
    public static void main(String[] args) {
        /* Referencias:
           - https://tomassetti.me/listeners-and-visitors/
           - https://www.antlr.org/api/Java/org/antlr/v4/runtime/CharStreams.html
        */
        CharStream log_stream = CharStreams.fromFileName("DrCompiler_Log_1.txt");
        PokemonLogLexer lexer = new PokemonLogLexer(log_stream);
        CommonTokenStream token_stream = new CommonTokenStream(lexer);
        PokemonLogParser parser = new PokemonLogParser(token_stream);

        PokemonLogListener listener = new PokemonLogListener();
        ParseTreeWalker.DEFAULT.walk(listener, parser.gameLog());
    }
}
