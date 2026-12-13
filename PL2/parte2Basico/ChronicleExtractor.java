import java.util.*;

public class ChronicleExtractor extends PokemonLogBaseListener {

    private final List<String> setupSentences = new ArrayList<>();
    private final List<TurnChronicle> turns = new ArrayList<>();
    private TurnChronicle currentTurn = null;
    private String closingSentence = "";

    private ActionDetail lastAction = null;
    private boolean inSetup = false;
    private boolean expectingDamageBreakdown = false;

    private static class TurnChronicle {
        final int number;
        final String player;
        final List<ActionDetail> actions = new ArrayList<>();

        TurnChronicle(int number, String player) {
            this.number = number;
            this.player = player;
        }
    }

    private static class ActionDetail {
        final String mainText;
        final List<String> subDetails = new ArrayList<>();
        final List<String> damageBreakdown = new ArrayList<>();

        ActionDetail(String mainText) {
            this.mainText = mainText;
        }
    }

    private void addMainSentence(String sentence) {
        expectingDamageBreakdown = false;
        if (sentence == null || sentence.isBlank()) return;
        if (inSetup) {
            setupSentences.add(sentence);
        } else if (currentTurn != null) {
            lastAction = new ActionDetail(sentence);
            currentTurn.actions.add(lastAction);
        }
    }

    private void addSubDetail(String detailText) {
        if (detailText == null || detailText.isBlank()) return;
        if (inSetup) {
            setupSentences.add(detailText);
        } else if (lastAction != null) {
            lastAction.subDetails.add(detailText);
        }
    }

    private static String cleanLine(String raw) {
        return raw.replace("\r", "").replace("\n", "").trim();
    }

    private static String stripLeadingDash(String s) {
        String t = s.trim();
        if (t.startsWith("-")) t = t.substring(1).trim();
        return t;
    }

    private static String stripLeadingBullet(String s) {
        String t = s.trim();
        if (t.startsWith("•")) t = t.substring(1).trim();
        return t;
    }

    private static String stripTrailingDot(String s) {
        String t = s.trim();
        return t.endsWith(".") ? t.substring(0, t.length() - 1) : t;
    }

    private static String extractPlayerFromPossessive(String poss) {
        String t = poss.trim();
        if (t.endsWith("'s") || t.endsWith("’s")) {
            return t.substring(0, t.length() - 2).trim();
        }
        return t;
    }

    private static String pluralize(int count, String singular, String plural) {
        return count == 1 ? "1 " + singular : count + " " + plural;
    }

    private static String joinWithAnd(List<String> items) {
        if (items.isEmpty()) return "";
        if (items.size() == 1) return items.get(0);
        if (items.size() == 2) return items.get(0) + " and " + items.get(1);
        return String.join(", ", items.subList(0, items.size() - 1)) + " and " + items.get(items.size() - 1);
    }

    private static int findFirstInt(String text) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(text);
        return m.find() ? Integer.parseInt(m.group()) : 0;
    }

    //Setup & Turn headers

    @Override
    public void enterSetupBlock(PokemonLogParser.SetupBlockContext ctx) {
        inSetup = true;
    }

    @Override
    public void exitSetupBlock(PokemonLogParser.SetupBlockContext ctx) {
        inSetup = false;
    }

    @Override
    public void enterTurnBlock(PokemonLogParser.TurnBlockContext ctx) {
        expectingDamageBreakdown = false;
        String raw = cleanLine(ctx.TURN_LINE().getText());
        String poss = raw.replaceFirst("\\s+Turn$", "").trim();
        String player = extractPlayerFromPossessive(poss);
        currentTurn = new TurnChronicle(turns.size() + 1, player);
        turns.add(currentTurn);
        lastAction = null;
    }

    //Setup lines

    @Override
    public void exitCoinChoice(PokemonLogParser.CoinChoiceContext ctx) {
        String line = cleanLine(ctx.getText());
        String player = line.split("\\s+chose\\s+")[0].trim();
        String side = line.contains(" tails ") ? "tails" : "heads";
        addMainSentence(player + " chose " + side + " for the opening coin flip");
    }

    @Override
    public void exitCoinWinner(PokemonLogParser.CoinWinnerContext ctx) {
        String line = cleanLine(ctx.getText());
        String player = line.replace(" won the coin toss.", "").trim();
        addMainSentence(player + " won the coin toss");
    }

    @Override
    public void exitTurnOrder(PokemonLogParser.TurnOrderContext ctx) {
        String line = cleanLine(ctx.getText());
        String player = line.split("\\s+decided to go\\s+")[0].trim();
        String order = line.contains(" second.") ? "second" : "first";
        addMainSentence(player + " decided to go " + order);
    }

@Override
public void exitOpeningHand(PokemonLogParser.OpeningHandContext ctx) {
    String line = cleanLine(ctx.getText());
    java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("^(.+?)\\s+drew\\s+(\\d+)\\s+cards?\\s+for the opening hand\\.$")
            .matcher(line);
    if (m.matches()) {
        String player = m.group(1).trim();
        int n = Integer.parseInt(m.group(2));
        addMainSentence(player + " drew " + pluralize(n, "card", "cards") + " for the opening hand");
    } else {
        addMainSentence(stripTrailingDot(line));
    }
}

@Override
public void exitMulliganLine(PokemonLogParser.MulliganLineContext ctx) {
    String line = cleanLine(ctx.getText());
    java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("^(.+?)\\s+took\\s+(a mulligan|(\\d+)\\s+mulligans?)\\.$")
            .matcher(line);
    if (m.matches()) {
        String player = m.group(1).trim();
        int n = m.group(3) != null ? Integer.parseInt(m.group(3)) : 1;
        addMainSentence(player + " took " + pluralize(n, "mulligan", "mulligans"));
    } else {
        addMainSentence(stripTrailingDot(line));
    }
}

    @Override
    public void exitMulliganRevealLine(PokemonLogParser.MulliganRevealLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        int n = findFirstInt(line);
        addSubDetail("revealed cards from Mulligan " + n);
    }

    @Override
    public void exitMulliganExtraDrawLine(PokemonLogParser.MulliganExtraDrawLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+drew\\s+(\\d+)\\s+more\\s+cards?\\s+because\\s+(\\S+)\\s+took\\s+at\\s+least\\s+(\\d+)\\s+mulligans?\\.$")
                .matcher(line);
        if (m.matches()) {
            int n = Integer.parseInt(m.group(2));
            addMainSentence(m.group(1) + " drew " + pluralize(n, "extra card", "extra cards")
                    + " because " + m.group(3) + " took a mulligan");
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    //Actions

    @Override
    public void exitDrawLine(PokemonLogParser.DrawLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+drew\\s+(a card|(\\d+)\\s+cards and played them to the Bench|(\\d+)\\s+cards|(.+?))\\.$")
                .matcher(line);
        if (m.matches()) {
            String player = m.group(1);
            if (m.group(2).equals("a card")) {
                addMainSentence(player + " drew a card");
            } else if (m.group(3) != null) {
                int n = Integer.parseInt(m.group(3));
                addMainSentence(player + " drew " + pluralize(n, "card", "cards") + " and played them to the Bench");
            } else if (m.group(4) != null) {
                int n = Integer.parseInt(m.group(4));
                addMainSentence(player + " drew " + pluralize(n, "card", "cards"));
            } else {
                addMainSentence(player + " drew " + m.group(5));
            }
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitDrawPlayLine(PokemonLogParser.DrawPlayLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+drew\\s+(.+?)\\s+and played it to the Bench\\.$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(m.group(1) + " drew " + m.group(2) + " and played it to the Bench");
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitPlayLine(PokemonLogParser.PlayLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+played\\s+(.+?)\\.$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(m.group(1) + " played " + m.group(2));
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitAttachLine(PokemonLogParser.AttachLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+attached\\s+(.+?)\\s+to\\s+(.+?)\\s+(on the Bench|in the Active Spot)\\.$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(m.group(1) + " attached " + m.group(2) + " to " + m.group(3) + " " + m.group(4));
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitEvolveLine(PokemonLogParser.EvolveLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+evolved\\s+(.+?)\\s+to\\s+(.+?)\\s+(on the Bench|in the Active Spot)\\.$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(m.group(1) + " evolved " + m.group(2) + " into " + m.group(3) + " " + m.group(4));
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitAttackLine(PokemonLogParser.AttackLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+(?:'s|’s))\\s+(.+?)\\s+used\\s+(.+?)\\s+on\\s+(\\S+(?:'s|’s))\\s+(.+?)\\s+for\\s+(\\d+)\\s+damage\\.(.*)$")
                .matcher(line);
        if (m.matches()) {
            String atkOwner = extractPlayerFromPossessive(m.group(1));
            String atkPoke = m.group(2);
            String move = m.group(3);
            String defOwner = extractPlayerFromPossessive(m.group(4));
            String defPoke = m.group(5);
            int dmg = Integer.parseInt(m.group(6));
            String extra = m.group(7).trim();
            String base = atkOwner + "'s " + atkPoke + " used " + move + " on "
                    + defOwner + "'s " + defPoke + " for " + pluralize(dmg, "point of damage", "points of damage");
            if (!extra.isEmpty()) {
                base += " (" + stripTrailingDot(extra) + ")";
            }
            addMainSentence(base);
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitAbilityLine(PokemonLogParser.AbilityLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+(?:'s|’s))\\s+(.+?)\\s+used\\s+(.+?)\\.$")
                .matcher(line);
        if (m.matches()) {
            String owner = extractPlayerFromPossessive(m.group(1));
            addMainSentence(owner + "'s " + m.group(2) + " used " + m.group(3));
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitChosenAttackLine(PokemonLogParser.ChosenAttackLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        addSubDetail(line);
    }

    @Override
    public void exitKnockoutLine(PokemonLogParser.KnockoutLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+(?:'s|’s))\\s+(.+?)\\s+was Knocked Out!$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(extractPlayerFromPossessive(m.group(1)) + "'s " + m.group(2) + " was Knocked Out");
        } else {
            addMainSentence(line.replace("!", ""));
        }
    }

    @Override
    public void exitPrizeLine(PokemonLogParser.PrizeLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+took\\s+(a Prize card|(\\d+)\\s+Prize cards)\\.$")
                .matcher(line);
        if (m.matches()) {
            int n = m.group(2).equals("a Prize card") ? 1 : Integer.parseInt(m.group(3));
            addMainSentence(m.group(1) + " took " + pluralize(n, "Prize card", "Prize cards"));
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    

    @Override
    public void exitEndTurnLine(PokemonLogParser.EndTurnLineContext ctx) {
        String player = cleanLine(ctx.getText()).replace(" ended their turn.", "").trim();
        addMainSentence(player + " ended their turn");
    }

    @Override
    public void exitTimeoutLine(PokemonLogParser.TimeoutLineContext ctx) {
        String player = cleanLine(ctx.getText()).replace(" didn't take an action in time.", "").trim();
        addMainSentence(player + " did not act in time");
    }

    @Override
    public void exitSwitchLine(PokemonLogParser.SwitchLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        addSubDetail(stripTrailingDot(line));
    }

    @Override
    public void exitActiveLine(PokemonLogParser.ActiveLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+(?:'s|’s))\\s+(.+?)\\s+is now in the Active Spot\\.$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(extractPlayerFromPossessive(m.group(1)) + "'s " + m.group(2) + " became the Active Pokémon");
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitRetreatLine(PokemonLogParser.RetreatLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+retreated\\s+(.+?)\\s+to the Bench\\.$")
                .matcher(line);
        if (m.matches()) {
            addMainSentence(m.group(1) + " retreated " + m.group(2) + " to the Bench");
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitShuffleLine(PokemonLogParser.ShuffleLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+shuffled\\s+(their deck|(\\d+)\\s+cards into their deck|(.+?)\\s+into their deck)\\.$")
                .matcher(line);
        if (m.matches()) {
            if (m.group(2).equals("their deck")) {
                addSubDetail(m.group(1) + " shuffled their deck");
            } else if (m.group(3) != null) {
                int n = Integer.parseInt(m.group(3));
                addSubDetail(m.group(1) + " shuffled " + pluralize(n, "card", "cards") + " into their deck");
            } else {
                addSubDetail(m.group(1) + " shuffled " + m.group(4) + " into their deck");
            }
        } else {
            addSubDetail(stripTrailingDot(line));
        }
    }

    @Override
    public void exitDiscardLine(PokemonLogParser.DiscardLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+discarded\\s+((\\d+)\\s+cards|(.+?))\\.$")
                .matcher(line);
        if (m.matches()) {
            if (m.group(3) != null) {
                int n = Integer.parseInt(m.group(3));
                addSubDetail(m.group(1) + " discarded " + pluralize(n, "card", "cards"));
            } else {
                addSubDetail(m.group(1) + " discarded " + m.group(4));
            }
        } else {
            addSubDetail(stripTrailingDot(line));
        }
    }

    @Override
    public void exitMoveLine(PokemonLogParser.MoveLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+)\\s+moved\\s+(\\S+(?:'s|’s))\\s+((\\d+)\\s+cards|(.+?))\\s+to their hand\\.$")
                .matcher(line);
        if (m.matches()) {
            String owner = extractPlayerFromPossessive(m.group(2));
            String item = m.group(4) != null
                    ? pluralize(Integer.parseInt(m.group(4)), "card", "cards")
                    : m.group(5);
            addSubDetail(m.group(1) + " moved " + owner + "'s " + item + " to their hand");
        } else {
            addSubDetail(stripTrailingDot(line));
        }
    }

    @Override
    public void exitHandLine(PokemonLogParser.HandLineContext ctx) {
        String line = cleanLine(ctx.getText());
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(A card|.+?)\\s+was added to\\s+(\\S+(?:'s|’s))\\s+hand\\.$")
                .matcher(line);
        if (m.matches()) {
            String card = m.group(1).equals("A card") ? "1 card" : m.group(1);
            addMainSentence(card + " was added to " + extractPlayerFromPossessive(m.group(2)) + "'s hand");
        } else {
            addMainSentence(stripTrailingDot(line));
        }
    }

    @Override
    public void exitDamageCounterLine(PokemonLogParser.DamageCounterLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        addSubDetail(stripTrailingDot(line));
    }

    @Override
    public void exitDamageLine(PokemonLogParser.DamageLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+(?:'s|’s))\\s+(.+?)\\s+took\\s+(\\d+)\\s+damage\\.$")
                .matcher(line);
        if (m.matches()) {
            int n = Integer.parseInt(m.group(3));
            addSubDetail(extractPlayerFromPossessive(m.group(1)) + "'s " + m.group(2)
                    + " took " + pluralize(n, "point of damage", "points of damage"));
        } else {
            addSubDetail(stripTrailingDot(line));
        }
    }

    @Override
    public void exitHealingLine(PokemonLogParser.HealingLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(\\S+(?:'s|’s))\\s+(.+?)\\s+healed\\s+(\\d+)\\s+damage\\.$")
                .matcher(line);
        if (m.matches()) {
            int n = Integer.parseInt(m.group(3));
            addSubDetail(extractPlayerFromPossessive(m.group(1)) + "'s " + m.group(2)
                    + " healed " + pluralize(n, "point of damage", "points of damage"));
        } else {
            addSubDetail(stripTrailingDot(line));
        }
    }

    @Override
    public void exitPreventionLine(PokemonLogParser.PreventionLineContext ctx) {
        String line = stripLeadingDash(cleanLine(ctx.getText()));
        addSubDetail(stripTrailingDot(line));
    }

    //Details & Bullets (including Damage breakdown)

    @Override
    public void exitDetail(PokemonLogParser.DetailContext ctx) {
        if (ctx.DETAIL_DAMAGE_LINE() != null) {
            expectingDamageBreakdown = true;
            return;
        }
        if (ctx.DETAIL_DRAWN_LINE() != null) {
            int n = findFirstInt(ctx.DETAIL_DRAWN_LINE().getText());
            addSubDetail(pluralize(n, "card", "cards") + " drawn");
            return;
        }
        if (ctx.BULLET_LINE() != null) {
            String bulletContent = stripLeadingBullet(cleanLine(ctx.BULLET_LINE().getText()));
            if (expectingDamageBreakdown && lastAction != null) {
                lastAction.damageBreakdown.add(bulletContent);
            } else {
                String[] parts = bulletContent.split("\\s*,\\s*");
                List<String> items = new ArrayList<>();
                for (String p : parts) {
                    if (!p.isBlank()) items.add(p.trim());
                }
                addSubDetail("specifically " + joinWithAnd(items));
            }
        }
    }

    //Winner

    @Override
    public void exitWinnerLine(PokemonLogParser.WinnerLineContext ctx) {
        String line = cleanLine(ctx.getText());
        String winner = line.replaceFirst("^.*?\\s+wins\\.$", "").trim();
        // Extraer el último token antes de " wins."
        String sinWins = line.substring(0, line.length() - " wins.".length()).trim();
        int idxEspacio = sinWins.lastIndexOf(' ');
        winner = idxEspacio >= 0 ? sinWins.substring(idxEspacio + 1).trim() : sinWins;

        if (line.startsWith("All Prize cards taken.")) {
            closingSentence = "Finally, " + winner + " won the match after taking all Prize cards.";
        } else if (line.startsWith("Opponent conceded.")) {
            closingSentence = "The match ended when the opponent conceded, giving the win to " + winner + ".";
        } else if (line.startsWith("Opponent was inactive for too long.")) {
            closingSentence = "Because the opponent was inactive for too long, " + winner + " won the match.";
        } else if (line.startsWith("You conceded.")) {
            closingSentence = "The match ended by concession, and " + winner + " won.";
        } else {
            closingSentence = winner + " won the match.";
        }
    }

    //Build final prose

    public String buildChronicle() {
        StringBuilder sb = new StringBuilder();

        if (!setupSentences.isEmpty()) {
            sb.append("During setup, ");
            sb.append(joinSentences(setupSentences));
            sb.append("\n\n");
        }

        for (TurnChronicle t : turns) {
            sb.append("In Turn ").append(t.number).append(" (").append(t.player).append("), ");
            List<String> turnSentences = new ArrayList<>();
            for (ActionDetail ac : t.actions) {
                StringBuilder s = new StringBuilder(ac.mainText);
                if (!ac.subDetails.isEmpty()) {
                    s.append(" (").append(String.join("; ", ac.subDetails)).append(")");
                }
                if (!ac.damageBreakdown.isEmpty()) {
                    s.append(" [Damage breakdown: ").append(joinWithAnd(ac.damageBreakdown)).append("]");
                }
                turnSentences.add(s.toString());
            }
            sb.append(joinSentences(turnSentences));
            sb.append("\n\n");
        }

        if (!closingSentence.isEmpty()) {
            sb.append(closingSentence).append("\n");
        }

        return sb.toString().trim();
    }

    private String joinSentences(List<String> sentences) {
        if (sentences.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sentences.size(); i++) {
            String item = sentences.get(i).trim();
            if (item.isEmpty()) continue;
            if (i == 0) {
                sb.append(item).append(".");
            } else {
                String cap = item.substring(0, 1).toUpperCase() + item.substring(1);
                sb.append(" ").append(cap).append(".");
            }
        }
        return sb.toString();
    }
}