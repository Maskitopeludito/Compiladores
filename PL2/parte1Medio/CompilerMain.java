import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import org.antlr.v4.runtime.*;

public class CompilerMain {

    static class ErrorCollector extends BaseErrorListener {
        final List<String> errors = new ArrayList<>();

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine, String msg, RecognitionException e) {
            errors.add("Error sintactico (linea " + line + ", col " + (charPositionInLine + 1) + "): " + msg);
        }
    }

    public static boolean compileFile(Path sourcePath) throws IOException {
        CharStream input = CharStreams.fromPath(sourcePath, StandardCharsets.UTF_8);
        CMinusLexer lexer = new CMinusLexer(input);
        ErrorCollector lexErrors = new ErrorCollector();
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexErrors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CMinusParser parser = new CMinusParser(tokens);
        ErrorCollector parseErrors = new ErrorCollector();
        parser.removeErrorListeners();
        parser.addErrorListener(parseErrors);

        CMinusParser.ProgramContext tree = parser.program();
        tokens.fill();

        List<String> allErrors = new ArrayList<>();
        for (Token tok : tokens.getTokens()) {
            if (tok.getType() == CMinusLexer.INVALID_ID) {
                allErrors.add("Error lexico (linea " + tok.getLine() + "): identificador invalido '" + tok.getText() + "'");
            } else if (tok.getType() == CMinusLexer.INVALID_CHAR) {
                allErrors.add("Error lexico (linea " + tok.getLine() + "): caracter no valido '" + tok.getText() + "'");
            }
        }
        allErrors.addAll(lexErrors.errors);
        allErrors.addAll(parseErrors.errors);

        System.out.println("== " + sourcePath);
        if (!allErrors.isEmpty()) {
            System.out.println("RECHAZADO");
            allErrors.forEach(System.out::println);
            return false;
        }

        SemanticAnalyzer analyzer = new SemanticAnalyzer();
        analyzer.visit(tree);

        if (analyzer.hasErrors()) {
            System.out.println("RECHAZADO");
            analyzer.getErrors().forEach(System.out::println);
            return false;
        }

        RiscVGenerator generator = new RiscVGenerator(analyzer);
        String asmCode = generator.generate(tree);

        Path outDir = Paths.get("salida_riscv");
        Files.createDirectories(outDir);
        String baseName = sourcePath.getFileName().toString().replaceFirst("\\.[^.]+$", "");
        Path outAsm = outDir.resolve(baseName + ".s");
        Files.writeString(outAsm, asmCode, StandardCharsets.UTF_8);

        System.out.println("ACEPTADO -> Generado: " + outAsm);
        return true;
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.err.println("Uso: java CompilerMain archivo1.c [archivo2.c ...]");
            System.exit(2);
        }
        boolean allOk = true;
        for (String arg : args) {
            if (!compileFile(Paths.get(arg))) {
                allOk = false;
            }
        }
        if (!allOk) {
            System.exit(1);
        }
    }
}