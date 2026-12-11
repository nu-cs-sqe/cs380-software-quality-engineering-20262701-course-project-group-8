package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Player {
    private final String name;
    private final PlayerColor color;
    private final ResourceHand resourceHand;
    private int victoryPoints;
    private final Intersections intersections;
    private final List<DevelopmentCard> developmentCards = new ArrayList<>();

    public Player(String name, PlayerColor color) {
        this.name = name;
        this.color = color;
        this.resourceHand = new ResourceHand();
        this.victoryPoints = 0;
        this.intersections = new Intersections();
    }

    public String getName() {
        return name;
    }
    
    public PlayerColor getColor() {
        return color;
    }

    public int getResourceCount(ResourceType resource) {
        return resourceHand.getCount(resource);
    }

    public int getResourceTotal() {
        return resourceHand.getTotal();
    }

    public ResourceType removeRandomResource(Random random) {
        return resourceHand.removeRandom(random);
    }

    public void addResource(ResourceType resourceType, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Error: Amount cannot be a non-positive value");
        }

        resourceHand.add(resourceType, amount);
    }

    public void removeResource(ResourceType resource, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Error: Amount cannot be a non-positive value");
        }
        
        if (amount > getResourceCount(resource)) {
            throw new IllegalStateException("Error: Not enough " + resource + " to remove");
        }
        resourceHand.remove(resource, amount);
    }

    public void addVictoryPoints(int points) {
        if (points <= 0) {
            throw new IllegalArgumentException("Error: Points cannot be a non-positive value");
        }

        victoryPoints += points;
    }

    public void addRoad(Edge edge) {
        intersections.addRoad(edge);
    }

    public void addDevelopmentCard(DevelopmentCard card) {
        developmentCards.add(card);
    }

    DevelopmentCard purchaseDevelopmentCard(DevelopmentCardActions actions, int turn) {
        DevelopmentCard card = actions.buyDevelopmentCard(resourceHand, turn);
        addDevelopmentCard(card);
        return card;
    }

    void payCost(GameRules rules, Bank bank, PurchaseType type) {
        rules.payCost(resourceHand, bank, type);
    }

    public int getDevelopmentCardCount() {
        return developmentCards.size();
    }

    public int getVictoryPoints() {
        return victoryPoints;
    }
    
    public int getCityCount() {
        return intersections.getBuildingCount(Building.CITY);
    }

    public List<Vertex> getCityLocations() {
        return intersections.getBuildingLocations(Building.CITY);
    }

    public int getSettlementCount() {
        return intersections.getBuildingCount(Building.SETTLEMENT);
    }

    public List<Vertex> getSettlementLocations() {
        return intersections.getBuildingLocations(Building.SETTLEMENT);
    }

    public int getRoadCount() {
        return intersections.getRoadCount();
    }

    public List<Edge> getRoadLocations() {
        return intersections.getRoadLocations();
    }

    public boolean hasBuildingAt(Vertex vertex) {
        return getSettlementLocations().contains(vertex)
            || getCityLocations().contains(vertex);
    }

    public void addIntersection(Vertex vertex, Building building) {
        intersections.addBuilding(vertex, building);
    }

    public List<DevelopmentCard> getDevelopmentCards() {
        return new ArrayList<>(developmentCards);
    }
}
