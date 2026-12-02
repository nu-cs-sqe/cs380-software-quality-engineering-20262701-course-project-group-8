package ui;

import static org.easymock.EasyMock.expect;
import static org.easymock.EasyMock.mock;
import static org.easymock.EasyMock.replay;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    private static int countOccurrences(String text, String target) {
        int count = 0;
        int index = text.indexOf(target);
        while (index != -1) {
            count++;
            index = text.indexOf(target, index + target.length());
        }
        return count;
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
}
