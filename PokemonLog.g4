grammar PokemonLog;

// ANALISIS SINTACTICO. Un token representa una palabra.
gameLog: setupBlock turnBlock+ winnerLine EOF;
setupBlock: SETUP_LINE setupLine*;
setupLine: coinChoice | coinWinner | turnOrder | openingHand | mulliganLine
         | mulliganRevealLine | mulliganExtraDrawLine | drawLine | detail | playLine;
turnBlock: TURN_LINE action*;
action: drawLine | drawPlayLine | playLine | attachLine | evolveLine | attackLine
      | abilityLine | knockoutLine | prizeLine | endTurnLine | switchLine
      | activeLine | retreatLine | shuffleLine | discardLine | moveLine
      | handLine | damageLine | healingLine | preventionLine | timeoutLine
      | chosenAttackLine | damageCounterLine | detail;
detail: detailDrawnLine | detailDamageLine | bulletLine;

// ANALISIS LEXICO: las denominaciones se enumeran DENTRO de esta gramática.
IGNORAR: [.]+ -> skip; // Ignorar los caracteres que no tengan relevancia sintactica
                       // (como el punto, que no aporta ninguna informacion), simplificando la gramatica
N: '\r'? '\n' | '\r' | EOF;
SPACE: [ \t]+;
fragment OPT: [ \t]*;
P: [a-zA-Z_\u00C0-\u017F-]+; // Palabra
POSS: P ('\'' | '’') 's'; // Posesivo
TEXT: P+;
DIGITS: [0-9]+;
DASH: '-' SPACE;
BUL: OPT '•' SPACE;
PALABRA: P | POSS;

SETUP_LINE: 'Setup' N;
TURN_LINE: POSS ' Turn' N;
coinChoice: P ' chose ' ('heads'|'tails') ' for the opening coin flip' N;
coinWinner: P ' won the coin toss' N;
turnOrder: P ' decided to go ' ('first'|'second') N;
openingHand: P ' drew ' DIGITS ' cards for the opening hand' N;
detailDrawnLine: DASH DIGITS ' drawn cards' N;
mulliganLine: P ' took ' ('a mulligan' | DIGITS ' mulligans') N;
mulliganRevealLine: DASH 'Cards revealed from Mulligan ' DIGITS N;
mulliganExtraDrawLine: P ' drew ' DIGITS ' more ' ('card'|'cards')
    ' because ' P ' took at least ' DIGITS ' mulligan' 's'? N;

// ATTACK_LINE antes de ABILITY_LINE: daño explícito = ataque.
attackLine: POSS ' ' P+ ' used ' TEXT ' on ' POSS ' ' P+ ' for ' DIGITS ' damage'
    (' ' POSS ' ' P+ ' took '
      (DIGITS ' more damage because of ' TEXT ' Weakness'
      | '-'? DIGITS ' less damage because of ' TEXT ' Resistance'))? N;
abilityLine: POSS ' ' P+ ' used ' TEXT N;
knockoutLine: POSS ' ' P+ ' was Knocked Out!' N;
prizeLine: P ' took ' ('a Prize card' | DIGITS ' Prize cards') N;
endTurnLine: P ' ended their turn' N;
timeoutLine: P ' didn\'t take an action in time' N;
chosenAttackLine: DASH P ' chose ' TEXT N;

playLine: P ' played ' (
      P+ (' to the Bench' | ' to the Active Spot')
    | P+ ' to the Stadium spot'
    | P+
    ) N;
// Accion compuesta que en un solo evento roba una carta y la coloca en banca.
// Debe preceder a DRAW_LINE: el nombre entero podria confundirse con P+.
drawPlayLine: DASH? P ' drew ' P+ ' and played it to the Bench' N;
drawLine: DASH? P ' drew ' ('a card' | DIGITS ' cards and played them to the Bench' | DIGITS ' cards' | P+) N;
attachLine: DASH? P ' attached ' P+ ' to ' P+ (' on the Bench' | ' in the Active Spot') N;
evolveLine: DASH? P ' evolved ' P+ ' to ' P+ (' on the Bench' | ' in the Active Spot') N;
switchLine: DASH POSS ' ' P+ ' was switched with ' POSS ' ' P+ ' to become the Active Pok\u00E9mon' N;
activeLine: POSS ' ' P+ ' is now in the Active Spot' N;
retreatLine: P ' retreated ' P+ ' to the Bench' N;
shuffleLine: DASH? P ' shuffled ' ('their deck' | DIGITS ' cards into their deck' | P+ ' into their deck') N;
discardLine: DASH? (P ' discarded ' (DIGITS ' cards' | P+)
    | DIGITS ' cards were discarded from ' POSS ' ' P+
    | P+ ' was discarded from ' POSS ' ' P+) N;
moveLine: DASH P ' moved ' POSS ' ' (DIGITS ' cards' | P+) ' to their hand' N;
handLine: ('A card' | P+) ' was added to ' POSS ' hand' N;
// Un contador de dano equivale a diez puntos de dano en el juego.
damageCounterLine: DASH P ' put ' DIGITS ' damage counters on ' POSS ' ' P+ N;
damageLine: DASH POSS ' ' P+ ' took ' DIGITS ' damage' N;
healingLine: DASH POSS ' ' P+ ' healed ' DIGITS ' damage' N;
preventionLine: DASH 'Damage to ' P+ ' was prevented' N;
detailDamageLine: DASH 'Damage breakdown:' N;
// Viñetas: lista de cartas conocidas o desglose de daño numérico.
bulletLine: BUL ((P ' '?)+ (', ' (P ' '?)+)* | TEXT ' damage') N; // (P ' '?)+ significa varias palabras
                                                                  // separadas por un espacio (o no), si el lexer ignorase
                                                                  // espacios, seria solo P+
winnerLine: ('All Prize cards taken' | 'Opponent conceded'
    | 'Opponent was inactive for too long' | 'You conceded') SPACE P ' wins' N;
EMPTY_LINE: OPT ('\r'? '\n' | '\r') -> skip;
