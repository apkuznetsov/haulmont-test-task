package com.haulmont.testtask.ui;

import com.haulmont.testtask.pharmacydb.PharmacyRepository;
import com.haulmont.testtask.pharmacydb.dao.PatientDao;
import com.haulmont.testtask.pharmacydb.dto.Patient;
import com.haulmont.testtask.ui.dialog.PatientDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = MainLayout.PATIENTS, layout = MainLayout.class)
@PageTitle("Patients")
public class PatientView extends AbstractListView<Patient> {

    private final PatientDao patientDao = PharmacyRepository.getInstance().getDao().getPatientDao();

    public PatientView() {
        super("Patients");
        refresh();
    }

    @Override
    protected void addColumns(Grid<Patient> grid) {
        grid.addColumn(Patient::getId).setHeader("Number").setWidth("4.5rem");
        grid.addColumn(Patient::getSurname).setHeader("Surname");
        grid.addColumn(Patient::getForename).setHeader("Name");
        grid.addColumn(Patient::getPatronymic).setHeader("Middle name");
        grid.addColumn(Patient::getPhone).setHeader("Phone");
    }

    @Override
    protected String searchPlaceholder() {
        return "Search by surname…";
    }

    @Override
    protected List<Patient> fetch(String filterValue) throws Exception {
        return filterValue.isEmpty() ? patientDao.getAllPatients() : patientDao.getPatientsBySurname(filterValue);
    }

    @Override
    protected void create() {
        new PatientDialog(patientDao, this::refresh).edit(new Patient());
    }

    @Override
    protected void edit(Patient entity) {
        new PatientDialog(patientDao, this::refresh).edit(entity);
    }

    @Override
    protected void delete(Patient entity) throws Exception {
        patientDao.deletePatient(entity.getId());
        refresh();
    }
}
