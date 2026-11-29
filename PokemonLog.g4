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
playLine: PLAY_LINE;
attachLine: ATTACH_LINE;
evolveLine: EVOLVE_LINE;
attackLine: ATTACK_LINE;
abilityLine: ABILITY_LINE;
knockoutLine: KNOCKOUT_LINE;
prizeLine: PRIZE_LINE;
endTurnLine: END_TURN_LINE;
timeoutLine: TIMEOUT_LINE;
chosenAttackLine: CHOSEN_ATTACK_LINE;
switchLine: SWITCH_LINE;
activeLine: ACTIVE_LINE;
retreatLine: RETREAT_LINE;
shuffleLine: SHUFFLE_LINE;
discardLine: DISCARD_LINE;
moveLine: MOVE_LINE;
handLine: HAND_LINE;
damageLine: SELF_DAMAGE_LINE;
healingLine: HEAL_LINE;
preventionLine: PREVENT_LINE;
detail: DETAIL_DRAWN_LINE | DETAIL_DAMAGE_LINE | bulletLine;
winnerLine: WINNER_LINE;

// ANALISIS LEXICO: las denominaciones se enumeran DENTRO de esta gramática.
N: '\r'? '\n' | '\r' | EOF;
fragment SPACE: [ \t]+;
fragment OPT: [ \t]*;
P: [a-zA-Z0-9_\u00C0-\u017F-]+; // Palabra
POSS: P ('\'' | '’') 's'; // Posesivo
fragment TEXT: P+;
DIGITS: [0-9]+;
DASH: '-' SPACE;
BUL: OPT '•' SPACE;
PALABRA: P | POSS;

SETUP_LINE: 'Setup' N;
TURN_LINE: POSS ' Turn' N;
coinChoice: P ' chose ' ('heads'|'tails') ' for the opening coin flip.' N;
coinWinner: P ' won the coin toss.' N;
turnOrder: P ' decided to go ' ('first'|'second') '.' N;
openingHand: P ' drew ' DIGITS ' cards for the opening hand.' N;
DETAIL_DRAWN_LINE: DASH DIGITS ' drawn cards.' N;
mulliganLine: P ' took ' ('a mulligan' | DIGITS ' mulligans') '.' N;
mulliganRevealLine: DASH 'Cards revealed from Mulligan ' DIGITS N;
mulliganExtraDrawLine: P ' drew ' DIGITS ' more ' ('card'|'cards')
    ' because ' P ' took at least ' DIGITS ' mulligan' 's'? '.' N;

// ATTACK_LINE antes de ABILITY_LINE: daño explícito = ataque.
ATTACK_LINE: POSS ' ' P+ ' used ' TEXT ' on ' POSS ' ' P+ ' for ' DIGITS ' damage.'
    (' ' POSS ' ' P+ ' took '
      (DIGITS ' more damage because of ' TEXT ' Weakness.'
      | '-'? DIGITS ' less damage because of ' TEXT ' Resistance.'))? N;
ABILITY_LINE: POSS ' ' P+ ' used ' TEXT '.' N;
KNOCKOUT_LINE: POSS ' ' P+ ' was Knocked Out!' N;
PRIZE_LINE: P ' took ' ('a Prize card' | DIGITS ' Prize cards') '.' N;
END_TURN_LINE: P ' ended their turn.' N;
TIMEOUT_LINE: P ' didn\'t take an action in time.' N;
CHOSEN_ATTACK_LINE: DASH P ' chose ' TEXT N;

PLAY_LINE: P ' played ' (
      P+ (' to the Bench' | ' to the Active Spot')
    | P+ ' to the Stadium spot'
    | P+
    ) '.' N;
// Accion compuesta que en un solo evento roba una carta y la coloca en banca.
// Debe preceder a DRAW_LINE: el nombre entero podria confundirse con P+.
drawPlayLine: DASH? P ' drew ' P+ ' and played it to the Bench.' N;
drawLine: DASH? P ' drew ' ('a card' | DIGITS ' cards and played them to the Bench' | DIGITS ' cards' | P+) '.' N;
ATTACH_LINE: DASH? P ' attached ' P+ ' to ' P+ (' on the Bench.' | ' in the Active Spot.') N;
EVOLVE_LINE: DASH? P ' evolved ' P+ ' to ' P+ (' on the Bench.' | ' in the Active Spot.') N;
SWITCH_LINE: DASH POSS ' ' P+ ' was switched with ' POSS ' ' P+ ' to become the Active Pok\u00E9mon.' N;
ACTIVE_LINE: POSS ' ' P+ ' is now in the Active Spot.' N;
RETREAT_LINE: P ' retreated ' P+ ' to the Bench.' N;
SHUFFLE_LINE: DASH? P ' shuffled ' ('their deck' | DIGITS ' cards into their deck' | P+ ' into their deck') '.' N;
DISCARD_LINE: DASH? (P ' discarded ' (DIGITS ' cards' | P+)
    | DIGITS ' cards were discarded from ' POSS ' ' P+
    | P+ ' was discarded from ' POSS ' ' P+) '.' N;
MOVE_LINE: DASH P ' moved ' POSS ' ' (DIGITS ' cards' | P+) ' to their hand.' N;
HAND_LINE: ('A card' | P+) ' was added to ' POSS ' hand.' N;
// Un contador de dano equivale a diez puntos de dano en el juego.
damageCounterLine: DASH P ' put ' DIGITS ' damage counters on ' POSS ' ' P+ '.' N;
SELF_DAMAGE_LINE: DASH POSS ' ' P+ ' took ' DIGITS ' damage.' N;
HEAL_LINE: DASH POSS ' ' P+ ' healed ' DIGITS ' damage.' N;
PREVENT_LINE: DASH 'Damage to ' P+ ' was prevented.' N;
DETAIL_DAMAGE_LINE: DASH 'Damage breakdown:' N;
// Viñetas: lista de cartas conocidas o desglose de daño numérico.
bulletLine: BUL (P+ (', ' P+)* | TEXT ' damage') N;
WINNER_LINE: ('All Prize cards taken.' | 'Opponent conceded.'
    | 'Opponent was inactive for too long.' | 'You conceded.') SPACE P ' wins.' N;
EMPTY_LINE: OPT ('\r'? '\n' | '\r') -> skip;
