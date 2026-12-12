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
        String frase = "The battle begins, ladies and gentlemen, on one side of the table, " +
         "we have, %s, on the other one, %s. May the best win!. " +
         "%s has chosen %s!... What expectation!. Aaaaand, he %s! the public ";

        Accion inicio_partida = acciones_a_fusionar.get(0);
        Accion tirar_moneda = acciones_a_fusionar.get(1);
        Accion ganar_moneda = acciones_a_fusionar.get(2);
        Accion orden_turno = acciones_a_fusionar.get(3);

        String jugador_tira_moneda = tirar_moneda.getAdjetivo(0);
        String jugador_ganador_moneda = ganar_moneda.getAdjetivo(0);
        boolean ganado_moneda = jugador_tira_moneda.equals(jugador_ganador_moneda);

        String frase_fmt = String.format(frase, inicio_partida.getAdjetivo(0),
         inicio_partida.getAdjetivo(1), jugador_tira_moneda, tirar_moneda.getAdjetivo(1),
         ganado_moneda ? "won" : "lost");

        if (ganado_moneda) {
            frase_fmt += "rejoices!. ";
            frase_fmt += String.format("He has chosen to go %s, a wise decision.",
                         orden_turno.getAdjetivo(0));
        } else {
            frase_fmt += "did not expect that";
            frase_fmt += String.format(". The rival does not waste this opportunity, he will go %s.",
                         orden_turno.getAdjetivo(0));
        }

        return frase_fmt;
    }
}
