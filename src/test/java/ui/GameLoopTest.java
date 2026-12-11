package ui;

import static org.easymock.EasyMock.anyInt;
import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.getCurrentArguments;
import static org.easymock.EasyMock.mock;
import static org.easymock.EasyMock.replay;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import domain.Bank;
import domain.Building;
import domain.Dice;
import domain.Game;
import domain.GamePhase;
import domain.GameRules;
import domain.Harbor;
import domain.HarborType;
import domain.Hex;
import domain.Player;
import domain.PlayerColor;
import domain.ResourceType;
import domain.TerrainType;
import domain.Vertex;
import localization.LanguageCatalog;
import localization.LanguageSelector;
import localization.Messages;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import java.util.stream.Collectors;

import static domain.GameTestFixtures.addRoadChain;
import static domain.GameTestFixtures.boardPath;
import static domain.GameTestFixtures.completeSetupForTest;
import static domain.GameTestFixtures.pathRoad;

public class GameLoopTest {

    private static final String LOOP_BUNDLE = "i18n/loop";

    private ByteArrayOutputStream out;

    private GameLoop loopWithInput(String input) {
        return loopWithInput(input, diceRolling(8));
    }

    private GameLoop loopWithInput(String input, Dice dice) {
        return loopWithInput(input, dice, keepOrderRandom());
    }

    private GameLoop loopWithInput(String input, Dice dice, Random random) {
        out = new ByteArrayOutputStream();
        return new GameLoop(new Scanner(input),
            new PrintStream(out, true, StandardCharsets.UTF_8),
            loopSelector(), english(), dice, new GameRules(), random);
    }

    private static Random keepOrderRandom() {
        Random random = mock(Random.class);
        expect(random.nextInt(anyInt()))
            .andStubAnswer(() -> (Integer) getCurrentArguments()[0] - 1);
        replay(random);
        return random;
    }

    private static LanguageSelector loopSelector() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        return new LanguageSelector(catalog, LOOP_BUNDLE);
    }

    private static Dice diceRolling(int total) {
        Random random = mock(Random.class);
        expect(random.nextInt(6)).andReturn(total / 2 - 1).anyTimes();
        replay(random);
        return new Dice(random);
    }

    private static Dice diceRollingSeven() {
        Random random = mock(Random.class);
        expect(random.nextInt(6)).andReturn(0).andReturn(5);
        replay(random);
        return new Dice(random);
    }

    private static int countOccurrences(String text, String target) {
        int count = 0;
        int index = text.indexOf(target);
        while (index != -1) {
            count++;
            index = text.indexOf(target, index + target.length());
        }
        return count;
    }
    
    private static Messages english() {
        return loopSelector().select("1");
    }

    private static Game playingGame(Player... players) {
        return startPlaying(new Game(List.of(players)));
    }

    private static Game playingGame(Random random, Player... players) {
        return startPlaying(new Game(List.of(players), random));
    }

    private static Game startPlaying(Game game) {
        game.startGame();
        completeSetupForTest(game);
        return game;
    }

    private static Game seededSetupGame() {
        Game game = new Game(List.of(new Player("A", PlayerColor.RED),
            new Player("B", PlayerColor.BLUE), new Player("C", PlayerColor.ORANGE)),
            unshuffledRandom());
        game.startGame();
        return game;
    }

    private Game playingSeededGame() {
        Game game = seededSetupGame();
        loopWithInput("1\n".repeat(12)).runSetup(game, english());
        game.completeSetup();
        return game;
    }

    private static void extendRoadsToSettlementSpot(Game game, Player player) {
        while (game.legalSettlements().isEmpty()) {
            player.addRoad(game.legalRoads().get(0));
        }
    }

    private static void giveFromBank(Game game, Player player, ResourceType type, int amount) {
        game.getBank().giveResource(type, amount);
        player.addResource(type, amount);
    }

    private static void emptyHand(Player player) {
        for (ResourceType type : ResourceType.values()) {
            int count = player.getResourceCount(type);
            if (count > 0) {
                player.removeResource(type, count);
            }
        }
    }

    private static Random unshuffledRandom() {
        Random random = mock(Random.class);
        expect(random.nextInt(anyInt())).andStubReturn(0);
        replay(random);
        return random;
    }

    // TC1
    @Test
    public void constructor_allArgumentsValid_createsObject() {
        assertDoesNotThrow(() -> loopWithInput(""));
    }

    // TC2
    @Test
    public void chooseLanguage_inputOne_printsMenuAndReturnsEnglish() {
        GameLoop loop = loopWithInput("1\n");

        Messages chosen = loop.chooseLanguage();

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Choose a language:"));
        assertTrue(output.contains("1. English"));
        assertTrue(output.contains("2. 日本語"));
        assertEquals(Locale.ENGLISH, chosen.getLocale());
    }
    
    // TC3
    @Test 
    public void chooseLanguage_inputTwo_returnsJapanese() {
        GameLoop loop = loopWithInput("2\n");

        Messages chosen = loop.chooseLanguage();

        assertEquals(Locale.JAPANESE, chosen.getLocale());
    }

    // TC4
    @Test
    public void chooseLanguage_invalidThenTwo_printsInvalidOnceAndReturnsJapanese() {
        GameLoop loop = loopWithInput("abc\n2\n");

        Messages chosen = loop.chooseLanguage();

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Invalid language choice, try again."));
        assertEquals(Locale.JAPANESE, chosen.getLocale());
    }

    // TC5
    @Test
    public void chooseLanguage_twoInvalidThenOne_printsInvalidTwiceAndReturnsEnglish() {
        GameLoop loop = loopWithInput("0\n3\n1\n");

        Messages chosen = loop.chooseLanguage();

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(2, countOccurrences(output, "Invalid language choice, try again."));
        assertEquals(Locale.ENGLISH, chosen.getLocale());
    }

    // TC6
    @Test
    public void readPlayers_minimumThreePlayers_returnsPlayersWithColorsInOrder() {
        GameLoop loop = loopWithInput("3\nA\nB\nC\n");

        List<Player> players = loop.readPlayers(english());

        assertEquals(List.of("A", "B", "C"),
            players.stream().map(Player::getName).collect(Collectors.toList()));
        assertEquals(List.of(PlayerColor.RED, PlayerColor.BLUE, PlayerColor.ORANGE),
            players.stream().map(Player::getColor).collect(Collectors.toList()));
    }

    // TC7
    @Test
    public void readPlayers_maximumFourPlayers_lastPlayerIsWhite() {
        GameLoop loop = loopWithInput("4\nA\nB\nC\nD\n");

        List<Player> players = loop.readPlayers(english());

        assertEquals(4, players.size());
        assertEquals("D", players.get(3).getName());
        assertEquals(PlayerColor.WHITE, players.get(3).getColor());
    }

    // TC8
    @Test
    public void readPlayers_countBelowMinimum_printsInvalidOnceThenReadsThree() {
        GameLoop loop = loopWithInput("2\n3\nA\nB\nC\n");

        List<Player> players = loop.readPlayers(english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Please enter a number from 3 to 4."));
        assertEquals(3, players.size());
    }

    // TC9
    @Test
    public void readPlayers_countAboveMaximum_printsInvalidOnceThenReadsThree() {
        GameLoop loop = loopWithInput("5\n3\nA\nB\nC\n");

        List<Player> players = loop.readPlayers(english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Please enter a number from 3 to 4."));
        assertEquals(3, players.size());
    }

    // TC10
    @Test
    public void readPlayers_countNotNumeric_printsInvalidOnceThenReadsThree() {
        GameLoop loop = loopWithInput("abc\n3\nA\nB\nC\n");

        List<Player> players = loop.readPlayers(english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Please enter a number from 3 to 4."));
        assertEquals(3, players.size());
    }

    // TC11
    @Test
    public void readPlayers_emptyName_printsNameEmptyOnceAndAsksAgain() {
        GameLoop loop = loopWithInput("3\n\nA\nB\nC\n");

        List<Player> players = loop.readPlayers(english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Name must not be empty."));
        assertEquals(List.of("A", "B", "C"),
            players.stream().map(Player::getName).collect(Collectors.toList()));
    }

    // TC12
    @Test
    public void readPlayers_nameWithSurroundingSpaces_nameIsTrimmed() {
        GameLoop loop = loopWithInput("3\n  A  \nB\nC\n");

        List<Player> players = loop.readPlayers(english());

        assertEquals("A", players.get(0).getName());
    }

    // TC13
    @Test
    public void playTurn_endTurn_printsTurnAndRollAndAdvancesToNextPlayer() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Player c = new Player("C", PlayerColor.ORANGE);
        Game game = playingGame(a, b, c);
        GameLoop loop = loopWithInput("1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("It is A's turn."));
        assertTrue(output.contains("A rolled 8."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC14
    @Test
    public void playTurn_quit_printsGoodbyeAndKeepsCurrentPlayer() {
        Player a = new Player("A", PlayerColor.RED);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("2\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Goodbye!"));
        assertFalse(keepPlaying);
        assertEquals(a, game.getCurrentPlayer());
    }

    // TC15
    @Test
    public void playTurn_outOfRangeThenEndTurn_printsInvalidOnceAndAdvances() {
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(new Player("A", PlayerColor.RED), b,
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("9\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Invalid menu choice, try again."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC16
    @Test
    public void playTurn_notNumericThenEndTurn_printsInvalidOnceAndAdvances() {
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(new Player("A", PlayerColor.RED), b,
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("abc\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Invalid menu choice, try again."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC17
    @Test
    public void playTurn_endTurnOnePointBelowWinning_gameContinues() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addVictoryPoints(GameRules.WINNING_POINTS - 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        assertTrue(keepPlaying);
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC18
    @Test
    public void playTurn_endTurnAtWinningPoints_gameContinues() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addVictoryPoints(GameRules.WINNING_POINTS);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertFalse(output.contains("A wins"));
        assertTrue(keepPlaying);
        assertEquals(GamePhase.PLAYING, game.getPhase());
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC47
    @Test
    public void playTurn_emptyHandAndNoPoints_printsZeroStatusBeforeMenu() {
        Game game = playingGame(new Player("A", PlayerColor.RED),
            new Player("B", PlayerColor.BLUE), new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int status = output.indexOf(
            "A: 0 victory points. Brick 0, lumber 0, ore 0, grain 0, wool 0.");
        assertTrue(status >= 0);
        assertTrue(status < output.indexOf("1. End turn"));
    }

    // TC48
    @Test
    public void playTurn_winningPointsAndEveryResource_printsCountsInOrderBeforeMenu() {
        Player a = new Player("A", PlayerColor.RED);
        a.addVictoryPoints(GameRules.WINNING_POINTS);
        a.addResource(ResourceType.BRICK, 1);
        a.addResource(ResourceType.LUMBER, 2);
        a.addResource(ResourceType.ORE, 3);
        a.addResource(ResourceType.GRAIN, 4);
        a.addResource(ResourceType.WOOL, 5);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int status = output.indexOf(
            "A: 10 victory points. Brick 1, lumber 2, ore 3, grain 4, wool 5.");
        assertTrue(status >= 0);
        assertTrue(status < output.indexOf("1. End turn"));
    }

    // TC24
    @Test
    public void run_setupSettlementZeroPastListAndText_printsInvalidThreeTimesThenPlaces() {
        GameLoop loop = loopWithInput("1\n3\nA\nB\nC\n" + "0\n55\nabc\n"
            + "1\n".repeat(12) + "2\n");

        assertDoesNotThrow(loop::run);

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(3, countOccurrences(output, "Enter a number from the list."));
        assertTrue(output.contains("A: 1 victory points."));
    }

    // TC26
    @Test
    public void run_setupRoadNotNumericThenOne_printsInvalidOnceThenPlacesRoad() {
        GameLoop loop = loopWithInput("1\n3\nA\nB\nC\n" + "1\nxyz\n"
            + "1\n".repeat(11) + "2\n");

        assertDoesNotThrow(loop::run);

        String output = out.toString(StandardCharsets.UTF_8);
        int roadPrompt = output.indexOf("A, choose a road:");
        int invalid = output.indexOf("Enter a number from the list.");
        int nextPlayer = output.indexOf("B, choose a corner for your settlement:");
        assertEquals(1, countOccurrences(output, "Enter a number from the list."));
        assertTrue(roadPrompt < invalid);
        assertTrue(invalid < nextPlayer);
    }

    // TC40
    @Test
    public void runSetup_seededBoard_firstOptionDescribesFirstLegalVertex() {
        Game game = seededSetupGame();
        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("1. FORESTS 3, HILLS 4, HILLS 5"));
    }

    // TC41
    @Test
    public void runSetup_firstSettlementOfFiftyFour_numbersOptionsOneThroughFiftyFour() {
        Game game = seededSetupGame();
        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        String block = output.substring(
            output.indexOf("A, choose a corner for your settlement:"),
            output.indexOf("A, choose a road:"));
        List<String> options = block.lines()
            .filter(line -> line.matches("\\d+\\. .*"))
            .collect(Collectors.toList());
        assertEquals(54, options.size());
        for (int i = 0; i < options.size(); i++) {
            assertTrue(options.get(i).startsWith((i + 1) + ". "));
        }
    }

    // TC42
    @Test
    public void runSetup_seededBoard_firstRoadOptionDescribesBothEndpoints() {
        Game game = seededSetupGame();
        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        String roads = output.substring(output.indexOf("A, choose a road:"));
        assertTrue(roads.contains("1. FORESTS 3, HILLS 4 | FORESTS 3, HILLS 4, HILLS 5"));
    }

    // TC43
    @Test
    public void runSetup_firstRoadOfThree_numbersOptionsOneThroughThree() {
        Game game = seededSetupGame();
        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        String block = output.substring(
            output.indexOf("A, choose a road:"),
            output.indexOf("B, choose a corner for your settlement:"));
        List<String> options = block.lines()
            .filter(line -> line.matches("\\d+\\. .*"))
            .collect(Collectors.toList());
        assertEquals(3, options.size());
        for (int i = 0; i < options.size(); i++) {
            assertTrue(options.get(i).startsWith((i + 1) + ". "));
        }
    }

    // TC44
    @Test
    public void runSetup_vertexTouchingOneHex_optionShowsOnlyThatHex() {
        Game game = seededSetupGame();
        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        String block = output.substring(
            output.indexOf("A, choose a corner for your settlement:"),
            output.indexOf("A, choose a road:"));

        assertTrue(block.lines()
            .map(line -> line.split(" \\[", 2)[0])
            .anyMatch(line -> line.equals("3. FORESTS 3")));
    }

    // TC51
    @Test
    public void playTurn_rollMatchesForestBesideSettlement_paysLumberBeforeStatus() {
        Game game = seededSetupGame();
        loopWithInput("1\n".repeat(12)).runSetup(game, english());
        game.completeSetup();
        GameLoop loop = loopWithInput("1\n", diceRolling(4));

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        String afterRoll = output.substring(output.indexOf("A rolled 4."));
        String status = afterRoll.lines().filter(line -> line.startsWith("A: "))
            .findFirst().orElseThrow();
        assertTrue(status.contains("lumber 2,"));
        assertTrue(afterRoll.indexOf(status) < afterRoll.indexOf("1. End turn"));
    }

    // TC94
    @Test
    public void playTurn_buildFifthRoadInChain_printsWinnerAndFinishesGame() {
        Player a = new Player("A", PlayerColor.RED);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        List<Vertex> path = boardPath(game.getBoard(), 5);
        addRoadChain(a, path.subList(0, 5));
        giveFromBank(game, a, ResourceType.BRICK, 1);
        giveFromBank(game, a, ResourceType.LUMBER, 1);
        int choice = game.legalRoads().indexOf(pathRoad(path, 5)) + 1;
        GameLoop loop = loopWithInput("3\n" + choice + "\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("A wins with a Longest Road of 5!"));
        assertFalse(keepPlaying);
        assertEquals(GamePhase.FINISHED, game.getPhase());
        assertEquals(a, game.getWinner());
    }

    // TC95
    @Test
    public void playTurn_buildFourthRoadInChain_turnContinues() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        List<Vertex> path = boardPath(game.getBoard(), 4);
        addRoadChain(a, path.subList(0, 4));
        giveFromBank(game, a, ResourceType.BRICK, 1);
        giveFromBank(game, a, ResourceType.LUMBER, 1);
        int choice = game.legalRoads().indexOf(pathRoad(path, 4)) + 1;
        GameLoop loop = loopWithInput("3\n" + choice + "\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertFalse(output.contains("Longest Road"));
        assertEquals(4, a.getRoadCount());
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC27
    @Test
    public void playTurn_buildChoicesWithNoPieces_printCannotNotInvalid() {
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(new Player("A", PlayerColor.RED), b,
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("3\n4\n5\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(0, countOccurrences(output, "Invalid menu choice, try again."));
        assertEquals(3, countOccurrences(output, "That build is not allowed."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC53
    @Test
    public void playTurn_rejectedTrades_printCannotNotInvalidAndAdvance() {
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(new Player("A", PlayerColor.RED), b,
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n1\n1\n1\n1\n7\n2\n4\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(0, countOccurrences(output, "Invalid menu choice, try again."));
        assertEquals(2, countOccurrences(output, "That trade is not possible."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC55
    @Test
    public void playTurn_twoWoolForOneBrick_swapsHandsAndLeavesBankUnchanged() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 2);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n1\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int traded = output.indexOf("Traded.");
        assertEquals(0, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(2, b.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceCount(ResourceType.BRICK));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.WOOL));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.BRICK));
        assertTrue(traded >= 0);
        assertTrue(output.indexOf("A: ", traded) > traded);
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC56
    @Test
    public void playTurn_tradeWithLastPlayerThenQuit_swapsHandsAndQuits() {
        Player a = new Player("A", PlayerColor.RED);
        Player c = new Player("C", PlayerColor.ORANGE);
        a.addResource(ResourceType.WOOL, 2);
        c.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE), c);
        GameLoop loop = loopWithInput("6\n2\n5\n2\n1\n1\n1\n2\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(0, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(2, c.getResourceCount(ResourceType.WOOL));
        assertEquals(0, c.getResourceCount(ResourceType.BRICK));
        assertTrue(output.contains("Traded."));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(keepPlaying);
        assertEquals(a, game.getCurrentPlayer());
    }

    // TC57
    @Test
    public void playTurn_tradeWithFourthPlayer_givesWoolToD() {
        Player a = new Player("A", PlayerColor.RED);
        Player d = new Player("D", PlayerColor.WHITE);
        a.addResource(ResourceType.WOOL, 2);
        d.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE), d);
        GameLoop loop = loopWithInput("6\n3\n5\n2\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        assertEquals(0, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(2, d.getResourceCount(ResourceType.WOOL));
        assertEquals(0, d.getResourceCount(ResourceType.BRICK));
    }

    // TC58
    @Test
    public void playTurn_offerTwoWoolWithOnlyOne_printsCannotAndKeepsHands() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 1);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That trade is not possible."));
        assertFalse(output.contains("Traded."));
        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(0, a.getResourceCount(ResourceType.BRICK));
        assertEquals(0, b.getResourceCount(ResourceType.WOOL));
        assertEquals(1, b.getResourceCount(ResourceType.BRICK));
    }

    // TC59
    @Test
    public void playTurn_askForBrickWhenPartnerHasNone_printsCannotAndKeepsHands() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 2);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That trade is not possible."));
        assertFalse(output.contains("Traded."));
        assertEquals(2, a.getResourceCount(ResourceType.WOOL));
        assertEquals(0, a.getResourceCount(ResourceType.BRICK));
        assertEquals(0, b.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceCount(ResourceType.BRICK));
    }

    // TC60
    @Test
    public void playTurn_invalidPlayerThenTrade_printsInvalidTwiceAndSwapsHands() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 2);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n0\nabc\n1\n5\n2\n1\n1\n1\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(2, countOccurrences(output, "Enter a number from the list."));
        assertEquals(0, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(2, b.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceCount(ResourceType.BRICK));
        assertTrue(output.contains("Traded."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC101
    @Test
    public void playTurn_playerTrade_asksGiveThenReceiveResource() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 2);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int give = output.indexOf("Choose a resource to give:");
        int receive = output.indexOf("Choose a resource to receive:");
        assertTrue(give >= 0);
        assertTrue(receive > give);
        assertEquals(1, countOccurrences(output, "Choose a resource to give:"));
        assertEquals(1, countOccurrences(output, "Choose a resource to receive:"));
        assertFalse(output.contains("Choose a resource:"));
    }

    // TC61
    @Test
    public void playTurn_fourLumberForOneGrain_updatesHandAndBank() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.LUMBER, 4);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        game.getBank().giveResource(ResourceType.LUMBER, 4);
        GameLoop loop = loopWithInput("7\n2\n4\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(0, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, a.getResourceCount(ResourceType.GRAIN));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.LUMBER));
        assertEquals(Bank.RESOURCE_SUPPLY - 1, game.getBank().getResourceCount(ResourceType.GRAIN));
        assertTrue(output.contains("Traded."));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC100
    @Test
    public void playTurn_bankTrade_asksGiveBeforeRateAndReceiveAfter() {
        Player a = new Player("A", PlayerColor.RED);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        giveFromBank(game, a, ResourceType.LUMBER, 4);
        GameLoop loop = loopWithInput("7\n2\n4\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int give = output.indexOf("Choose a resource to give:");
        int rate = output.indexOf("Exchange rate: 4:1");
        int receive = output.indexOf("Choose a resource to receive:");
        assertTrue(give >= 0);
        assertTrue(rate > give);
        assertTrue(receive > rate);
        assertEquals(1, countOccurrences(output, "Choose a resource to give:"));
        assertEquals(1, countOccurrences(output, "Choose a resource to receive:"));
    }

    // TC62
    @Test
    public void playTurn_threeLumberForGrain_printsCannotAndLeavesBankUnchanged() {
        Player a = new Player("A", PlayerColor.RED);
        a.addResource(ResourceType.LUMBER, 3);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        game.getBank().giveResource(ResourceType.LUMBER, 4);
        GameLoop loop = loopWithInput("7\n2\n4\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That trade is not possible."));
        assertFalse(output.contains("Traded."));
        assertEquals(3, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, a.getResourceCount(ResourceType.GRAIN));
        assertEquals(Bank.RESOURCE_SUPPLY - 4, game.getBank().getResourceCount(ResourceType.LUMBER));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.GRAIN));
    }

    // TC63
    @Test
    public void playTurn_bankHasNoGrain_printsCannotAndLeavesHandAndBankUnchanged() {
        Player a = new Player("A", PlayerColor.RED);
        a.addResource(ResourceType.LUMBER, 4);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        game.getBank().giveResource(ResourceType.LUMBER, 4);
        game.getBank().giveResource(ResourceType.GRAIN, Bank.RESOURCE_SUPPLY);
        GameLoop loop = loopWithInput("7\n2\n4\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That trade is not possible."));
        assertFalse(output.contains("Traded."));
        assertEquals(4, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, a.getResourceCount(ResourceType.GRAIN));
        assertEquals(Bank.RESOURCE_SUPPLY - 4, game.getBank().getResourceCount(ResourceType.LUMBER));
        assertEquals(0, game.getBank().getResourceCount(ResourceType.GRAIN));
    }

    // TC64
    @Test
    public void playTurn_bankAlreadyFullOfLumber_printsCannotAndLeavesHandAndBankUnchanged() {
        Player a = new Player("A", PlayerColor.RED);
        a.addResource(ResourceType.LUMBER, 4);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("7\n2\n4\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That trade is not possible."));
        assertFalse(output.contains("Traded."));
        assertEquals(4, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, a.getResourceCount(ResourceType.GRAIN));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.LUMBER));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.GRAIN));
    }

    // TC99
    @Test
    public void playTurn_failedPlayerTrade_printsTradeFailedNotBuildMessage() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 1);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That trade is not possible."));
        assertFalse(output.contains("That build is not allowed."));
        assertFalse(output.contains("Traded."));
    }

    // TC70
    @Test
    public void playTurn_invalidResourceThenLumber_printsInvalidThreeTimesAndTradesLumber() {
        Player a = new Player("A", PlayerColor.RED);
        a.addResource(ResourceType.LUMBER, 4);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        game.getBank().giveResource(ResourceType.LUMBER, 4);
        GameLoop loop = loopWithInput("7\n0\n6\nabc\n2\n4\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(3, countOccurrences(output, "Enter a number from the list."));
        assertEquals(0, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(1, a.getResourceCount(ResourceType.GRAIN));
        assertEquals(Bank.RESOURCE_SUPPLY, game.getBank().getResourceCount(ResourceType.LUMBER));
        assertEquals(Bank.RESOURCE_SUPPLY - 1, game.getBank().getResourceCount(ResourceType.GRAIN));
    }

    // TC71
    @Test
    public void playTurn_invalidAmountThenTwo_printsInvalidThreeTimesAndGivesTwoWool() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 2);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n0\n-1\nabc\n2\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(3, countOccurrences(output, "Enter a number from the list."));
        assertEquals(0, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(2, b.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceCount(ResourceType.BRICK));
    }

    // TC72
    @Test
    public void playTurn_amountOne_givesOneWool() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        a.addResource(ResourceType.WOOL, 2);
        b.addResource(ResourceType.BRICK, 1);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("6\n1\n5\n1\n1\n1\n1\n1\n");

        loop.playTurn(game, english());

        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, a.getResourceCount(ResourceType.BRICK));
        assertEquals(1, b.getResourceCount(ResourceType.WOOL));
        assertEquals(0, b.getResourceCount(ResourceType.BRICK));
    }

    // TC73
    @Test
    public void playTurn_rollEightWithEightLumber_keepsHandAndRobber() {
        Player a = new Player("A", PlayerColor.RED);
        a.addResource(ResourceType.LUMBER, 8);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("1\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        Hex robber = game.getBoard().getRobberHex();
        assertEquals(8, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(TerrainType.DESERTS, robber.getTerrainType());
        assertFalse(output.contains("discard a card"));
    }

    // TC74
    @Test
    public void playTurn_rollSevenWithSevenLumber_movesRobberAndAdvances() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Player c = new Player("C", PlayerColor.ORANGE);
        a.addResource(ResourceType.LUMBER, 7);
        Game game = playingGame(a, b, c);
        Hex chosen = firstOpenHex(game);
        GameLoop loop = loopWithInput("1\n1\n", diceRollingSeven());

        boolean keepPlaying = loop.playTurn(game, english());

        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
        assertEquals(7, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, b.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, c.getResourceCount(ResourceType.LUMBER));
        assertEquals(chosen, game.getBoard().getRobberHex());
        assertFalse(desert(game).hasRobber());
    }

    // TC75
    @Test
    public void playTurn_rollSevenWithEightLumber_discardsHalfToBank() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Player c = new Player("C", PlayerColor.ORANGE);
        Game game = playingGame(a, b, c);
        giveFromBank(game, a, ResourceType.LUMBER, 8);
        GameLoop loop = loopWithInput("2\n2\n2\n2\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(4, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(Bank.RESOURCE_SUPPLY - 4,
            game.getBank().getResourceCount(ResourceType.LUMBER));
        assertEquals(0, b.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, c.getResourceCount(ResourceType.LUMBER));
        assertEquals(4, countOccurrences(output, "A, discard a card ("));
    }

    // TC77
    @Test
    public void playTurn_discardBrickWhenHoldingLumber_printsInvalidThenDiscardsLumber() {
        Player a = new Player("A", PlayerColor.RED);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        giveFromBank(game, a, ResourceType.LUMBER, 8);
        GameLoop loop = loopWithInput("1\n2\n2\n2\n2\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "Enter a number from the list."));
        assertEquals(4, a.getResourceCount(ResourceType.LUMBER));
        assertEquals(0, a.getResourceCount(ResourceType.BRICK));
        assertEquals(Bank.RESOURCE_SUPPLY - 4,
            game.getBank().getResourceCount(ResourceType.LUMBER));
    }

    // TC96
    @Test
    public void playTurn_discardFourFromEightLumber_promptNamesPlayerAndCountsDown() {
        Player a = new Player("A", PlayerColor.RED);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        giveFromBank(game, a, ResourceType.LUMBER, 8);
        GameLoop loop = loopWithInput("2\n2\n2\n2\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int four = output.indexOf("A, discard a card (4 left):");
        int three = output.indexOf("A, discard a card (3 left):");
        int two = output.indexOf("A, discard a card (2 left):");
        int one = output.indexOf("A, discard a card (1 left):");
        assertTrue(four >= 0);
        assertTrue(three > four);
        assertTrue(two > three);
        assertTrue(one > two);
        assertEquals(4, countOccurrences(output, "discard a card ("));
    }

    // TC97
    @Test
    public void playTurn_otherPlayerDiscards_promptNamesThatPlayer() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        giveFromBank(game, a, ResourceType.LUMBER, 7);
        giveFromBank(game, b, ResourceType.WOOL, 8);
        GameLoop loop = loopWithInput("5\n5\n5\n5\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("B, discard a card (4 left):"));
        assertFalse(output.contains("A, discard a card"));
        assertEquals(4, b.getResourceCount(ResourceType.WOOL));
        assertEquals(7, a.getResourceCount(ResourceType.LUMBER));
    }

    // TC98
    @Test
    public void playTurn_rejectedDiscard_repeatsPromptWithSameCount() {
        Player a = new Player("A", PlayerColor.RED);
        Game game = playingGame(a, new Player("B", PlayerColor.BLUE),
            new Player("C", PlayerColor.ORANGE));
        giveFromBank(game, a, ResourceType.LUMBER, 8);
        GameLoop loop = loopWithInput("1\n2\n2\n2\n2\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(2, countOccurrences(output, "A, discard a card (4 left):"));
        assertEquals(1, countOccurrences(output, "A, discard a card (3 left):"));
    }

    // TC78
    @Test
    public void playTurn_invalidHexThenFirst_printsInvalidThreeTimesAndMovesRobber() {
        Game game = playingGame(new Player("A", PlayerColor.RED),
            new Player("B", PlayerColor.BLUE), new Player("C", PlayerColor.ORANGE));
        Hex chosen = firstOpenHex(game);
        GameLoop loop = loopWithInput("0\nabc\n19\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(3, countOccurrences(output, "Enter a number from the list."));
        assertEquals(chosen, game.getBoard().getRobberHex());
    }

    // TC80
    @Test
    public void playTurn_stealLastCardFromNeighbor_givesWoolToCurrentPlayer() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(keepOrderRandom(),
            a, b, new Player("C", PlayerColor.ORANGE));
        Hex chosen = firstOpenHex(game);
        b.addIntersection(game.getBoard().getVerticesAt(chosen).get(0),
            Building.SETTLEMENT);
        b.addResource(ResourceType.BRICK, 1);
        b.addResource(ResourceType.WOOL, 1);
        GameLoop loop = loopWithInput("1\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        assertEquals(0, a.getResourceCount(ResourceType.BRICK));
        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, b.getResourceCount(ResourceType.BRICK));
        assertEquals(0, b.getResourceCount(ResourceType.WOOL));
    }

    // TC102
    @Test
    public void playTurn_stealFromNeighbor_printsWhatWasStolen() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(keepOrderRandom(),
            a, b, new Player("C", PlayerColor.ORANGE));
        Hex chosen = firstOpenHex(game);
        b.addIntersection(game.getBoard().getVerticesAt(chosen).get(0),
            Building.SETTLEMENT);
        b.addResource(ResourceType.BRICK, 1);
        b.addResource(ResourceType.WOOL, 1);
        GameLoop loop = loopWithInput("1\n1\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "A stole 1 WOOL from B."));
    }

    // TC81
    @Test
    public void playTurn_neighborOnHexWithNoCards_skipsStealPrompt() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        Hex chosen = firstOpenHex(game);
        b.addIntersection(game.getBoard().getVerticesAt(chosen).get(0),
            Building.SETTLEMENT);
        GameLoop loop = loopWithInput("1\n1\n", diceRollingSeven());

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
        assertFalse(output.contains("choose a player:"));
        for (ResourceType type : ResourceType.values()) {
            assertEquals(0, a.getResourceCount(type));
            assertEquals(0, b.getResourceCount(type));
        }
    }

    // TC82
    @Test
    public void playTurn_stealFromSecondNeighbor_takesWoolFromC() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Player c = new Player("C", PlayerColor.ORANGE);
        Game game = playingGame(a, b, c);
        Hex chosen = firstOpenHex(game);
        List<Vertex> vertices = game.getBoard().getVerticesAt(chosen);
        b.addIntersection(vertices.get(0), Building.SETTLEMENT);
        c.addIntersection(vertices.get(1), Building.SETTLEMENT);
        b.addResource(ResourceType.WOOL, 1);
        c.addResource(ResourceType.WOOL, 1);
        GameLoop loop = loopWithInput("1\n2\n1\n", diceRollingSeven());

        loop.playTurn(game, english());

        assertEquals(1, a.getResourceCount(ResourceType.WOOL));
        assertEquals(1, b.getResourceCount(ResourceType.WOOL));
        assertEquals(0, c.getResourceCount(ResourceType.WOOL));
    }

    // TC83
    @Test
    public void playTurn_buyDevelopmentCard_hidesCardTypeAndPrintsStatus() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = new Game(List.of(a, b, new Player("C", PlayerColor.ORANGE)),
            keepOrderRandom());
        game.startGame();
        completeSetupForTest(game);
        giveFromBank(game, a, ResourceType.ORE, 1);
        giveFromBank(game, a, ResourceType.GRAIN, 1);
        giveFromBank(game, a, ResourceType.WOOL, 1);
        GameLoop loop = loopWithInput("8\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int bought = output.indexOf("Bought a development card.");

        assertTrue(bought >= 0);
        assertFalse(output.contains("MONOPOLY"));
        assertTrue(output.indexOf("A: ", bought) > bought);
        assertFalse(output.contains("Invalid menu choice"));
        assertEquals(1, a.getDevelopmentCards().size());
        assertEquals(0, a.getResourceCount(ResourceType.ORE));
        assertEquals(0, a.getResourceCount(ResourceType.GRAIN));
        assertEquals(0, a.getResourceCount(ResourceType.WOOL));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC84
    @Test
    public void playTurn_buyDevelopmentCardWithoutResources_printsCannot() {
        Player a = new Player("A", PlayerColor.RED);
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(a, b, new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("8\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("You cannot buy a development card."));
        assertFalse(output.contains("That build is not allowed."));
        assertTrue(a.getDevelopmentCards().isEmpty());
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    private static Hex firstOpenHex(Game game) {
        for (Hex hex : game.getBoard().getHexes()) {
            if (!hex.hasRobber()) {
                return hex;
            }
        }
        return null;
    }

    private static Hex desert(Game game) {
        for (Hex hex : game.getBoard().getHexes()) {
            if (hex.getTerrainType() == TerrainType.DESERTS) {
                return hex;
            }
        }
        return null;
    }

    // TC29
    @Test
    public void playTurn_buildRoadWithNoLegalRoads_printsCannotAndEndTurnStillAdvances() {
        Player b = new Player("B", PlayerColor.BLUE);
        Game game = playingGame(new Player("A", PlayerColor.RED), b,
            new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("3\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That build is not allowed."));
        assertFalse(output.contains("choose a road:"));
        assertTrue(keepPlaying);
        assertEquals(b, game.getCurrentPlayer());
    }

    // TC30
    @Test
    public void playTurn_buildRoadWhenAffordable_addsRoadPrintsBuiltThenStatus() {
        Game game = playingSeededGame();
        Player a = game.getCurrentPlayer();
        giveFromBank(game, a, ResourceType.BRICK, 1);
        giveFromBank(game, a, ResourceType.LUMBER, 1);
        GameLoop loop = loopWithInput("3\n1\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        int built = output.indexOf("Built.");
        assertEquals(3, a.getRoadCount());
        assertTrue(output.contains("A, choose a road:"));
        assertTrue(built >= 0);
        assertTrue(output.indexOf("A: ", built) > built);
        assertTrue(keepPlaying);
        assertEquals("B", game.getCurrentPlayer().getName());
    }

    // TC31
    @Test
    public void playTurn_buildRoadWhenNotAffordable_printsCannotAndKeepsRoads() {
        Game game = playingSeededGame();
        Player a = game.getCurrentPlayer();
        emptyHand(a);
        GameLoop loop = loopWithInput("3\n1\n1\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That build is not allowed."));
        assertFalse(output.contains("Built."));
        assertEquals(2, a.getRoadCount());
        assertTrue(keepPlaying);
    }

    // TC32
    @Test
    public void playTurn_buildSettlementWithNoLegalSpots_printsCannotThenQuits() {
        Game game = playingGame(new Player("A", PlayerColor.RED),
            new Player("B", PlayerColor.BLUE), new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("4\n2\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That build is not allowed."));
        assertFalse(output.contains("choose a corner for your settlement:"));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(keepPlaying);
    }

    // TC33
    @Test
    public void playTurn_buildSettlementWhenAffordable_addsSettlementAndPrintsBuilt() {
        Game game = playingSeededGame();
        Player a = game.getCurrentPlayer();
        extendRoadsToSettlementSpot(game, a);
        giveFromBank(game, a, ResourceType.BRICK, 1);
        giveFromBank(game, a, ResourceType.LUMBER, 1);
        giveFromBank(game, a, ResourceType.WOOL, 1);
        giveFromBank(game, a, ResourceType.GRAIN, 1);
        GameLoop loop = loopWithInput("4\n1\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("A, choose a corner for your settlement:"));
        assertTrue(output.contains("Built."));
        assertEquals(3, a.getSettlementCount());
    }

    // TC34
    @Test
    public void playTurn_buildSettlementWhenNotAffordable_printsCannotAndKeepsSettlements() {
        Game game = playingSeededGame();
        Player a = game.getCurrentPlayer();
        extendRoadsToSettlementSpot(game, a);
        emptyHand(a);
        GameLoop loop = loopWithInput("4\n1\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("A, choose a corner for your settlement:"));
        assertEquals(1, countOccurrences(output, "That build is not allowed."));
        assertFalse(output.contains("Built."));
        assertEquals(2, a.getSettlementCount());
    }

    // TC35
    @Test
    public void playTurn_buildCityWithNoSettlements_printsCannotThenQuits() {
        Game game = playingGame(new Player("A", PlayerColor.RED),
            new Player("B", PlayerColor.BLUE), new Player("C", PlayerColor.ORANGE));
        GameLoop loop = loopWithInput("5\n2\n");

        boolean keepPlaying = loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That build is not allowed."));
        assertFalse(output.contains("choose a corner for your settlement:"));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(keepPlaying);
    }

    // TC36
    @Test
    public void playTurn_buildCityWhenAffordable_upgradesSettlementAndPrintsBuilt() {
        Game game = playingSeededGame();
        Player a = game.getCurrentPlayer();
        giveFromBank(game, a, ResourceType.ORE, 3);
        giveFromBank(game, a, ResourceType.GRAIN, 2);
        GameLoop loop = loopWithInput("5\n1\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("A, choose a corner for your settlement:"));
        assertTrue(output.contains("Built."));
        assertEquals(1, a.getCityCount());
        assertEquals(1, a.getSettlementCount());
    }

    // TC37
    @Test
    public void playTurn_buildCityWhenNotAffordable_printsCannotAndKeepsCities() {
        Game game = playingSeededGame();
        Player a = game.getCurrentPlayer();
        emptyHand(a);
        GameLoop loop = loopWithInput("5\n1\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        assertEquals(1, countOccurrences(output, "That build is not allowed."));
        assertFalse(output.contains("Built."));
        assertEquals(0, a.getCityCount());
        assertEquals(2, a.getSettlementCount());
    }

    // TC52
    @Test
    public void run_randomMovesSecondPlayerFirst_firstSettlementPromptIsForThatPlayer() {
        GameLoop loop = loopWithInput("1\n3\nA\nB\nC\n" + "1\n".repeat(12) + "2\n",
            diceRolling(8), unshuffledRandom());

        loop.run();

        String output = out.toString(StandardCharsets.UTF_8);
        String first = output.lines()
            .filter(line -> line.endsWith(", choose a corner for your settlement:"))
            .findFirst().orElseThrow();
        assertEquals("B, choose a corner for your settlement:", first);
    }

    // TC21
    @Test
    public void runSetup_afterFirstRound_lastPlayerPlacesNextInReverseOrder() {
        Game game = seededSetupGame();
        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);
        List<String> order = output.lines()
            .filter(line -> line.endsWith(", choose a corner for your settlement:"))
            .map(line -> line.substring(0, line.indexOf(',')))
            .collect(Collectors.toList());
        assertEquals(List.of("A", "B", "C", "C", "B", "A"), order);
    }

    // TC23
    @Test
    public void runSetup_firstSettlementLastIndex_placesLastListedVertex() {
        Game game = seededSetupGame();
        Player a = game.getSetupPlayer();
        List<Vertex> sites = game.legalSetupSettlements();
        Vertex last = sites.get(sites.size() - 1);
        GameLoop loop = loopWithInput(sites.size() + "\n" + "1\n".repeat(11));

        loop.runSetup(game, english());

        assertTrue(a.getSettlementLocations().contains(last));
    }

    // TC19
    @Test
    public void run_japaneseThreePlayersQuitFirstTurn_showsAllStepsInJapanese() {
        GameLoop loop = loopWithInput("2\n3\nA\nB\nC\n" + "1\n".repeat(12) + "2\n");

        assertDoesNotThrow(loop::run);

        String output = out.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("プレイヤーの人数は？（3～4）"));
        assertTrue(output.contains("プレイヤー1の名前："));
        assertEquals(6, countOccurrences(output, "、開拓地の角を選んでください："));
        assertEquals(6, countOccurrences(output, "、道を選んでください："));
        int turn = output.indexOf("さんの番です。");
        assertTrue(output.lastIndexOf("、道を選んでください：") < turn);
        assertTrue(output.contains("さようなら！"));
    }

    // TC85
    @Test
    public void runSetup_generalHarbor_printsThreeToOneRate() {
        Game game = seededSetupGame();

        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == HarborType.GENERAL)
            .findFirst()
            .orElseThrow();

        Vertex vertex = harbor.getEdge().getEndpoints().get(0);

        int option = game.legalSetupSettlements().indexOf(vertex) + 1;

        assertTrue(option > 0);

        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        String block = output.substring(
            output.indexOf("A, choose a corner for your settlement:"),
            output.indexOf("A, choose a road:"));

        assertTrue(block.lines().anyMatch(line ->
            line.startsWith(option + ". ")
                && line.endsWith("[Harbor 3:1]")));
    }

    // TC86
    @Test
    public void runSetup_resourceSpecificHarbor_printsTwoToOneRate() {
        Game game = seededSetupGame();

        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == HarborType.LUMBER)
            .findFirst()
            .orElseThrow();

        Vertex vertex = harbor.getEdge().getEndpoints().get(0);

        int option = game.legalSetupSettlements().indexOf(vertex) + 1;

        assertTrue(option > 0);

        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        String block = output.substring(
            output.indexOf("A, choose a corner for your settlement:"),
            output.indexOf("A, choose a road:"));

        assertTrue(block.lines().anyMatch(line ->
            line.startsWith(option + ". ")
                && line.endsWith("[LUMBER Harbor 2:1]")));
    }

    // TC87
    @Test
    public void runSetup_vertexWithoutHarbor_printsNoHarborInformation() {
        Game game = seededSetupGame();

        Vertex vertex = game.legalSetupSettlements().stream()
            .filter(v -> game.getBoard().getHarbors().stream()
                .noneMatch(h -> h.getEdge().getEndpoints().contains(v)))
            .findFirst()
            .orElseThrow();

        int option = game.legalSetupSettlements().indexOf(vertex) + 1;

        GameLoop loop = loopWithInput("1\n".repeat(12));

        loop.runSetup(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        String block = output.substring(
            output.indexOf("A, choose a corner for your settlement:"),
            output.indexOf("A, choose a road:"));

        String description = block.lines()
            .filter(line -> line.startsWith(option + ". "))
            .findFirst()
            .orElseThrow();

        assertFalse(description.contains("Harbor"));
    }

    // TC88
    @Test
    public void playTurn_generalHarbor_displaysThreeToOneRate() {
        Player alice = new Player("A", PlayerColor.RED);
        Player bob = new Player("B", PlayerColor.BLUE);
        Player cara = new Player("C", PlayerColor.ORANGE);

        Game game = playingGame(alice, bob, cara);

        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == HarborType.GENERAL)
            .findFirst()
            .orElseThrow();

        alice.addIntersection(
            harbor.getEdge().getEndpoints().get(0),
            Building.SETTLEMENT);

        giveFromBank(game, alice, ResourceType.LUMBER, 3);

        GameLoop loop = loopWithInput("7\n2\n4\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Exchange rate: 3:1"));
    }

    // TC89
    @Test
    public void playTurn_matchingResourceHarbor_displaysTwoToOneRate() {
        Player alice = new Player("A", PlayerColor.RED);
        Player bob = new Player("B", PlayerColor.BLUE);
        Player cara = new Player("C", PlayerColor.ORANGE);

        Game game = playingGame(alice, bob, cara);

        Harbor harbor = game.getBoard().getHarbors().stream()
            .filter(h -> h.getType() == HarborType.LUMBER)
            .findFirst()
            .orElseThrow();

        alice.addIntersection(
            harbor.getEdge().getEndpoints().get(0),
            Building.SETTLEMENT);

        giveFromBank(game, alice, ResourceType.LUMBER, 2);

        GameLoop loop = loopWithInput("7\n2\n4\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Exchange rate: 2:1"));
    }

    // TC90
    @Test
    public void playTurn_noAccessibleHarbor_displaysFourToOneRate() {
        Player alice = new Player("A", PlayerColor.RED);
        Player bob = new Player("B", PlayerColor.BLUE);
        Player cara = new Player("C", PlayerColor.ORANGE);

        Game game = playingGame(alice, bob, cara);

        giveFromBank(game, alice, ResourceType.LUMBER, 4);

        GameLoop loop = loopWithInput("7\n2\n4\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("Exchange rate: 4:1"));
    }

    // TC91
    @Test
    public void playTurn_receiverAcceptsTrade_exchangesResources() {
        Player alice = new Player("A", PlayerColor.RED);
        Player bob = new Player("B", PlayerColor.BLUE);
        Player cara = new Player("C", PlayerColor.ORANGE);

        Game game = playingGame(alice, bob, cara);

        giveFromBank(game, alice, ResourceType.WOOL, 2);
        giveFromBank(game, bob, ResourceType.BRICK, 1);

        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n1\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains(
            "A offers B 2 WOOL for 1 BRICK."));
        assertTrue(output.contains("B, do you accept this trade?"));
        assertTrue(output.contains("Traded."));

        assertEquals(0, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(2, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(0, bob.getResourceCount(ResourceType.BRICK));
    }

   // TC92
    @Test
    public void playTurn_receiverRejectsTrade_keepsHandsUnchanged() {
        Player alice = new Player("A", PlayerColor.RED);
        Player bob = new Player("B", PlayerColor.BLUE);
        Player cara = new Player("C", PlayerColor.ORANGE);

        Game game = playingGame(alice, bob, cara);

        giveFromBank(game, alice, ResourceType.WOOL, 2);
        giveFromBank(game, bob, ResourceType.BRICK, 1);

        GameLoop loop = loopWithInput("6\n1\n5\n2\n1\n1\n2\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        assertTrue(output.contains("B, do you accept this trade?"));
        assertTrue(output.contains("Trade rejected."));
        assertFalse(output.contains("Traded."));

        assertEquals(2, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(0, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(0, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(1, bob.getResourceCount(ResourceType.BRICK));

        assertEquals(alice, game.getCurrentPlayer());
    }

    // TC93
    @Test
    public void playTurn_invalidConsentThenAccept_exchangesResources() {
        Player alice = new Player("A", PlayerColor.RED);
        Player bob = new Player("B", PlayerColor.BLUE);
        Player cara = new Player("C", PlayerColor.ORANGE);

        Game game = playingGame(alice, bob, cara);

        giveFromBank(game, alice, ResourceType.WOOL, 2);
        giveFromBank(game, bob, ResourceType.BRICK, 1);

        GameLoop loop = loopWithInput(
            "6\n1\n5\n2\n1\n1\n0\n3\nabc\n1\n2\n");

        loop.playTurn(game, english());

        String output = out.toString(StandardCharsets.UTF_8);

        assertEquals(3, countOccurrences(
            output, "Enter a number from the list."));

        assertEquals(1, countOccurrences(output, "Traded."));
        assertFalse(output.contains("Trade rejected."));

        assertEquals(0, alice.getResourceCount(ResourceType.WOOL));
        assertEquals(1, alice.getResourceCount(ResourceType.BRICK));
        assertEquals(2, bob.getResourceCount(ResourceType.WOOL));
        assertEquals(0, bob.getResourceCount(ResourceType.BRICK));
    }
}
