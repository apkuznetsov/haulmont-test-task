package com.haulmont.testtask;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;

/**
 * Application shell: Vaadin Bootstraps the UI through this class.
 *
 * <p>Shell-level annotations (theme, viewport, push) belong here and nowhere else:
 * Vaadin rejects them on router layouts and views.
 */
@Theme(themeClass = Lumo.class)
public class AppShell implements AppShellConfigurator {
}
