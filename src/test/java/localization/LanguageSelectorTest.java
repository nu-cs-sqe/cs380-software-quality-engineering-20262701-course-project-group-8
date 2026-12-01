package localization;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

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
}
