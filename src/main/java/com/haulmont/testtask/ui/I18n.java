package com.haulmont.testtask.ui;

import com.vaadin.flow.component.UI;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * UI messages in English and Russian, loaded from {@code /translations/ui_xx.properties}.
 *
 * <p>{@link AppShell} exposes this as the Vaadin {@code I18NProvider}; {@link #tr(String)} is the
 * form used by view and dialog code. Messages are deliberately kept out of Java sources, so
 * a Cyrillic scan of {@code src/main/java} stays empty: every user-visible string lives in the
 * resource bundles, and a missing key falls back to English rather than to an exception.
 */
public final class I18n {

    public static final List<Locale> LOCALES = List.of(Locale.ENGLISH, Locale.forLanguageTag("ru"));

    private static final Map<Locale, Properties> BUNDLES = load();

    private I18n() {
    }

    /** Locale of the running UI; English outside a UI context (tests, tooling). */
    public static Locale current() {
        UI ui = UI.getCurrent();
        return ui == null ? Locale.ENGLISH : normalize(ui.getLocale());
    }

    /** Translates a key for the current UI locale, formatting any {0}.. parameters. */
    public static String tr(String key, Object... params) {
        return translate(key, current(), params);
    }

    /** Translates a key for an explicit locale; unknown keys fall back to English, then to the key. */
    public static String translate(String key, Locale locale, Object... params) {
        Properties english = BUNDLES.get(Locale.ENGLISH);
        Properties bundle = BUNDLES.getOrDefault(normalize(locale), english);
        String pattern = bundle.getProperty(key);
        if (pattern == null) {
            pattern = english.getProperty(key, key);
        }
        return params.length == 0 ? pattern : new MessageFormat(pattern, Locale.ROOT).format(params);
    }

    private static Locale normalize(Locale locale) {
        return locale != null && "ru".equalsIgnoreCase(locale.getLanguage())
                ? Locale.forLanguageTag("ru")
                : Locale.ENGLISH;
    }

    private static Map<Locale, Properties> load() {
        Map<Locale, Properties> bundles = new HashMap<>();
        for (Locale locale : LOCALES) {
            String path = "/translations/ui_" + locale.getLanguage() + ".properties";
            Properties properties = new Properties();
            try (InputStream in = I18n.class.getResourceAsStream(path)) {
                if (in == null) {
                    throw new IOException("Missing message bundle: " + path);
                }
                properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot load UI messages", e);
            }
            bundles.put(normalize(locale), properties);
        }
        return bundles;
    }
}
