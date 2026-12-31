package com.haulmont.testtask.ui;

import com.haulmont.testtask.pharmacydb.PharmacyRepository;
import com.haulmont.testtask.pharmacydb.dao.DoctorDao;
import com.haulmont.testtask.pharmacydb.dao.DoctorSpecializationDao;
import com.haulmont.testtask.pharmacydb.dto.Doctor;
import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;
import com.haulmont.testtask.ui.dialog.DoctorDialog;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = MainLayout.DOCTORS, layout = MainLayout.class)
@PageTitle("Doctors")
public class DoctorView extends AbstractListView<Doctor> {

    private final DoctorDao doctorDao = PharmacyRepository.getInstance().getDao().getDoctorDao();
    private final DoctorSpecializationDao specializationDao =
            PharmacyRepository.getInstance().getDao().getDoctorSpecializationDao();

    public DoctorView() {
        super(I18n.tr("nav.doctors"));
        toolbar.add(new Button(I18n.tr("doctor.showStatistics"),
                event -> getUI().ifPresent(ui -> ui.navigate(StatisticsView.class))));
        refresh();
    }

    @Override
    protected void addColumns(Grid<Doctor> grid) {
        grid.addColumn(Doctor::getId).setHeader(I18n.tr("column.number")).setWidth("5rem");
        grid.addColumn(Doctor::getSurname).setHeader(I18n.tr("column.surname"));
        grid.addColumn(Doctor::getForename).setHeader(I18n.tr("column.name"));
        grid.addColumn(Doctor::getPatronymic).setHeader(I18n.tr("column.middle"));
        grid.addColumn(this::specializationName).setHeader(I18n.tr("column.specialization"));
    }

    @Override
    protected String searchPlaceholder() {
        return I18n.tr("search.surname");
    }

    @Override
    protected List<Doctor> fetch(String filterValue) throws Exception {
        return filterValue.isEmpty() ? doctorDao.getAllDoctors() : doctorDao.getDoctorsBySurname(filterValue);
    }

    @Override
    protected void create() {
        openDialog(new Doctor());
    }

    @Override
    protected void edit(Doctor entity) {
        openDialog(entity);
    }

    @Override
    protected void delete(Doctor entity) throws Exception {
        doctorDao.deleteDoctor(entity.getId());
        refresh();
    }

    private void openDialog(Doctor entity) {
        try {
            List<DoctorSpecialization> specializations = specializationDao.getAllDoctorSpecializations();
            new DoctorDialog(doctorDao, specializations, this::refresh).edit(entity);
        } catch (Exception e) {
            Notification.show(I18n.tr("error.specializations") + " "
                    + String.valueOf(e.getMessage()).split("\n")[0]);
        }
    }

    private String specializationName(Doctor doctor) {
        try {
            for (DoctorSpecialization specialization : specializationDao.getAllDoctorSpecializations()) {
                if (specialization.getId() == doctor.getSpecializationId()) {
                    return specialization.getName();
                }
            }
        } catch (Exception e) {
            return "?";
        }
        return "?";
    }
}
