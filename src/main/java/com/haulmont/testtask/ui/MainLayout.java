package com.haulmont.testtask.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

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
        H2 title = new H2("Polyclinic prescriptions");
        title.getStyle().set("margin", "0").set("font-size", "var(--lumo-title-font-size)");

        HorizontalLayout nav = new HorizontalLayout(
                new RouterLink("Patients", PatientView.class),
                new RouterLink("Doctors", DoctorView.class),
                new RouterLink("Specializations", DoctorSpecializationView.class),
                new RouterLink("Prescriptions", MedicalPrescriptionView.class),
                new RouterLink("Statistics", StatisticsView.class));
        nav.setPadding(false);
        nav.setSpacing(true);

        addToNavbar(new VerticalLayout(title, nav));
    }
}
