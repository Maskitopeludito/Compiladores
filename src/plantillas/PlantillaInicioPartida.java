package plantillas;

import java.util.ArrayList;
import traductorTexto.Plantilla;
import traductorTexto.Accion;

public class PlantillaInicioPartida extends Plantilla {
    public PlantillaInicioPartida() {
        lista_fusiones = new ArrayList<>();
        lista_fusiones.add(new ArrayList<>());
        lista_fusiones.get(0).add(Accion.Tipo.COIN_CHOICE);
        lista_fusiones.get(0).add(Accion.Tipo.COIN_WINNER);
        lista_fusiones.get(0).add(Accion.Tipo.TURN_ORDER);
    }

    @Override
    public ArrayList<ArrayList<Accion.Tipo>> getListaFusiones() {
        return lista_fusiones;
    }

    @Override
    public String formatear(ArrayList<Accion> acciones_a_fusionar) {
        /* Referencias:
           - https://www.baeldung.com/java-multiline-string
           - https://www.w3schools.com/java/ref_string_format.asp
           - https://stackoverflow.com/questions/878573/does-java-have-support-for-multiline-strings

           Usamos concatenación de cadenas, porque una cadena con triple comillas añade nuevas líneas automáticamente,
           lo cual no queremos.
        */
        String frase = "The battle begins, ladies and gentlemen, on one side of the table, "
         + "we have, %s, on the other one, %s. May the best win!";

        Accion accion_inicio_partida = acciones_a_fusionar.get(0);
        return String.format(frase, accion_inicio_partida.getAdjetivo(0),
         accion_inicio_partida.getAdjetivo(1));
    }
}
