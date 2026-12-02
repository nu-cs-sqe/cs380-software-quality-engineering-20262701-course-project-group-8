package ui;

import domain.Dice;
import domain.GameRules;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
import localization.LanguageSelector;
import localization.Messages;

public final class GameLoop {

    private final Scanner in;
    private final PrintStream out;
    private final LanguageSelector selector;
    private final Messages defaultMessages;

    public GameLoop(Scanner in, PrintStream out, LanguageSelector selector,
                    Messages defaultMessages, Dice dice, GameRules rules) {
        this.in = in;
        this.out = out;
        this.selector = selector;
        this.defaultMessages = defaultMessages;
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
}