package com.haulmont.testtask;

import com.haulmont.testtask.ui.I18n;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.i18n.I18NProvider;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;
import java.util.List;
import java.util.Locale;

/**
 * Application shell: Vaadin Bootstraps the UI through this class.
 *
 * <p>Shell-level annotations (theme, viewport, push) belong here and nowhere else:
 * Vaadin rejects them on router layouts and views. Implementing {@link I18NProvider} here is the
 * documented registration route; message loading lives in {@link I18n}.
 */
@Theme(themeClass = Lumo.class)
public class AppShell implements AppShellConfigurator, I18NProvider {

    @Override
    public List<Locale> getProvidedLocales() {
        return I18n.LOCALES;
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params) {
        return I18n.translate(key, locale, params);
    }
}
