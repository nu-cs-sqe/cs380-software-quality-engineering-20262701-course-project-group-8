package localization;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Locale;

public class LanguageSelectorTest {
    
    // TC1
    @Test 
    public void constructor_missingMessagesBundle_throwsIllegalArgumentException() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        assertThrows(IllegalArgumentException.class, 
            () -> new LanguageSelector(catalog, "i18n/does_not_exist"));
    }

    // TC2
    @Test 
    public void constructor_allMessagesBundlesExist_createsObject() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        assertDoesNotThrow(
            () -> new LanguageSelector(catalog, "i18n/selector"));
    }

    // TC3
    @Test 
    public void getLanguageNames_oneLocale_returnsSingleName() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_one.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        assertEquals(List.of("English"), selector.getLanguageNames());
    }

    // TC4
    @Test 
    public void getLanguageNames_twoLocales_returnsNamesInCatalogOrder() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        assertEquals(List.of("English", "日本語"), selector.getLanguageNames());
    }

    // TC5
    @Test 
    public void getLanguageNames_addToReturnedList_throwsUnsupportedOperationException() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        List<String> names = selector.getLanguageNames();
        assertThrows(UnsupportedOperationException.class, 
            () -> names.add("Français"));
    }

    // TC6
    @Test 
    public void select_emptyInput_throwsIllegalArgumentException() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        assertThrows(IllegalArgumentException.class, 
            () -> selector.select(""));
    }

    // TC7
    @Test 
    public void select_nonNumericInput_throwsIllegalArgumentException() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        assertThrows(IllegalArgumentException.class, 
            () -> selector.select("abc"));
    }

    // TC8
    @Test
    public void select_belowMinimumChoice_throwsIllegalArgumentException() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        assertThrows(IllegalArgumentException.class, 
            () -> selector.select("0"));
    }

    // TC9
    @Test
    public void select_minimumChoice_returnsFirstLanguageMessages() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        Messages messages = selector.select("1");
        assertEquals(Locale.forLanguageTag("en"), messages.getLocale());
    }

    // TC10
    @Test 
    public void select_maximumChoice_returnsLastLanguageMessages() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        Messages messages = selector.select("2");
        assertEquals(Locale.forLanguageTag("ja"), messages.getLocale());
    }

    // TC11
    @Test 
    public void select_aboveMaximumChoice_throwsIllegalArgumentException() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        assertThrows(IllegalArgumentException.class, 
            () -> selector.select("3"));
    }

    // TC12
    @Test 
    public void select_validChoiceWithSurroundingSpaces_returnsMatchingMessages() {
        LanguageCatalog catalog = new LanguageCatalog("i18n/languages_two.properties");
        LanguageSelector selector = new LanguageSelector(catalog, "i18n/selector");
        Messages messages = selector.select(" 2 ");
        assertEquals(Locale.forLanguageTag("ja"), messages.getLocale());
    }
}
