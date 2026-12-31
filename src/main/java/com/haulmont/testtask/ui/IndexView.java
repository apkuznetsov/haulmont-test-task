package com.haulmont.testtask.ui;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Start screen: what the application is and where to go. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Polyclinic prescriptions")
public class IndexView extends VerticalLayout {

    public IndexView() {
        add(new H1("Polyclinic prescriptions"),
                new Paragraph("Patients, doctors, specializations and medical prescriptions, "
                        + "stored in an embedded HSQLDB database."),
                new Paragraph("Pick a section in the navigation bar above."));
    }
}
