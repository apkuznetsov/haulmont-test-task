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
        add(new H1(I18n.tr("app.title")),
                new Paragraph(I18n.tr("index.p1")),
                new Paragraph(I18n.tr("index.p2")));
    }
}
