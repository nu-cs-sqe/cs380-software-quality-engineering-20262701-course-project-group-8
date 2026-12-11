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
            if (harbor.getEdge().getEndpoints().contains(vertex)) {
                return " " + describeType(harbor.getType(), messages);
            }
        }

        return "";
    }

    private static String describeType(HarborType type,
            Messages messages) {

        if (type == HarborType.GENERAL) {
            return messages.get("harbor.general");
        }

        return messages.format("harbor.specific",
            messages.get("resource." + type.name()));
    }
}