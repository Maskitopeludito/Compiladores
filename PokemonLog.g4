grammar PokemonLog;

// ANALISIS SINTACTICO. Un token representa una palabra.
gameLog: setupBlock turnBlock+ winnerLine EOF;
setupBlock: SETUP_LINE setupLine* N;
setupLine: coinChoice | coinWinner | turnOrder | openingHand | mulliganLine
         | mulliganRevealLine | mulliganExtraDrawLine | drawLine | detail | playLine;
turnBlock: turnLine action* N?; // Puede no haber nueva línea si es fin de partida
action: drawLine | drawPlayLine | playLine | attachLine | evolveLine | attackLine
      | abilityLine | knockoutLine | prizeLine | endTurnLine | switchLine
      | activeLine | retreatLine | shuffleLine | discardLine | moveLine
      | handLine | damageLine | healingLine | preventionLine | timeoutLine
      | chosenAttackLine | damageCounterLine | detail;
detail: detailDrawnLine | detailDamageLine | bulletLine;

// ANALISIS LEXICO: las denominaciones se enumeran DENTRO de esta gramática.
IGNORAR: [ \t.]+ -> skip; // Ignorar los caracteres que no tengan relevancia sintactica
                          // (como el punto, que no aporta ninguna informacion), simplificando la gramatica

// Misma referencia que regla 'text' (permitir palabras reservadas en gramática)
T_OF: 'of';
T_TO: 'to';
T_THE: 'the';
T_WEAKNESS: 'Weakness';

N: '\r'? '\n' | '\r';
P: [a-zA-Z_\u00C0-\u017F:()]+; // Palabra
text: palabra+; // El texto también puede tener guiones, que es un token por separado, lo más sencillo es que texto
                // sea una regla del parser (referencia: https://stackoverflow.com/questions/41421644/antlr4-how-to-build-a-grammar-allowed-keywords-as-identifier)
DIGITS: [0-9]+;
DASH: '-';
BUL: '•';

// Palabra (con, o sin posesivo) debe ser una regla del parser, un lexema no puede representar varios tokens a la vez
palabra: P | DASH | T_THE | T_WEAKNESS | T_TO | T_OF;

nombre_jugador: (P | DIGITS)+; // El nombre del jugador puede contener números
posesivo: (palabra | nombre_jugador) ('\'' | '’') 's';

SETUP_LINE: 'Setup' N;
turnLine: posesivo 'Turn' N;
coinChoice: nombre_jugador 'chose' ('heads'|'tails') 'for' T_THE 'opening' 'coin' 'flip' N;
coinWinner: nombre_jugador 'won' T_THE 'coin' 'toss' N;
turnOrder: nombre_jugador 'decided' T_TO 'go' ('first'|'second') N;
openingHand: nombre_jugador 'drew' DIGITS 'cards' 'for' T_THE 'opening' 'hand' N;
detailDrawnLine: DASH DIGITS 'drawn' 'cards' N;
mulliganLine: nombre_jugador 'took' ('a' 'mulligan' | DIGITS 'mulligans') N;
mulliganRevealLine: DASH 'Cards' 'revealed' 'from' 'Mulligan' DIGITS N;
mulliganExtraDrawLine: nombre_jugador 'drew' DIGITS 'more' ('card'|'cards')
    'because' P 'took' 'at' 'least' DIGITS 'mulligan' 's'? N;

// ATTACK_LINE antes de ABILITY_LINE: daño explícito = ataque.
attackLine: posesivo P+ 'used' text 'on' posesivo P+ 'for' DIGITS 'damage'
    (posesivo P+ 'took'
      (DIGITS 'more' 'damage' 'because' T_OF text T_WEAKNESS
      | DASH? DIGITS 'less' 'damage' 'because' T_OF text 'Resistance'))? N;
abilityLine: posesivo P+ 'used' palabra+ N;
knockoutLine: posesivo P+ 'was' 'Knocked' 'Out!' N;
prizeLine: nombre_jugador 'took' ('a' 'Prize' 'card' | DIGITS 'Prize' 'cards') N;
endTurnLine: nombre_jugador 'ended' 'their' 'turn' N;
timeoutLine: nombre_jugador 'didn\'t' 'take' 'an' 'action' 'in' 'time' N;
chosenAttackLine: DASH P 'chose' text N;

playLine: nombre_jugador 'played' (
      (posesivo | palabra)+ (T_TO T_THE 'Bench' | T_TO T_THE 'Active' 'Spot')
    | palabra+ T_TO T_THE 'Stadium' 'spot'
    | (posesivo | palabra)+
    ) N;
// Accion compuesta que en un solo evento roba una carta y la coloca en banca.
// Debe preceder a DRAW_LINE: el nombre entero podria confundirse con P+.
drawPlayLine: DASH? nombre_jugador 'drew' (palabra | posesivo)+ 'and' 'played' 'it' T_TO T_THE 'Bench' N;
drawLine: DASH? nombre_jugador 'drew' ('a' 'card' | DIGITS 'cards' 'and' 'played' 'them' T_TO T_THE 'Bench' | DIGITS 'cards' | ((palabra | posesivo)+)) N;
attachLine: DASH? nombre_jugador 'attached' (posesivo | palabra)+ T_TO posesivo? P+ ('on' T_THE 'Bench' | 'in' T_THE 'Active' 'Spot') N;
evolveLine: DASH? nombre_jugador 'evolved' P+ T_TO P+ ('on' T_THE 'Bench' | 'in' T_THE 'Active' 'Spot') N;
switchLine: DASH posesivo P+ 'was' 'switched' 'with' posesivo P+ T_TO 'become' T_THE 'Active' 'Pok\u00E9mon' N;
activeLine: posesivo P+ 'is' 'now' 'in' T_THE 'Active' 'Spot' N;
retreatLine: nombre_jugador 'retreated' P+ T_TO T_THE 'Bench' N;
shuffleLine: DASH? nombre_jugador 'shuffled' ('their' 'deck' | DIGITS 'cards' 'into' 'their' 'deck' | P+ 'into' 'their' 'deck') N;
discardLine: DASH? (nombre_jugador 'discarded' (DIGITS 'cards' | P+)
    | DIGITS 'cards' 'were' 'discarded' 'from' posesivo P+
    | P+ 'was' 'discarded' 'from' posesivo P+) N;
moveLine: DASH nombre_jugador 'moved' posesivo (DIGITS 'cards' | P+) T_TO 'their' 'hand' N;
handLine: ('A' 'card' | P+) 'was' 'added' T_TO posesivo 'hand' N;
// Un contador de dano equivale a diez puntos de dano en el juego.
damageCounterLine: DASH P 'put' DIGITS 'damage' 'counters' 'on' posesivo P+ N;
damageLine: DASH posesivo P+ 'took' DIGITS 'damage' N;
healingLine: DASH posesivo P+ 'healed' DIGITS 'damage' N;
preventionLine: DASH 'Damage' T_TO P+ 'was' 'prevented' N;
detailDamageLine: DASH 'Damage' 'breakdown:' N;
// Viñetas: lista de cartas conocidas o desglose de daño numérico.
bulletLine: BUL ((','? (palabra+))* | // (','? (palabra+))* es una lista de palabras separadas por coma
            text 'damage:'? DIGITS 'damage') N N?; // Pueden haber dos nuevas líneas (tras "Damage breakdown")
winnerLine: ('All' 'Prize' 'cards' 'taken' | 'Opponent' 'conceded'
    | 'Opponent' 'was' 'inactive' 'for' 'too' 'long' | 'You' 'conceded') nombre_jugador 'wins';
