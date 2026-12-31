package com.haulmont.testtask.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import java.util.Locale;

/**
 * Shared application frame: product title and the navigation bar. Every view is rendered inside it
 * through {@code @Route(value = "...", layout = MainLayout.class)}.
 */
public class MainLayout extends AppLayout {

    public static final String PATIENTS = "patients";
    public static final String DOCTORS = "doctors";
    public static final String SPECIALIZATIONS = "specializations";
    public static final String PRESCRIPTIONS = "prescriptions";
    public static final String STATISTICS = "statistics";

    public MainLayout() {
        H2 title = new H2(I18n.tr("app.title"));
        title.getStyle().set("margin", "0").set("font-size", "var(--lumo-title-font-size)");

        HorizontalLayout nav = new HorizontalLayout(
                new RouterLink(I18n.tr("nav.patients"), PatientView.class),
                new RouterLink(I18n.tr("nav.doctors"), DoctorView.class),
                new RouterLink(I18n.tr("nav.specializations"), DoctorSpecializationView.class),
                new RouterLink(I18n.tr("nav.prescriptions"), MedicalPrescriptionView.class),
                new RouterLink(I18n.tr("nav.statistics"), StatisticsView.class));
        nav.setPadding(false);
        nav.setSpacing(true);

        // The caption is the name of the other language in each bundle, so the control needs no
        // own message. The choice is stored as a session attribute (see LocaleInitListener), then
        // the page reloads: the next UI start picks the language up and rebuilds every label.
        Button language = new Button(I18n.tr("nav.language"), event -> {
            UI ui = event.getSource().getUI().orElse(null);
            if (ui == null) {
                return;
            }
            Locale next = I18n.current().equals(I18n.LOCALES.get(0))
                    ? I18n.LOCALES.get(1)
                    : I18n.LOCALES.get(0);
            ui.setLocale(next);
            if (ui.getSession() != null) {
                ui.getSession().setAttribute(LanguageChoice.class, new LanguageChoice(next));
            }
            ui.getPage().executeJs("window.location.reload()");
        });
        language.addThemeVariants(com.vaadin.flow.component.button.ButtonVariant.LUMO_TERTIARY);

        VerticalLayout frame = new VerticalLayout(title, nav);
        frame.setSizeFull();
        HorizontalLayout bar = new HorizontalLayout(frame, language);
        bar.setWidthFull();
        bar.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        addToNavbar(bar);
    }
}
