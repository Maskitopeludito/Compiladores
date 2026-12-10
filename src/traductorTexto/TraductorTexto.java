package traductorTexto;

import java.util.ArrayDeque;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTreeWalker;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CharStream;

public class TraductorTexto {
    public static void main(String[] args) {
        /* Referencias:
           - https://tomassetti.me/listeners-and-visitors/
           - https://www.antlr.org/api/Java/org/antlr/v4/runtime/CharStreams.html

           - https://www.w3schools.com/java/java_packages.asp
           - https://codingtechroom.com/question/-implement-abstract-class-another-package-java
           - https://codingtechroom.com/question/-java-system-default-package
             - No se puede utilizar una clase del paquete por defecto en otro paquete, en este caso, la clase Plantillas
        */
        try {
            CharStream log_stream = CharStreams.fromFileName("DrCompiler_Log_1.txt");
            PokemonLogLexer lexer = new PokemonLogLexer(log_stream);
            CommonTokenStream token_stream = new CommonTokenStream(lexer);
            PokemonLogParser parser = new PokemonLogParser(token_stream);

            GeneradorTexto gen_texto = new GeneradorTexto();
            TraductorListener listener = new TraductorListener(gen_texto);
            ParseTreeWalker.DEFAULT.walk(listener, parser.gameLog());

            ArrayDeque<Accion> lista_acciones = listener.get_lista_acciones();
            gen_texto.generar_texto(lista_acciones);
            System.out.println(gen_texto.get_texto());
        } catch (Exception e) {e.printStackTrace();}
    }
}
