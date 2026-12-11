package ui;

import domain.Dice;
import domain.GameRules;
import java.util.Random;
import java.util.Scanner;
import localization.LanguageCatalog;
import localization.LanguageSelector;
import localization.Messages;

public final class Main {

    private static final String LANGUAGE_CONFIG = "i18n/languages.properties";
    private static final String MESSAGES = "i18n/loop";

    private Main() {
    }

    public static void main(String[] args) {
        Random random = new Random();
        LanguageCatalog catalog = new LanguageCatalog(LANGUAGE_CONFIG);
        LanguageSelector selector = new LanguageSelector(catalog, MESSAGES);
        Messages english = new Messages(MESSAGES, Messages.DEFAULT_LOCALE);
        Scanner in = new Scanner(System.in);
        GameLoop loop = new GameLoop(in, System.out, selector, english,
            new Dice(random), new GameRules(), random);
        loop.run();
    }
}
