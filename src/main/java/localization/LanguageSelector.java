package localization;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class LanguageSelector {
    
    private static final String LANGUAGE_NAME_KEY = "language.name";

    private final List<String> languageNames = new ArrayList<>();
    private final List<Messages> messagesByChoice = new ArrayList<>();
    

    public LanguageSelector(LanguageCatalog catalog, String messagesBaseName) {
        for (Locale locale : catalog.getAvailableLocales()) {
            Messages messages = new Messages(messagesBaseName, locale);
            messagesByChoice.add(messages);
            languageNames.add(messages.get(LANGUAGE_NAME_KEY));
        }
    }

    public List<String> getLanguageNames() {
        return Collections.unmodifiableList(languageNames);
    }

    public Messages select(String input) {
        String trimmed = input.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Error: Language choice must not be empty");
        }
        int choice = parseChoice(trimmed);
        if (choice < 1 || choice > messagesByChoice.size()) {
            throw new IllegalArgumentException("Error: Language choice out of range: " + choice);
        }
        return messagesByChoice.get(choice - 1);
    }

    private static int parseChoice(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                "Error: Language choice must be a number: " + text, e);
        }
    }
}
