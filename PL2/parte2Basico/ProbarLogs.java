import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public class ProbarLogs {
    public static void main(String[] args) throws Exception {
        int ok=0;
        String[] validos={"DrCompiler_Log_1.txt","DrCompiler_Log_2.txt","DrCompiler_Log_3.txt","DrCompiler_Log_4.txt","DrCompiler_Log_6.txt","DrCompiler_Log_7.txt","DrCompiler_Log_8.txt"};
        for(String file:validos) {
            if(Main.analizar(Paths.get(file))) {System.out.println("OK log válido "+file);ok++;}
            else System.out.println("FALLO log válido "+file);
        }
        String[] invalidos={"pruebas_invalidas/linea_inventada.txt","pruebas_invalidas/sin_cierre.txt","pruebas_invalidas/carta_inventada.txt","pruebas_invalidas/pokemon_inventado.txt"};
        for(String file:invalidos) {
            if(!Main.analizar(Paths.get(file))) {System.out.println("OK rechazo "+file);ok++;}
            else System.out.println("FALLO aceptación indebida "+file);
        }
        System.out.println("TOTAL: "+ok+"/11");
        if(ok!=11)System.exit(1);
    }
}
