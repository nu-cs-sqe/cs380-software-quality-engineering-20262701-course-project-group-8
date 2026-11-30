# BVA Analysis: `LanguageSelector`

## Design Under Test

```java
package localization;

public final class LanguageSelector {
    public LanguageSelector(LanguageCatalog catalog, String messagesBaseName)
    public List<String> getLanguageNames()
    public Messages select(String input)
}
```

`LanguageSelector` turns the languages in a `LanguageCatalog` into a menu and turns the player's menu choice into a `Messages` object. It holds the parsing and validation logic, so `Main` only reads a line and prints text.

Real usage in `Main`:
```java
LanguageCatalog catalog = new LanguageCatalog("i18n/languages.properties");
LanguageSelector selector = new LanguageSelector(catalog, "i18n/messages");
// print "1. English", "2. 日本語" from getLanguageNames()
// read a line, call select(line); on IllegalArgumentException ask again
```

The menu prompt is shown before a language is chosen, so `Main` prints it with `Messages.DEFAULT_LOCALE` (English).

Test resource files in `src/test/resources/i18n/`:
- `selector_en.properties`: `language.name=English`
- `selector_ja.properties`: `language.name=日本語`
- Catalogs reused from `LanguageCatalog` tests: `languages_one.properties` (`en`), `languages_two.properties` (`en,ja`)

Rules:
- `null` catalog or `null` base name -> `NullPointerException`.
- The constructor loads a `Messages` object for every locale in the catalog. If any bundle is missing -> `IllegalArgumentException` (from `Messages`).
- `getLanguageNames()` returns each language's `language.name` value, in catalog order. The list is unmodifiable.
- `select(input)` takes the player's 1-based menu choice as text. Spaces around the number are trimmed.
- `null` input -> `NullPointerException`.
- Empty input, non-numeric input, or a number outside [1, size] -> `IllegalArgumentException`.
- A valid choice returns the `Messages` object for that language.

## Step 1-3: Analysis

### Method: `LanguageSelector(LanguageCatalog catalog, String messagesBaseName)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `catalog` | Pointer | `null`, non-null |
| Input | `messagesBaseName` | Pointer | `null`, non-null |
| Input | bundle for each locale | Cases | all found, one missing |
| Output | new object, or exception | Cases | created, `NullPointerException`, `IllegalArgumentException` |

### Method: `getLanguageNames()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | number of locales in the catalog | Interval [1, ∞) | 1, 2 |
| Output | list of language names | Collection | 1 name, 2 names in catalog order, unmodifiable |

### Method: `select(String input)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `input` | Pointer | `null`, non-null |
| Input | `input` format | Cases | empty, non-numeric, number, number with spaces around it |
| Input | menu choice | Interval [1, size] | 0, 1, size, size + 1 |
| Output | | Cases | `Messages` for the chosen locale, `NullPointerException`, `IllegalArgumentException` |

## Step 4: Test Cases

### Method under test: `LanguageSelector(LanguageCatalog catalog, String messagesBaseName)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | `catalog` is `null`, `messagesBaseName` is `"i18n/selector"` | `NullPointerException` is thrown | :x: |
| Test Case 2  | `catalog` from `languages_two.properties`, `messagesBaseName` is `null` | `NullPointerException` is thrown | :x: |
| Test Case 3  | `catalog` from `languages_two.properties`, `messagesBaseName` is `"i18n/does_not_exist"` | `IllegalArgumentException` is thrown | :x: |
| Test Case 4  | `catalog` from `languages_two.properties`, `messagesBaseName` is `"i18n/selector"` | A `LanguageSelector` object is created without exception | :x: |

### Method under test: `getLanguageNames()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 5  | Created from `languages_one.properties` (1 locale) | Returns `["English"]` | :x: |
| Test Case 6  | Created from `languages_two.properties` (2 locales) | Returns `["English", "日本語"]` in this order | :x: |
| Test Case 7  | Created from `languages_two.properties`; the caller tries to `add()` to the returned list | `UnsupportedOperationException` is thrown | :x: |

### Method under test: `select(String input)`
All cases use a selector created from `languages_two.properties` (size = 2).

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 8  | `input` is `null` | `NullPointerException` is thrown | :x: |
| Test Case 9  | `input` is `""` | `IllegalArgumentException` is thrown | :x: |
| Test Case 10 | `input` is `"abc"` | `IllegalArgumentException` is thrown | :x: |
| Test Case 11 | `input` is `"0"` (below minimum) | `IllegalArgumentException` is thrown | :x: |
| Test Case 12 | `input` is `"1"` (minimum) | Returns `Messages` whose locale is `en` | :x: |
| Test Case 13 | `input` is `"2"` (size, maximum) | Returns `Messages` whose locale is `ja` | :x: |
| Test Case 14 | `input` is `"3"` (size + 1) | `IllegalArgumentException` is thrown | :x: |
| Test Case 15 | `input` is `" 2 "` (spaces around a valid number) | Returns `Messages` whose locale is `ja` | :x: |