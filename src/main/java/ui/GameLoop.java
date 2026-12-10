package ui;

import domain.DevelopmentCard;
import domain.Dice;
import domain.Edge;
import domain.Game;
import domain.GameRules;
import domain.HarborTradeRates;
import domain.Hex;
import domain.Player;
import domain.PlayerColor;
import domain.ResourceType;
import domain.Vertex;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import localization.LanguageSelector;
import localization.Messages;

public final class GameLoop {

    private static final int NOT_A_NUMBER = -1;
    private static final String END_TURN = "1";
    private static final String QUIT = "2";
    private static final String BUILD_ROAD = "3";
    private static final String BUILD_SETTLEMENT = "4";
    private static final String BUILD_CITY = "5";
    private static final String TRADE = "6";
    private static final String BANK_TRADE = "7";
    private static final String BUY_DEVELOPMENT_CARD = "8";
    private static final String CANNOT_BUILD = "turn.cannot";
    private static final String SETTLEMENT_PROMPT = "setup.settlement";
    private static final String INVALID_CHOICE = "setup.invalid";
    private static final int ROBBER_ROLL = 7;

    private final Scanner in;
    private final PrintStream out;
    private final LanguageSelector selector;
    private final Messages defaultMessages;
    private final Dice dice;
    private final GameRules rules;
    private final Random random;

    public GameLoop(Scanner in, PrintStream out, LanguageSelector selector,
                    Messages defaultMessages, Dice dice, GameRules rules, Random random) {
        this.in = in;
        this.out = out;
        this.selector = selector;
        this.defaultMessages = defaultMessages;
        this.dice = dice;
        this.rules = rules;
        this.random = random;
    }

    public void run() {
        Messages messages = chooseLanguage();
        List<Player> players = readPlayers(messages);
        Collections.shuffle(players, random);
        Game game = new Game(players);
        game.startGame();
        runSetup(game, messages);
        game.completeSetup();
        boolean playing = true;
        while (playing) {
            playing = playTurn(game, messages);
        }
    }

    public void runSetup(Game game, Messages messages) {
        while (!game.isSetupFinished()) {
            chooseSetupSettlement(game, messages);
            chooseSetupRoad(game, messages);
        }
    }

    private void chooseSetupSettlement(Game game, Messages messages) {
        Player player = game.getSetupPlayer();
        out.println(messages.format(SETTLEMENT_PROMPT, player.getName()));
        List<Vertex> sites = game.legalSetupSettlements();
        printVertices(game, messages, sites);
        game.placeSettlement(sites.get(readListedChoice(messages, sites.size()) - 1));
        printStatus(messages, player);
    }

    private void chooseSetupRoad(Game game, Messages messages) {
        out.println(messages.format("setup.road", game.getSetupPlayer().getName()));
        List<Edge> sites = game.legalSetupRoads();
        printEdges(game, messages, sites);
        game.placeRoad(sites.get(readListedChoice(messages, sites.size()) - 1));
    }

    private void printVertices(Game game, Messages messages,
        List<Vertex> sites) {

        for (int i = 0; i < sites.size(); i++) {
            Vertex vertex = sites.get(i);

            String description = describeVertex(game, vertex)
                + HarborDescriptions.describe(
                    game.getBoard(), vertex, messages);

            printOption(messages, i + 1, description);
        }
    }

    private void printEdges(Game game, Messages messages, List<Edge> sites) {
        for (int i = 0; i < sites.size(); i++) {
            printOption(messages, i + 1, describeEdge(game, sites.get(i)));
        }
    }

    private static String describeEdge(Game game, Edge edge) {
        List<Vertex> ends = edge.getEndpoints();
        return describeVertex(game, ends.get(0)) + " | " + describeVertex(game, ends.get(1));
    }

    private static String describeVertex(Game game, Vertex vertex) {
        List<String> parts = new ArrayList<>();
        for (Hex hex : game.getBoard().getHexesAt(vertex)) {
            parts.add(hex.getTerrainType() + " " + hex.getNumberDisc());
        }
        return String.join(", ", parts);
    }

    private int readListedChoice(Messages messages, int optionCount) {
        while (true) {
            int choice = parseNumber(in.nextLine());
            if (choice >= 1 && choice <= optionCount) {
                return choice;
            }
            out.println(messages.get(INVALID_CHOICE));
        }
    }

    public Messages chooseLanguage() {
        out.println(defaultMessages.get("language.prompt"));
        List<String> names = selector.getLanguageNames();
        for (int i = 0; i < names.size(); i++) {
            out.println((i + 1) + ". " + names.get(i));
        }
        while (true) {
            try {
                return selector.select(in.nextLine());
            } catch (IllegalArgumentException e) {
                out.println(defaultMessages.get("language.invalid"));
            }
        }
    }

    public List<Player> readPlayers(Messages messages) {
        int count = readPlayerCount(messages);
        PlayerColor[] colors = PlayerColor.values();
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            players.add(new Player(readName(messages, i + 1), colors[i]));
        }
        return players;
    }

    private String readName(Messages messages, int playerNumber) {
        while (true) {
            out.println(messages.format("players.namePrompt", playerNumber));
            String name = in.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            out.println(messages.get("players.nameEmpty"));
        }
    }

    public boolean playTurn(Game game, Messages messages) {
        Player current = game.getCurrentPlayer();
        out.println(messages.format("turn.start", current.getName()));
        int roll = dice.roll();
        out.println(messages.format("turn.roll", current.getName(), roll));
        game.distributeResources(roll);
        if (roll == ROBBER_ROLL) {
            resolveRobber(game, messages);
        }
        printStatus(messages, current);
        while (true) {
            out.println(messages.get("turn.menu"));
            String choice = in.nextLine().trim();
            if (END_TURN.equals(choice)) {
                return endTurn(game, current, messages);
            }
            if (QUIT.equals(choice)) {
                out.println(messages.get("game.goodbye"));
                return false;
            }
            if (BUY_DEVELOPMENT_CARD.equals(choice)) {
                chooseBuyDevelopmentCard(game, messages);
            } else if (!handleBuild(game, messages, choice)
                    && !handleTrade(game, messages, choice)) {
                out.println(messages.get("turn.invalid"));
            }
        }
    }

    private boolean handleBuild(Game game, Messages messages, String choice) {
        if (BUILD_ROAD.equals(choice)) {
            choosePlayRoad(game, messages);
            return true;
        }
        if (BUILD_SETTLEMENT.equals(choice)) {
            choosePlaySettlement(game, messages);
            return true;
        }
        if (BUILD_CITY.equals(choice)) {
            choosePlayCity(game, messages);
            return true;
        }
        return false;
    }

    private boolean handleTrade(Game game, Messages messages, String choice) {
        if (TRADE.equals(choice)) {
            choosePlayerTrade(game, messages);
            return true;
        }
        if (BANK_TRADE.equals(choice)) {
            chooseBankTrade(game, messages);
            return true;
        }
        return false;
    }

    private void choosePlayerTrade(Game game, Messages messages) {
        Player giver = game.getCurrentPlayer();
        Player receiver = readOtherPlayer(game, messages);

        ResourceType give = readResource(messages);
        int giveAmount = readPositiveAmount(messages);

        ResourceType receive = readResource(messages);
        int receiveAmount = readPositiveAmount(messages);

        out.println(messages.format("trade.offer",
            giver.getName(), receiver.getName(),
            giveAmount, give, receiveAmount, receive));

        if (!readTradeConsent(messages, receiver)) {
            out.println(messages.get("trade.rejected"));
            return;
        }

        tryTrade(messages, giver, () -> game.trade(
            giver, give, giveAmount,
            receiver, receive, receiveAmount));
    }

    private boolean readTradeConsent(Messages messages, Player receiver) {
        out.println(messages.format(
            "trade.consent", receiver.getName()));

        printOption(messages, 1, messages.get("trade.accept"));
        printOption(messages, 2, messages.get("trade.reject"));

        return readListedChoice(messages, 2) == 1;
    }

    private void chooseBankTrade(Game game, Messages messages) {
        Player player = game.getCurrentPlayer();

        ResourceType offer = readResource(messages);

        int rate = HarborTradeRates.getRate(
            player, offer, game.getBoard().getHarbors());

        out.println(messages.format("trade.rate", rate));

        ResourceType request = readResource(messages);

        tryTrade(messages, player,
            () -> game.tradeWithBank(player, offer, request));
    }

    private void chooseBuyDevelopmentCard(Game game, Messages messages) {
        DevelopmentCard card;
        try {
            card = game.buyDevelopmentCard();
        } catch (IllegalStateException e) {
            out.println(messages.get(CANNOT_BUILD));
            return;
        }
        out.println(messages.format("turn.boughtCard", card.getType()));
        printStatus(messages, game.getCurrentPlayer());
    }

    private void tryTrade(Messages messages, Player player, Runnable trade) {
        try {
            trade.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.println(messages.get(CANNOT_BUILD));
            return;
        }
        out.println(messages.get("turn.traded"));
        printStatus(messages, player);
    }

    private Player readOtherPlayer(Game game, Messages messages) {
        Player current = game.getCurrentPlayer();
        List<Player> others = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            if (player != current) {
                others.add(player);
            }
        }
        out.println(messages.format("trade.player", current.getName()));
        for (int i = 0; i < others.size(); i++) {
            printOption(messages, i + 1, others.get(i).getName());
        }
        return others.get(readListedChoice(messages, others.size()) - 1);
    }

    private ResourceType readResource(Messages messages) {
        out.println(messages.get("trade.resource"));
        return readListedResource(messages);
    }

    private ResourceType readDiscard(Messages messages) {
        out.println(messages.get("robber.discard"));
        return readListedResource(messages);
    }

    private ResourceType readListedResource(Messages messages) {
        ResourceType[] types = ResourceType.values();
        for (int i = 0; i < types.length; i++) {
            printOption(messages, i + 1, types[i].toString());
        }
        return types[readListedChoice(messages, types.length) - 1];
    }

    private void resolveRobber(Game game, Messages messages) {
        discardExtraCards(game, messages);
        Hex chosen = chooseRobberHex(game, messages);
        stealFromNeighbor(game, messages, chosen);
    }

    private Hex chooseRobberHex(Game game, Messages messages) {
        List<Hex> sites = new ArrayList<>();
        for (Hex hex : game.getBoard().getHexes()) {
            if (!hex.hasRobber()) {
                sites.add(hex);
            }
        }
        out.println(messages.format("robber.hex", game.getCurrentPlayer().getName()));
        for (int i = 0; i < sites.size(); i++) {
            Hex hex = sites.get(i);
            printOption(messages, i + 1,
                hex.getTerrainType() + " " + hex.getNumberDisc());
        }
        Hex chosen = sites.get(readListedChoice(messages, sites.size()) - 1);
        game.getBoard().moveRobber(chosen);
        return chosen;
    }

    private void stealFromNeighbor(Game game, Messages messages, Hex hex) {
        Player current = game.getCurrentPlayer();
        List<Player> victims = new ArrayList<>();
        for (Player player : game.getPlayers()) {
            if (player != current && cardCount(player) > 0
                    && hasBuildingOn(game, player, hex)) {
                victims.add(player);
            }
        }
        if (victims.isEmpty()) {
            return;
        }
        out.println(messages.format("robber.steal", current.getName()));
        for (int i = 0; i < victims.size(); i++) {
            printOption(messages, i + 1, victims.get(i).getName());
        }
        Player victim = victims.get(readListedChoice(messages, victims.size()) - 1);
        ResourceType stolen = cardAt(victim, random.nextInt(cardCount(victim)));
        victim.removeResource(stolen, 1);
        current.addResource(stolen, 1);
    }

    private static boolean hasBuildingOn(Game game, Player player, Hex hex) {
        for (Vertex vertex : game.getBoard().getVerticesAt(hex)) {
            if (player.getSettlementLocations().contains(vertex)
                    || player.getCityLocations().contains(vertex)) {
                return true;
            }
        }
        return false;
    }

    private static ResourceType cardAt(Player player, int index) {
        ResourceType[] types = ResourceType.values();
        int position = 0;
        int remaining = index;
        while (remaining >= player.getResourceCount(types[position])) {
            remaining -= player.getResourceCount(types[position]);
            position++;
        }
        return types[position];
    }

    private void discardExtraCards(Game game, Messages messages) {
        for (Player player : game.getPlayers()) {
            int discards = rules.getDiscardCount(cardCount(player));
            int discarded = 0;
            while (discarded < discards) {
                ResourceType type = readDiscard(messages);
                if (player.getResourceCount(type) < 1) {
                    out.println(messages.get(INVALID_CHOICE));
                } else {
                    player.removeResource(type, 1);
                    game.getBank().receiveResource(type, 1);
                    discarded++;
                }
            }
        }
    }

    private static int cardCount(Player player) {
        int total = 0;
        for (ResourceType type : ResourceType.values()) {
            total += player.getResourceCount(type);
        }
        return total;
    }

    private int readPositiveAmount(Messages messages) {
        out.println(messages.get("trade.amount"));
        while (true) {
            int amount = parseNumber(in.nextLine());
            if (amount >= 1) {
                return amount;
            }
            out.println(messages.get(INVALID_CHOICE));
        }
    }

    private void printOption(Messages messages, int number, String text) {
        out.println(messages.format("setup.option", number, text));
    }

    private void choosePlayRoad(Game game, Messages messages) {
        List<Edge> sites = game.legalRoads();
        if (sites.isEmpty()) {
            out.println(messages.get(CANNOT_BUILD));
            return;
        }
        Player player = game.getCurrentPlayer();
        out.println(messages.format("setup.road", player.getName()));
        printEdges(game, messages, sites);
        Edge edge = sites.get(readListedChoice(messages, sites.size()) - 1);
        tryBuild(messages, player, () -> game.buildRoad(edge));
    }

    private void tryBuild(Messages messages, Player player, Runnable build) {
        try {
            build.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            out.println(messages.get(CANNOT_BUILD));
            return;
        }
        out.println(messages.get("turn.built"));
        printStatus(messages, player);
    }

    private void choosePlaySettlement(Game game, Messages messages) {
        List<Vertex> sites = game.legalSettlements();
        if (sites.isEmpty()) {
            out.println(messages.get(CANNOT_BUILD));
            return;
        }
        Player player = game.getCurrentPlayer();
        out.println(messages.format(SETTLEMENT_PROMPT, player.getName()));
        printVertices(game, messages, sites);
        Vertex vertex = sites.get(readListedChoice(messages, sites.size()) - 1);
        tryBuild(messages, player, () -> game.buildSettlement(vertex));
    }

    private void choosePlayCity(Game game, Messages messages) {
        Player player = game.getCurrentPlayer();
        List<Vertex> sites = player.getSettlementLocations();
        if (sites.isEmpty()) {
            out.println(messages.get(CANNOT_BUILD));
            return;
        }
        out.println(messages.format(SETTLEMENT_PROMPT, player.getName()));
        printVertices(game, messages, sites);
        Vertex vertex = sites.get(readListedChoice(messages, sites.size()) - 1);
        tryBuild(messages, player, () -> game.buildCity(vertex));
    }

    private void printStatus(Messages messages, Player player) {
        out.println(messages.format("turn.status", player.getName(),
            player.getVictoryPoints(),
            player.getResourceCount(ResourceType.BRICK),
            player.getResourceCount(ResourceType.LUMBER),
            player.getResourceCount(ResourceType.ORE),
            player.getResourceCount(ResourceType.GRAIN),
            player.getResourceCount(ResourceType.WOOL)));
    }

    private boolean endTurn(Game game, Player current, Messages messages) {
        int points = current.getVictoryPoints();
        if (rules.isWinner(points)) {
            game.endGame(current);
            out.println(messages.format("game.winner", current.getName(), points));
            return false;
        }
        game.advanceTurn();
        return true;
    }

    private int readPlayerCount(Messages messages) {
        while (true) {
            out.println(messages.format("players.countPrompt",
                GameRules.MIN_PLAYERS, GameRules.MAX_PLAYERS));
            int count = parseNumber(in.nextLine());
            if (rules.isValidPlayerCount(count)) {
                return count;
            }
            out.println(messages.format("players.countInvalid",
                GameRules.MIN_PLAYERS, GameRules.MAX_PLAYERS));
        }
    }

    private static int parseNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return NOT_A_NUMBER;
        }
    }
}