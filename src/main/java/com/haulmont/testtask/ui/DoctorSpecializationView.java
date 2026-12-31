package com.haulmont.testtask.ui;

import com.haulmont.testtask.pharmacydb.PharmacyRepository;
import com.haulmont.testtask.pharmacydb.dao.DoctorSpecializationDao;
import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;
import com.haulmont.testtask.ui.dialog.SpecializationDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = MainLayout.SPECIALIZATIONS, layout = MainLayout.class)
@PageTitle("Specializations")
public class DoctorSpecializationView extends AbstractListView<DoctorSpecialization> {

    private final DoctorSpecializationDao dao =
            PharmacyRepository.getInstance().getDao().getDoctorSpecializationDao();

    public DoctorSpecializationView() {
        super("Specializations");
        refresh();
    }

    @Override
    protected void addColumns(Grid<DoctorSpecialization> grid) {
        grid.addColumn(DoctorSpecialization::getId).setHeader("Number").setWidth("5rem");
        grid.addColumn(DoctorSpecialization::getName).setHeader("Name");
    }

    @Override
    protected String searchPlaceholder() {
        return "Search by name…";
    }

    @Override
    protected List<DoctorSpecialization> fetch(String filterValue) throws Exception {
        return filterValue.isEmpty() ? dao.getAllDoctorSpecializations() : dao.getDoctorSpecializationsByName(filterValue);
    }

    @Override
    protected void create() {
        new SpecializationDialog(dao, this::refresh).edit(new DoctorSpecialization());
    }

    @Override
    protected void edit(DoctorSpecialization entity) {
        new SpecializationDialog(dao, this::refresh).edit(entity);
    }

    @Override
    protected void delete(DoctorSpecialization entity) throws Exception {
        dao.deleteDoctorSpecialization(entity.getId());
        refresh();
    }
}
