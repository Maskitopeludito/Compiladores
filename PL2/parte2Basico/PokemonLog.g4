grammar PokemonLog;

// ANALISIS SINTACTICO. Un token representa una linea completa.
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
coinChoice: COIN_CHOICE_LINE;
coinWinner: COIN_WIN_LINE;
turnOrder: TURN_ORDER_LINE;
openingHand: OPENING_HAND_LINE;
mulliganLine: MULLIGAN_LINE;
mulliganRevealLine: MULLIGAN_REVEAL_LINE;
mulliganExtraDrawLine: MULLIGAN_EXTRA_DRAW_LINE;
drawLine: DRAW_LINE;
drawPlayLine: DRAW_PLAY_LINE;
damageCounterLine: DAMAGE_COUNTER_LINE;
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
detail: DETAIL_DRAWN_LINE | DETAIL_DAMAGE_LINE | BULLET_LINE;
winnerLine: WINNER_LINE;

// ANALISIS LEXICO: las denominaciones se enumeran DENTRO de esta gramática.
// Los fragmentos POKEMON_NAME, TRAINER_NAME y ENERGY_NAME representan
// las 142 cartas del conjunto de pruebas. No producen tokens aislados:
// participan en los tokens de línea del formato de los registros.
// Los nombres de ataques y habilidades NO son cartas y siguen libres.
// Para añadir una carta es necesario cambiar el fragmento y regenerar ANTLR.
fragment N: '\r'? '\n' | '\r' | EOF;
fragment SPACE: [ \t]+;
fragment OPT: [ \t]*;
fragment P: [a-zA-Z0-9_\u00C0-\u017F-]+;
fragment POSS: P ('\'' | '’') 's';
fragment TEXT: ~[\r\n]+?;
fragment DIGITS: [0-9]+;
fragment DASH: '-' SPACE;
fragment BUL: OPT '•' SPACE;
fragment POKEMON_NAME
    : 'Steven\'s Metagross ex'
    | 'Lillie\'s Clefairy ex'
    | 'Teal Mask Ogerpon ex'
    | 'Mega Charizard X ex'
    | 'Mega Charizard Y ex'
    | 'Mega Eelektross ex'
    | 'Ethan\'s Sudowoodo'
    | 'Mega Manectric ex'
    | 'Mega Sharpedo ex'
    | 'Mega Skarmory ex'
    | 'Mega Venusaur ex'
    | 'Mega Lucario ex'
    | 'Steven\'s Beldum'
    | 'Steven\'s Metang'
    | 'Fezandipiti ex'
    | 'Mega Latias ex'
    | 'Mega Mawile ex'
    | 'N\'s Darmanitan'
    | 'N\'s Zoroark ex'
    | 'Dragapult ex'
    | 'Hydreigon ex'
    | 'Jellicent ex'
    | 'N\'s Darumaka'
    | 'N\'s Reshiram'
    | 'Pecharunt ex'
    | 'Dudunsparce'
    | 'Genesect ex'
    | 'Oricorio ex'
    | 'Reshiram ex'
    | 'Charmander'
    | 'Charmeleon'
    | 'N\'s Zekrom'
    | 'Toxtricity'
    | 'Bulbasaur'
    | 'Chikorita'
    | 'Dunsparce'
    | 'Eelektrik'
    | 'Electrike'
    | 'Fan Rotom'
    | 'Meowth ex'
    | 'Munkidori'
    | 'N\'s Zorua'
    | 'Zekrom ex'
    | 'Carvanha'
    | 'Drakloak'
    | 'Dusclops'
    | 'Dusknoir'
    | 'Frillish'
    | 'Hariyama'
    | 'Hoothoot'
    | 'Lunatone'
    | 'Makuhita'
    | 'Meganium'
    | 'Zweilous'
    | 'Bayleef'
    | 'Duskull'
    | 'Ivysaur'
    | 'Noctowl'
    | 'Okidogi'
    | 'Seviper'
    | 'Shaymin'
    | 'Shuckle'
    | 'Solrock'
    | 'Sylveon'
    | 'Zeraora'
    | 'Dreepy'
    | 'Elgyem'
    | 'Latios'
    | 'Mew ex'
    | 'Rabsca'
    | 'Rellor'
    | 'Tynamo'
    | 'Deino'
    | 'Eevee'
    | 'Riolu'
    | 'Toxel'
    ;

fragment TRAINER_NAME
    : 'Iris\'s Fighting Spirit'
    | 'Lillie\'s Determination'
    | 'Black Belt\'s Training'
    | 'Rust Syndicate Grunt'
    | 'Team Rocket\'s Petrel'
    | 'Janine\'s Secret Art'
    | 'Buddy-Buddy Poffin'
    | 'Colress\'s Tenacity'
    | 'Forest of Vitality'
    | 'Wally\'s Compassion'
    | 'Premium Power Pro'
    | 'Redeemable Ticket'
    | 'Academy at Night'
    | 'Bug Catching Set'
    | 'Energy Retrieval'
    | 'Gravity Mountain'
    | 'Precious Trolley'
    | 'Energy Recycler'
    | 'Grimsley\'s Move'
    | 'Night Stretcher'
    | 'Full Metal Lab'
    | 'Binding Mochi'
    | 'Boss\'s Orders'
    | 'Energy Search'
    | 'Fighting Gong'
    | 'Jamming Tower'
    | 'Prime Catcher'
    | 'Firebreather'
    | 'Maximum Belt'
    | 'Unfair Stamp'
    | 'Air Balloon'
    | 'Battle Cage'
    | 'Hero\'s Cape'
    | 'Mega Signal'
    | 'Grand Tree'
    | 'Lana\'s Aid'
    | 'N\'s Castle'
    | 'Powerglass'
    | 'Rare Candy'
    | 'Secret Box'
    | 'Ultra Ball'
    | 'N\'s PP Up'
    | 'Salvatore'
    | 'Poké Pad'
    | 'Tarragon'
    | 'Carmine'
    | 'Crispin'
    | 'Canari'
    | 'Cyrano'
    | 'Switch'
    | 'Gwynn'
    | 'Hilda'
    | 'Judge'
    | 'Dawn'
    ;

fragment ENERGY_NAME
    : 'Basic Lightning Energy'
    | 'Basic Darkness Energy'
    | 'Basic Fighting Energy'
    | 'Rocky Fighting Energy'
    | 'Basic Psychic Energy'
    | 'Basic Grass Energy'
    | 'Basic Metal Energy'
    | 'Basic Water Energy'
    | 'Basic Fire Energy'
    | 'Neo Upper Energy'
    | 'Legacy Energy'
    | 'Prism Energy'
    ;

fragment CARD_NAME: POKEMON_NAME | TRAINER_NAME | ENERGY_NAME;

SETUP_LINE: 'Setup' N;
TURN_LINE: POSS ' Turn' N;
COIN_CHOICE_LINE: P ' chose ' ('heads'|'tails') ' for the opening coin flip.' N;
COIN_WIN_LINE: P ' won the coin toss.' N;
TURN_ORDER_LINE: P ' decided to go ' ('first'|'second') '.' N;
OPENING_HAND_LINE: P ' drew ' DIGITS ' cards for the opening hand.' N;
DETAIL_DRAWN_LINE: DASH DIGITS ' drawn cards.' N;
MULLIGAN_LINE: P ' took ' ('a mulligan' | DIGITS ' mulligans') '.' N;
MULLIGAN_REVEAL_LINE: DASH 'Cards revealed from Mulligan ' DIGITS N;
MULLIGAN_EXTRA_DRAW_LINE: P ' drew ' DIGITS ' more ' ('card'|'cards')
    ' because ' P ' took at least ' DIGITS ' mulligan' 's'? '.' N;

// ATTACK_LINE antes de ABILITY_LINE: daño explícito = ataque.
ATTACK_LINE: POSS ' ' POKEMON_NAME ' used ' TEXT ' on ' POSS ' ' POKEMON_NAME ' for ' DIGITS ' damage.'
    (' ' POSS ' ' POKEMON_NAME ' took '
      (DIGITS ' more damage because of ' TEXT ' Weakness.'
      | '-'? DIGITS ' less damage because of ' TEXT ' Resistance.'))? N;
ABILITY_LINE: POSS ' ' POKEMON_NAME ' used ' TEXT '.' N;
KNOCKOUT_LINE: POSS ' ' POKEMON_NAME ' was Knocked Out!' N;
PRIZE_LINE: P ' took ' ('a Prize card' | DIGITS ' Prize cards') '.' N;
END_TURN_LINE: P ' ended their turn.' N;
TIMEOUT_LINE: P ' didn\'t take an action in time.' N;
CHOSEN_ATTACK_LINE: DASH P ' chose ' TEXT N;

PLAY_LINE: P ' played ' (
      POKEMON_NAME (' to the Bench' | ' to the Active Spot')
    | TRAINER_NAME ' to the Stadium spot'
    | CARD_NAME
    ) '.' N;
// Accion compuesta que en un solo evento roba una carta y la coloca en banca.
// Debe preceder a DRAW_LINE: el nombre entero podria confundirse con CARD_NAME.
DRAW_PLAY_LINE: DASH? P ' drew ' POKEMON_NAME ' and played it to the Bench.' N;
DRAW_LINE: DASH? P ' drew ' ('a card' | DIGITS ' cards and played them to the Bench' | DIGITS ' cards' | CARD_NAME) '.' N;
ATTACH_LINE: DASH? P ' attached ' CARD_NAME ' to ' POKEMON_NAME (' on the Bench.' | ' in the Active Spot.') N;
EVOLVE_LINE: DASH? P ' evolved ' POKEMON_NAME ' to ' POKEMON_NAME (' on the Bench.' | ' in the Active Spot.') N;
SWITCH_LINE: DASH POSS ' ' POKEMON_NAME ' was switched with ' POSS ' ' POKEMON_NAME ' to become the Active Pok\u00E9mon.' N;
ACTIVE_LINE: POSS ' ' POKEMON_NAME ' is now in the Active Spot.' N;
RETREAT_LINE: P ' retreated ' POKEMON_NAME ' to the Bench.' N;
SHUFFLE_LINE: DASH? P ' shuffled ' ('their deck' | DIGITS ' cards into their deck' | CARD_NAME ' into their deck') '.' N;
DISCARD_LINE: DASH? (P ' discarded ' (DIGITS ' cards' | CARD_NAME)
    | DIGITS ' cards were discarded from ' POSS ' ' POKEMON_NAME
    | CARD_NAME ' was discarded from ' POSS ' ' POKEMON_NAME) '.' N;
MOVE_LINE: DASH P ' moved ' POSS ' ' (DIGITS ' cards' | CARD_NAME) ' to their hand.' N;
HAND_LINE: ('A card' | CARD_NAME) ' was added to ' POSS ' hand.' N;
// Un contador de dano equivale a diez puntos de dano en el juego.
DAMAGE_COUNTER_LINE: DASH P ' put ' DIGITS ' damage counters on ' POSS ' ' POKEMON_NAME '.' N;
SELF_DAMAGE_LINE: DASH POSS ' ' POKEMON_NAME ' took ' DIGITS ' damage.' N;
HEAL_LINE: DASH POSS ' ' POKEMON_NAME ' healed ' DIGITS ' damage.' N;
PREVENT_LINE: DASH 'Damage to ' POKEMON_NAME ' was prevented.' N;
DETAIL_DAMAGE_LINE: DASH 'Damage breakdown:' N;
// Viñetas: lista de cartas conocidas o desglose de daño numérico.
BULLET_LINE: BUL (CARD_NAME (', ' CARD_NAME)* | TEXT ' damage') N;
WINNER_LINE: ('All Prize cards taken.' | 'Opponent conceded.'
    | 'Opponent was inactive for too long.' | 'You conceded.') SPACE P ' wins.' N;
EMPTY_LINE: OPT ('\r'? '\n' | '\r') -> skip;
INVALID_LINE: ~[\r\n]+ N;
