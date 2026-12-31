package com.haulmont.testtask.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/** Message bundle contract: both languages carry exactly the same keys and usable texts. */
class I18nTest {

    private static final Locale EN = Locale.ENGLISH;
    private static final Locale RU = Locale.forLanguageTag("ru");

    @Test
    void keySetsMatch() throws IOException {
        Properties en = bundle("en");
        Properties ru = bundle("ru");
        assertEquals(en.stringPropertyNames(), ru.stringPropertyNames(),
                "ui_en.properties and ui_ru.properties must define the same keys");
    }

    @Test
    void everyValueIsNonBlank() throws IOException {
        for (String language : new String[] {"en", "ru"}) {
            Properties bundle = bundle(language);
            assertFalse(bundle.isEmpty(), "empty bundle: " + language);
            for (String key : bundle.stringPropertyNames()) {
                assertFalse(bundle.getProperty(key).isBlank(), language + ":" + key + " is blank");
            }
        }
    }

    @Test
    void translatesKnownAndUnknownKeys() {
        assertEquals("Add", I18n.translate("action.add", EN));
        assertEquals("Добавить", I18n.translate("action.add", RU));
        // Unknown keys fall back to the key itself instead of throwing.
        assertEquals("no.such.key", I18n.translate("no.such.key", EN));
        // Russian locale codes beyond plain "ru" still resolve to the Russian bundle.
        assertNotEquals(I18n.translate("action.add", EN), I18n.translate("action.add", Locale.forLanguageTag("ru-KZ")));
    }

    @Test
    void currentLocaleOutsideUiIsEnglish() {
        assertNull(com.vaadin.flow.component.UI.getCurrent());
        assertEquals(Locale.ENGLISH, I18n.current());
        assertEquals("Delete", I18n.tr("action.delete"));
    }

    private static Properties bundle(String language) throws IOException {
        Properties properties = new Properties();
        try (InputStream in = I18nTest.class.getResourceAsStream("/translations/ui_" + language + ".properties")) {
            assertNotNullResource(in, language);
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        return properties;
    }

    private static void assertNotNullResource(InputStream in, String language) {
        if (in == null) {
            throw new AssertionError("missing bundle resource: " + language);
        }
    }
}
