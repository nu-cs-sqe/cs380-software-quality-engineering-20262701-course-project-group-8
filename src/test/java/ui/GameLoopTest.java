package ui;

import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.mock;
import static org.easymock.EasyMock.replay;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import domain.Dice;
import domain.GameRules;
import localization.LanguageCatalog;
import localization.LanguageSelector;
import localization.Messages;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class GameLoopTest {

    private static final String LOOP_BUNDLE = "i18n/loop";

    private ByteArrayOutputStream out;

    private GameLoop loopWithInput(String input) {
        out = new ByteArrayOutputStream();
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, LOOP_BUNDLE);
        Messages defaultMessages = new Messages(LOOP_BUNDLE, Locale.ENGLISH);
        return new GameLoop(new Scanner(input),
            new PrintStream(out, true, StandardCharsets.UTF_8),
            selector, defaultMessages, diceRollingEight(), new GameRules());
    }

    private static Dice diceRollingEight() {
        Random random = mock(Random.class);
        expect(random.nextInt(6)).andReturn(3).anyTimes();
        replay(random);
        return new Dice(random);
    }

    // TC1
    @Test
    public void constructor_allArgumentsValid_createsObject() {
        assertDoesNotThrow(() -> loopWithInput(""));
    }
}
