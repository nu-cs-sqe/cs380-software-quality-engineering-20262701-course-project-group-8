package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.Test;

public class GameRulesTest {
    // TC 1
    @Test
    public void isValidPlayerCount_twoPlayers_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.isValidPlayerCount(2));
    }

    // TC 2
    @Test
    public void isValidPlayerCount_threePlayers_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.isValidPlayerCount(3));
    }

    // TC 3
    @Test
    public void isValidPlayerCount_fourPlayers_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.isValidPlayerCount(4));
    }

    // TC 4
    @Test
    public void isValidPlayerCount_fivePlayers_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.isValidPlayerCount(5));
    }

    // TC 5
    @Test
    public void getDiscardCount_negativeHandSize_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.getDiscardCount(-1));
    }

    // TC 6
    @Test
    public void getDiscardCount_emptyHand_returnsZero() {
        GameRules rules = new GameRules();
        assertEquals(0, rules.getDiscardCount(0));
    }

    // TC 7
    @Test
    public void getDiscardCount_sevenCards_returnsZero() {
        GameRules rules = new GameRules();
        assertEquals(0, rules.getDiscardCount(7));
    }

    // TC 8
    @Test
    public void getDiscardCount_eightCards_returnsFour() {
        GameRules rules = new GameRules();
        assertEquals(4, rules.getDiscardCount(8));
    }

    // TC 9
    @Test
    public void getDiscardCount_nineCards_returnsFourRoundedDown() {
        GameRules rules = new GameRules();
        assertEquals(4, rules.getDiscardCount(9));
    }

    // TC 10
    @Test
    public void canAfford_nullHand_throwsNullPointerException() {
        GameRules rules = new GameRules();
        assertThrows(NullPointerException.class, () -> rules.canAfford(null, PurchaseType.ROAD));
    }

    // TC 11
    @Test
    public void canAfford_nullType_throwsNullPointerException() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        assertThrows(NullPointerException.class, () -> rules.canAfford(hand, null));
    }

    // TC 12
    @Test
    public void canAfford_roadExactCost_returnsTrue() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.BRICK, 1);
        hand.add(ResourceType.LUMBER, 1);
        assertTrue(rules.canAfford(hand, PurchaseType.ROAD));
    }

    // TC 13
    @Test
    public void canAfford_roadMissingLumber_returnsFalse() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.BRICK, 1);
        assertFalse(rules.canAfford(hand, PurchaseType.ROAD));
    }

    // TC 14
    @Test
    public void canAfford_settlementExactCost_returnsTrue() {
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.BRICK, 1);
        hand.add(ResourceType.LUMBER, 1);
        hand.add(ResourceType.WOOL, 1);
        hand.add(ResourceType.GRAIN, 1);
        GameRules rules = new GameRules();
        assertTrue(rules.canAfford(hand, PurchaseType.SETTLEMENT));
    }

    // TC 15
    @Test
    public void canAfford_settlementMissingGrain_returnsFalse() {
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.BRICK, 1);
        hand.add(ResourceType.LUMBER, 1);
        hand.add(ResourceType.WOOL, 1);
        GameRules rules = new GameRules();
        assertFalse(rules.canAfford(hand, PurchaseType.SETTLEMENT));
    }

    // TC 16
    @Test
    public void canAfford_cityExactCost_returnsTrue() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.ORE, 3);
        hand.add(ResourceType.GRAIN, 2);
        assertTrue(rules.canAfford(hand, PurchaseType.CITY));
    }

    // TC 17
    @Test
    public void canAfford_cityOneOreShort_returnsFalse() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.ORE, 2);
        hand.add(ResourceType.GRAIN, 2);
        assertFalse(rules.canAfford(hand, PurchaseType.CITY));
    }

    // TC 18
    @Test
    public void canAfford_cityOneGrainShort_returnsFalse() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.ORE, 3);
        hand.add(ResourceType.GRAIN, 1);
        assertFalse(rules.canAfford(hand, PurchaseType.CITY));
    }

    // TC 19
    @Test
    public void canAfford_developmentCardExactCost_returnsTrue() {
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.ORE, 1);
        hand.add(ResourceType.WOOL, 1);
        hand.add(ResourceType.GRAIN, 1);
        GameRules rules = new GameRules();
        assertTrue(rules.canAfford(hand, PurchaseType.DEVELOPMENT_CARD));
    }

    // TC 20
    @Test
    public void canAfford_developmentCardMissingWool_returnsFalse() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.ORE, 1);
        hand.add(ResourceType.GRAIN, 1);
        assertFalse(rules.canAfford(hand, PurchaseType.DEVELOPMENT_CARD));
    }

    // TC 21
    @Test
    public void payCost_nullArgument_throwsNullPointerException() {
        GameRules rules = new GameRules();
        ResourceHand hand = new ResourceHand();
        Bank bank = new Bank();
        assertThrows(NullPointerException.class,
                () -> rules.payCost(null, bank, PurchaseType.ROAD));
        assertThrows(NullPointerException.class,
                () -> rules.payCost(hand, null, PurchaseType.ROAD));
        assertThrows(NullPointerException.class, () -> rules.payCost(hand, bank, null));
    }

    // TC 22
    @Test
    public void payCost_cityExactCost_movesCostFromHandToBank() {
        Bank bank = new Bank();
        bank.giveResource(ResourceType.ORE, 3);
        bank.giveResource(ResourceType.GRAIN, 2);
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.ORE, 3);
        hand.add(ResourceType.GRAIN, 2);
        GameRules rules = new GameRules();

        rules.payCost(hand, bank, PurchaseType.CITY);

        assertEquals(0, hand.getCount(ResourceType.ORE));
        assertEquals(0, hand.getCount(ResourceType.GRAIN));
        assertEquals(19, bank.getResourceCount(ResourceType.ORE));
        assertEquals(19, bank.getResourceCount(ResourceType.GRAIN));
    }

    // TC 23
    @Test
    public void payCost_roadWithExtraCards_removesOnlyCost() {
        Bank bank = new Bank();
        bank.giveResource(ResourceType.BRICK, 2);
        bank.giveResource(ResourceType.LUMBER, 2);
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.BRICK, 2);
        hand.add(ResourceType.LUMBER, 2);
        GameRules rules = new GameRules();

        rules.payCost(hand, bank, PurchaseType.ROAD);

        assertEquals(1, hand.getCount(ResourceType.BRICK));
        assertEquals(1, hand.getCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));
    }

    // TC 24
    @Test
    public void payCost_cannotAfford_throwsIllegalStateExceptionAndChangesNothing() {
        Bank bank = new Bank();
        bank.giveResource(ResourceType.BRICK, 1);
        bank.giveResource(ResourceType.LUMBER, 1);
        bank.giveResource(ResourceType.WOOL, 1);
        ResourceHand hand = new ResourceHand();
        hand.add(ResourceType.BRICK, 1);
        hand.add(ResourceType.LUMBER, 1);
        hand.add(ResourceType.WOOL, 1);
        GameRules rules = new GameRules();

        assertThrows(IllegalStateException.class,
                () -> rules.payCost(hand, bank, PurchaseType.SETTLEMENT));

        assertEquals(1, hand.getCount(ResourceType.BRICK));
        assertEquals(1, hand.getCount(ResourceType.LUMBER));
        assertEquals(1, hand.getCount(ResourceType.WOOL));
        assertEquals(18, bank.getResourceCount(ResourceType.BRICK));
        assertEquals(18, bank.getResourceCount(ResourceType.LUMBER));
        assertEquals(18, bank.getResourceCount(ResourceType.WOOL));
    }

    // TC 25
    @Test
    public void canMoveRobberTo_nullTarget_throwsNullPointerException() {
        GameRules rules = new GameRules();
        assertThrows(NullPointerException.class, () -> rules.canMoveRobberTo(null));
    }

    // TC 26
    @Test
    public void canMoveRobberTo_targetHoldsRobber_returnsFalse() {
        GameRules rules = new GameRules();
        HexCoordinate coordinate = new HexCoordinate(0, 0);
        Hex forest = new Hex(TerrainType.FORESTS, 5, coordinate);
        forest.setRobber(true);
        assertFalse(rules.canMoveRobberTo(forest));
    }

    // TC 27
    @Test
    public void canMoveRobberTo_targetWithoutRobber_returnsTrue() {
        GameRules rules = new GameRules();
        HexCoordinate coordinate = new HexCoordinate(0, 0);
        Hex hills = new Hex(TerrainType.HILLS, 6, coordinate);
        assertTrue(rules.canMoveRobberTo(hills));
    }

    // TC 28
    @Test
    public void canMoveRobberTo_desertAfterRobberLeft_returnsTrue() {
        GameRules rules = new GameRules();
        HexCoordinate coordinate = new HexCoordinate(0, 0); 
        Hex desert = new Hex(TerrainType.DESERTS, 0, coordinate);
        desert.setRobber(false);
        assertTrue(rules.canMoveRobberTo(desert));
    }

    // TC 29
    @Test
    public void canPlayDevelopmentCard_nullCard_throwsNullPointerException() {
        GameRules rules = new GameRules();
        assertThrows(NullPointerException.class, () -> rules.canPlayDevelopmentCard(null, 4, 0));
    }

    // TC 30
    @Test
    public void canPlayDevelopmentCard_negativeCardsPlayed_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        DevelopmentCard card = new DevelopmentCard(DevelopmentCardType.KNIGHT, 3);
        assertThrows(IllegalArgumentException.class,
                () -> rules.canPlayDevelopmentCard(card, 4, -1));
    }

    // TC 31
    @Test
    public void canPlayDevelopmentCard_noCardPlayedThisTurn_returnsTrue() {
        GameRules rules = new GameRules();
        DevelopmentCard card = new DevelopmentCard(DevelopmentCardType.KNIGHT, 3);
        assertTrue(rules.canPlayDevelopmentCard(card, 4, 0));
    }

    // TC 32
    @Test
    public void canPlayDevelopmentCard_oneCardPlayedThisTurn_returnsFalse() {
        GameRules rules = new GameRules();
        DevelopmentCard card = new DevelopmentCard(DevelopmentCardType.KNIGHT, 3);
        assertFalse(rules.canPlayDevelopmentCard(card, 4, 1));
    }

    // TC 33
    @Test
    public void canPlayDevelopmentCard_cardBoughtThisTurn_returnsFalse() {
        GameRules rules = new GameRules();
        DevelopmentCard card = new DevelopmentCard(DevelopmentCardType.KNIGHT, 3);
        assertFalse(rules.canPlayDevelopmentCard(card, 3, 0));
    }

    // TC 34
    @Test
    public void qualifiesForLongestRoad_negativeRoadLength_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.qualifiesForLongestRoad(-1, 0));
    }

    // TC 35
    @Test
    public void qualifiesForLongestRoad_negativeHolderRoadLength_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.qualifiesForLongestRoad(5, -1));
    }

    // TC 36
    @Test
    public void qualifiesForLongestRoad_fourRoadsNoHolder_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.qualifiesForLongestRoad(4, 0));
    }

    // TC 37
    @Test
    public void qualifiesForLongestRoad_fiveRoadsNoHolder_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.qualifiesForLongestRoad(5, 0));
    }

    // TC 38
    @Test
    public void qualifiesForLongestRoad_tieWithHolder_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.qualifiesForLongestRoad(5, 5));
    }

    // TC 39
    @Test
    public void qualifiesForLongestRoad_longerThanHolder_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.qualifiesForLongestRoad(6, 5));
    }

    // TC 40
    @Test
    public void qualifiesForLargestArmy_negativeKnightCount_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.qualifiesForLargestArmy(-1, 0));
    }

    // TC 41
    @Test
    public void qualifiesForLargestArmy_negativeHolderKnightCount_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.qualifiesForLargestArmy(3, -1));
    }

    // TC 42
    @Test
    public void qualifiesForLargestArmy_twoKnightsNoHolder_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.qualifiesForLargestArmy(2, 0));
    }

    // TC 43
    @Test
    public void qualifiesForLargestArmy_threeKnightsNoHolder_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.qualifiesForLargestArmy(3, 0));
    }

    // TC 44
    @Test
    public void qualifiesForLargestArmy_tieWithHolder_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.qualifiesForLargestArmy(3, 3));
    }

    // TC 45
    @Test
    public void qualifiesForLargestArmy_moreThanHolder_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.qualifiesForLargestArmy(4, 3));
    }

    // TC 46
    @Test
    public void isWinner_negativeVictoryPoints_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.isWinner(-1));
    }

    // TC 47
    @Test
    public void isWinner_nineVictoryPoints_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.isWinner(9));
    }

    // TC 48
    @Test
    public void isWinner_tenVictoryPoints_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.isWinner(10));
    }

    // TC 49
    @Test
    public void costOf_road_returnsCorrectCost() {
        Map<ResourceType, Integer> expected = Map.of(
            ResourceType.BRICK, 1,
            ResourceType.LUMBER, 1
        );

        assertEquals(expected, GameRules.costOf(PurchaseType.ROAD));
    }

    // TC 50
    @Test
    public void costOf_settlement_returnsCorrectCost() {
        Map<ResourceType, Integer> expected = Map.of(
            ResourceType.BRICK, 1,
            ResourceType.LUMBER, 1,
            ResourceType.WOOL, 1,
            ResourceType.GRAIN, 1
        );

        assertEquals(expected, GameRules.costOf(PurchaseType.SETTLEMENT));
    }

    // TC 51
    @Test
    public void costOf_city_returnsCorrectCost() {
        Map<ResourceType, Integer> expected = Map.of(
            ResourceType.ORE, 3,
            ResourceType.GRAIN, 2
        );

        assertEquals(expected, GameRules.costOf(PurchaseType.CITY));
    }

    // TC 52
    @Test
    public void costOf_developmentCard_returnsCorrectCost() {
        Map<ResourceType, Integer> expected = Map.of(
            ResourceType.ORE, 1,
            ResourceType.WOOL, 1,
            ResourceType.GRAIN, 1
        );

        assertEquals(expected, GameRules.costOf(PurchaseType.DEVELOPMENT_CARD));
    }

    // TC 53
    @Test
    public void costOf_nullType_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
            () -> GameRules.costOf(null));
    }

    // TC 54
    @Test
    public void costOf_modifyReturnedMap_throwsUnsupportedOperationException() {
        Map<ResourceType, Integer> cost =
            GameRules.costOf(PurchaseType.ROAD);

        assertThrows(UnsupportedOperationException.class,
            () -> cost.put(ResourceType.BRICK, 5));

        Map<ResourceType, Integer> expected = Map.of(
            ResourceType.BRICK, 1,
            ResourceType.LUMBER, 1
        );

        assertEquals(expected, GameRules.costOf(PurchaseType.ROAD));
    }

    // TC 55
    @Test
    public void roadWins_negativeLength_throwsIllegalArgumentException() {
        GameRules rules = new GameRules();
        assertThrows(IllegalArgumentException.class, () -> rules.roadWins(-1));
    }

    // TC 56
    @Test
    public void roadWins_four_returnsFalse() {
        GameRules rules = new GameRules();
        assertFalse(rules.roadWins(4));
    }


    // TC 57
    @Test
    public void roadWins_five_returnsTrue() {
        GameRules rules = new GameRules();
        assertTrue(rules.roadWins(5));
    }
}
