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
        super("Doctors");
        toolbar.add(new Button("Show statistics",
                event -> getUI().ifPresent(ui -> ui.navigate(StatisticsView.class))));
        refresh();
    }

    @Override
    protected void addColumns(Grid<Doctor> grid) {
        grid.addColumn(Doctor::getId).setHeader("Number").setWidth("5rem");
        grid.addColumn(Doctor::getSurname).setHeader("Surname");
        grid.addColumn(Doctor::getForename).setHeader("Name");
        grid.addColumn(Doctor::getPatronymic).setHeader("Middle name");
        grid.addColumn(this::specializationName).setHeader("Specialization");
    }

    @Override
    protected String searchPlaceholder() {
        return "Search by surname…";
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
            Notification.show("Cannot load specializations: " + String.valueOf(e.getMessage()).split("\n")[0]);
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
