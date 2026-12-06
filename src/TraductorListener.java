public class TraductorListener extends PokemonLogBaseListener implements PokemonLogListener {
    /* Referencias:
       - https://www.w3schools.com/java/java_constructors.asp
    */
    private GeneradorTexto gen_texto;

    public TraductorListener(GeneradorTexto gen_texto) {
        this.gen_texto = gen_texto;
    }

    @Override
    public void enterGameLog(PokemonLogParser.GameLogContext ctx) {
        gen_texto.ensamblar(GeneradorTexto.Sentencia.INICIO_PARTIDA);
    }
}
