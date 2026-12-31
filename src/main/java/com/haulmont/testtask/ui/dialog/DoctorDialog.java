package com.haulmont.testtask.ui.dialog;

import com.haulmont.testtask.pharmacydb.dao.DoctorDao;
import com.haulmont.testtask.pharmacydb.dto.Doctor;
import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;
import com.haulmont.testtask.ui.AbstractEditDialog;
import com.haulmont.testtask.ui.I18n;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;

import java.util.List;

/** Doctor editor: name fields plus a specialization picked from the existing ones. */
public class DoctorDialog extends AbstractEditDialog<Doctor> {

    private final DoctorDao doctorDao;
    private final Runnable onSaved;
    private final List<DoctorSpecialization> specializations;

    private final TextField surname = new TextField(I18n.tr("column.surname"));
    private final TextField forename = new TextField(I18n.tr("column.name"));
    private final TextField patronymic = new TextField(I18n.tr("column.middle"));
    private final ComboBox<DoctorSpecialization> specialization =
            new ComboBox<>(I18n.tr("column.specialization"));

    public DoctorDialog(DoctorDao doctorDao, List<DoctorSpecialization> specializations, Runnable onSaved) {
        super(I18n.tr("doctor.title"));
        this.doctorDao = doctorDao;
        this.specializations = specializations;
        this.onSaved = onSaved;

        specialization.setItems(specializations);
        specialization.setItemLabelGenerator(DoctorSpecialization::getName);

        Binder<Doctor> binder = new Binder<>(Doctor.class);
        binder.forField(surname)
                .withValidator(new StringLengthValidator(I18n.tr("validation.surname"), 1, 50))
                .bind("surname");
        binder.forField(forename)
                .withValidator(new StringLengthValidator(I18n.tr("validation.name"), 1, 50))
                .bind("forename");
        binder.bind(patronymic, "patronymic");
        binder.forField(specialization)
                .withValidator(value -> value != null, I18n.tr("validation.specialization"))
                .withConverter(
                        (DoctorSpecialization value) -> value == null ? -1L : value.getId(),
                        this::byId,
                        I18n.tr("validation.unknownSpecialization"))
                .bind(Doctor::getSpecializationId, Doctor::setSpecializationId);
        initForm(binder, surname, forename, patronymic, specialization);
    }

    private DoctorSpecialization byId(Long id) {
        if (id == null) {
            return null;
        }
        for (DoctorSpecialization specialization : specializations) {
            if (specialization.getId() == id) {
                return specialization;
            }
        }
        return null;
    }

    @Override
    protected void persist(Doctor doctor) throws Exception {
        if (doctor.isPersisted()) {
            doctorDao.updateDoctor(doctor);
        } else {
            doctorDao.insertDoctor(doctor);
        }
        onSaved.run();
    }
}
