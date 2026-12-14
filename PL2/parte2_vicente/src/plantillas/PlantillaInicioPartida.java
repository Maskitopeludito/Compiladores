package plantillas;

import java.util.*;
import traductorTexto.Plantilla;
import traductorTexto.Accion;

public class PlantillaInicioPartida extends Plantilla {
    public PlantillaInicioPartida() {
        lista_fusiones = new ArrayList<>();
        lista_fusiones.add(new ArrayList<>(Arrays.asList(
            Accion.Tipo.COIN_CHOICE,
            Accion.Tipo.COIN_WINNER,
            Accion.Tipo.TURN_ORDER,
            Accion.Tipo.OPENING_HAND,
            Accion.Tipo.OPENING_HAND
        )));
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

        // https://www.geeksforgeeks.org/java/arraylist-sublist-method-in-java-with-examples/
        List<Accion> lista_sacar_cartas = acciones_a_fusionar.subList(4, acciones_a_fusionar.size());

        // Ambas tienen el mismo número de cartas, así que cogemos la primera, el adjetivo uno es el número de cartas
        frase_fmt += String.format(" And now they both draw %s cards", lista_sacar_cartas.get(0).getAdjetivo(1));
        for (Accion sacar_cartas : lista_sacar_cartas) {
            // En las dos acciones de sacar cartas, comprobar si tenemos la lista de cartas
            ArrayList<String> adjetivos = sacar_cartas.getAdjetivos();
            List<String> lista_cartas = adjetivos.subList(2, adjetivos.size());
            if (!lista_cartas.isEmpty()) {
                frase_fmt += String.format(". Hmm, it seems we can take a peek at %s cards, he draws %s",
                    adjetivos.get(0), String.join(", ", lista_cartas));
            }
        }

        return frase_fmt;
    }
}
