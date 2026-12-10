package ui;

import domain.Board;
import domain.Harbor;
import domain.HarborType;
import domain.Vertex;
import localization.Messages;

public final class HarborDescriptions {

    private HarborDescriptions() {
    }

    public static String describe(Board board, Vertex vertex,
            Messages messages) {

        for (Harbor harbor : board.getHarbors()) {
            if (harbor.getEdge().getEndpoints().contains(vertex)
                    && harbor.getType() == HarborType.GENERAL) {
                return " " + messages.get("harbor.general");
            }
        }

        return "";
    }
}