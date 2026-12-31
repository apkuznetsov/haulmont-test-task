package com.haulmont.testtask.ui;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinServiceInitListener;
import com.vaadin.flow.server.VaadinSession;
import java.util.Locale;

/**
 * Sets the UI locale at startup. Vaadin leaves {@code UI.getLocale()} at the JVM default, which
 * would make the language depend on the server's OS; instead: an explicit navbar choice wins
 * (stored in the session), otherwise the browser's language decides, and anything unknown falls
 * back to English — the shipped default.
 *
 * <p>Registered through {@code META-INF/services/com.vaadin.flow.server.VaadinServiceInitListener}.
 */
public class LocaleInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(initEvent -> {
            var ui = initEvent.getUI();
            VaadinSession session = ui.getSession();
            LanguageChoice explicit = session == null ? null : session.getAttribute(LanguageChoice.class);
            if (explicit != null) {
                ui.setLocale(explicit.locale);
                return;
            }
            VaadinRequest request = VaadinRequest.getCurrent();
            Locale browser = request == null ? Locale.ENGLISH : request.getLocale();
            ui.setLocale(browser != null && "ru".equalsIgnoreCase(browser.getLanguage())
                    ? I18n.LOCALES.get(1)
                    : I18n.LOCALES.get(0));
        });
    }
}
