package localization;

import java.util.Locale;

public final class LanguageSelector {

    public LanguageSelector(LanguageCatalog catalog, String messagesBaseName) {
        for (Locale locale : catalog.getAvailableLocales()) {
            new Messages(messagesBaseName, locale);
        }
    }
}
