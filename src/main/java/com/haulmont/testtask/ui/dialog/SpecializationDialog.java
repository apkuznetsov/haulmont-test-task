package com.haulmont.testtask.ui.dialog;

import com.haulmont.testtask.pharmacydb.dao.DoctorSpecializationDao;
import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;
import com.haulmont.testtask.ui.AbstractEditDialog;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.component.textfield.TextField;

/** Specialization editor: a single required name. */
public class SpecializationDialog extends AbstractEditDialog<DoctorSpecialization> {

    private final DoctorSpecializationDao dao;
    private final Runnable onSaved;
    private final TextField name = new TextField("Name");

    public SpecializationDialog(DoctorSpecializationDao dao, Runnable onSaved) {
        super("Specialization");
        this.dao = dao;
        this.onSaved = onSaved;
        name.setHelperText("up to 100 characters");

        Binder<DoctorSpecialization> binder = new Binder<>(DoctorSpecialization.class);
        binder.forField(name)
                .withValidator(new StringLengthValidator("Name is required", 1, 100))
                .bind("name");
        initForm(binder, name);
    }

    @Override
    protected void persist(DoctorSpecialization entity) throws Exception {
        if (entity.isPersisted()) {
            dao.updateDoctorSpecialization(entity);
        } else {
            dao.insertDoctorSpecialization(entity);
        }
        onSaved.run();
    }
}
