package com.haulmont.testtask.ui;

import com.haulmont.testtask.pharmacydb.PharmacyRepository;
import com.haulmont.testtask.pharmacydb.dao.DoctorDao;
import com.haulmont.testtask.pharmacydb.dto.DoctorMedicalPrescriptionsNumber;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/** Prescriptions written per doctor; doctors without prescriptions are shown with zero. */
@Route(value = MainLayout.STATISTICS, layout = MainLayout.class)
@PageTitle("Statistics")
public class StatisticsView extends VerticalLayout {

    private final DoctorDao doctorDao = PharmacyRepository.getInstance().getDao().getDoctorDao();
    private final Grid<DoctorMedicalPrescriptionsNumber> grid = new Grid<>();

    public StatisticsView() {
        setSizeFull();
        grid.setWidthFull();
        grid.addColumn(DoctorMedicalPrescriptionsNumber::getId).setHeader(I18n.tr("column.doctor")).setWidth("5rem");
        grid.addColumn(DoctorMedicalPrescriptionsNumber::getSurname).setHeader(I18n.tr("column.surname"));
        grid.addColumn(DoctorMedicalPrescriptionsNumber::getForename).setHeader(I18n.tr("column.name"));
        grid.addColumn(DoctorMedicalPrescriptionsNumber::getPatronymic).setHeader(I18n.tr("column.middle"));
        grid.addColumn(DoctorMedicalPrescriptionsNumber::getPrescriptionsNumber).setHeader(I18n.tr("column.prescriptions"));

        add(new H2(I18n.tr("statistics.heading")), grid);
        refresh();
    }

    private void refresh() {
        try {
            List<DoctorMedicalPrescriptionsNumber> rows = doctorDao.getAllDoctorsMedicalPrescriptionsNumbers();
            grid.setItems(rows);
        } catch (Exception e) {
            Notification.show(I18n.tr("error.statistics") + " " + String.valueOf(e.getMessage()).split("\n")[0]);
        }
    }
}
