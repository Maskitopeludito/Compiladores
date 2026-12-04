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
T_THE: 'the';

N: '\r'? '\n' | '\r';
P: [a-zA-Z_\u00C0-\u017F:()]+; // Palabra
POSS: P ('\'' | '’') 's'; // Posesivo
text: (P | DASH)+; // El texto también puede tener guiones, que es un token por separado, lo más sencillo es que texto
                   // sea una regla del parser (referencia: https://stackoverflow.com/questions/41421644/antlr4-how-to-build-a-grammar-allowed-keywords-as-identifier)
DIGITS: [0-9]+;
DASH: '-';
BUL: '•';
palabra: P | POSS | DASH | T_THE; // Palabra (con, o sin posesivo) debe ser una regla del parser, un lexema no puede representar varios tokens a la vez

SETUP_LINE: 'Setup' N;
turnLine: POSS 'Turn' N;
coinChoice: P 'chose' ('heads'|'tails') 'for' T_THE 'opening' 'coin' 'flip' N;
coinWinner: P 'won' T_THE 'coin' 'toss' N;
turnOrder: P 'decided' 'to' 'go' ('first'|'second') N;
openingHand: P 'drew' DIGITS 'cards' 'for' T_THE 'opening' 'hand' N;
detailDrawnLine: DASH DIGITS 'drawn' 'cards' N;
mulliganLine: P 'took' ('a' 'mulligan' | DIGITS 'mulligans') N;
mulliganRevealLine: DASH 'Cards' 'revealed' 'from' 'Mulligan' DIGITS N;
mulliganExtraDrawLine: P 'drew' DIGITS 'more' ('card'|'cards')
    'because' P 'took' 'at' 'least' DIGITS 'mulligan' 's'? N;

// ATTACK_LINE antes de ABILITY_LINE: daño explícito = ataque.
attackLine: POSS P+ 'used' text 'on' POSS P+ 'for' DIGITS 'damage'
    (POSS P+ 'took'
      (DIGITS 'more' 'damage' 'because' 'of' text 'Weakness'
      | DASH? DIGITS 'less' 'damage' 'because' 'of' text 'Resistance'))? N;
abilityLine: POSS P+ 'used' palabra+ N;
knockoutLine: POSS P+ 'was' 'Knocked' 'Out!' N;
prizeLine: P 'took' ('a' 'Prize' 'card' | DIGITS 'Prize' 'cards') N;
endTurnLine: P 'ended' 'their' 'turn' N;
timeoutLine: P 'didn\'t' 'take' 'an' 'action' 'in' 'time' N;
chosenAttackLine: DASH P 'chose' text N;

playLine: P 'played' (
      palabra+ ('to' T_THE 'Bench' | 'to' T_THE 'Active' 'Spot')
    | palabra+ 'to' T_THE 'Stadium' 'spot'
    | palabra+
    ) N;
// Accion compuesta que en un solo evento roba una carta y la coloca en banca.
// Debe preceder a DRAW_LINE: el nombre entero podria confundirse con P+.
drawPlayLine: DASH? P 'drew' palabra+ 'and' 'played' 'it' 'to' T_THE 'Bench' N;
drawLine: DASH? P 'drew' ('a' 'card' | DIGITS 'cards' 'and' 'played' 'them' 'to' T_THE 'Bench' | DIGITS 'cards' | (palabra+)) N;
attachLine: DASH? P 'attached' P+ 'to' P+ ('on' T_THE 'Bench' | 'in' T_THE 'Active' 'Spot') N;
evolveLine: DASH? P 'evolved' P+ 'to' P+ ('on' T_THE 'Bench' | 'in' T_THE 'Active' 'Spot') N;
switchLine: DASH POSS P+ 'was' 'switched' 'with' POSS P+ 'to' 'become' T_THE 'Active' 'Pok\u00E9mon' N;
activeLine: POSS P+ 'is' 'now' 'in' T_THE 'Active' 'Spot' N;
retreatLine: P 'retreated' P+ 'to' T_THE 'Bench' N;
shuffleLine: DASH? P 'shuffled' ('their' 'deck' | DIGITS 'cards' 'into' 'their' 'deck' | P+ 'into' 'their' 'deck') N;
discardLine: DASH? (P 'discarded' (DIGITS 'cards' | P+)
    | DIGITS 'cards' 'were' 'discarded' 'from' POSS P+
    | P+ 'was' 'discarded' 'from' POSS P+) N;
moveLine: DASH P 'moved' POSS (DIGITS 'cards' | P+) 'to' 'their' 'hand' N;
handLine: ('A' 'card' | P+) 'was' 'added' 'to' POSS 'hand' N;
// Un contador de dano equivale a diez puntos de dano en el juego.
damageCounterLine: DASH P 'put' DIGITS 'damage' 'counters' 'on' POSS P+ N;
damageLine: DASH POSS P+ 'took' DIGITS 'damage' N;
healingLine: DASH POSS P+ 'healed' DIGITS 'damage' N;
preventionLine: DASH 'Damage' 'to' P+ 'was' 'prevented' N;
detailDamageLine: DASH 'Damage' 'breakdown:' N;
// Viñetas: lista de cartas conocidas o desglose de daño numérico.
bulletLine: BUL ((','? (palabra+))* | // (','? (palabra+))* es una lista de palabras separadas por coma
            ((text 'damage:') | '(Item)' text) DIGITS 'damage') N N?; // Pueden haber dos nuevas líneas (tras "Damage breakdown")
winnerLine: ('All' 'Prize' 'cards' 'taken' | 'Opponent' 'conceded'
    | 'Opponent' 'was' 'inactive' 'for' 'too' 'long' | 'You' 'conceded') P 'wins';
