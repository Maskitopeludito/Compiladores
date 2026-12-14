package traductorTexto;

import java.util.ArrayList;

public class Accion {
    /* Referencias:
       - https://www.w3schools.com/java/java_enums.asp
    */
    public enum Tipo {
        INICIO_PARTIDA,
        COIN_CHOICE,
        COIN_WINNER,
        TURN_ORDER,
        OPENING_HAND
    }

    private Tipo tipo;
    private ArrayList<String> adjetivos;

    public Accion(Tipo tipo, ArrayList<String> adjetivos) {
        this.tipo = tipo;
        this.adjetivos = adjetivos; // Decimos que una acción tiene adjetivos que especifican su contexto
                                    // por ejemplo, para INICIO_PARTIDA serán los nombres de los jugadores
        System.out.println(adjetivos); // Temporal, para depurar, util para escribir el código de las plantillas
    }

    public String getAdjetivo(int indice) {
        return adjetivos.get(indice);
    }

    public ArrayList<String> getAdjetivos() {
        return adjetivos;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
