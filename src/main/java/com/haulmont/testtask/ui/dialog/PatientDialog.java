package com.haulmont.testtask.ui.dialog;

import com.haulmont.testtask.pharmacydb.dao.PatientDao;
import com.haulmont.testtask.pharmacydb.dto.Patient;
import com.haulmont.testtask.ui.AbstractEditDialog;
import com.haulmont.testtask.ui.I18n;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.RegexpValidator;

/** Patient editor: name fields plus a phone matching the database constraint. */
public class PatientDialog extends AbstractEditDialog<Patient> {

    private static final String PHONE_PATTERN = "[0-9]{1,11}";

    private final PatientDao patientDao;
    private final Runnable onSaved;

    private final TextField forename = new TextField(I18n.tr("column.name"));
    private final TextField patronymic = new TextField(I18n.tr("column.middle"));
    private final TextField surname = new TextField(I18n.tr("column.surname"));
    private final TextField phone = new TextField(I18n.tr("column.phone"));

    public PatientDialog(PatientDao patientDao, Runnable onSaved) {
        super(I18n.tr("patient.title"));
        this.patientDao = patientDao;
        this.onSaved = onSaved;
        phone.setHelperText(I18n.tr("helper.phone"));
        initForm(buildBinder(), surname, forename, patronymic, phone);
    }

    private Binder<Patient> buildBinder() {
        Binder<Patient> result = new Binder<>(Patient.class);
        result.forField(surname)
                .withValidator(new com.vaadin.flow.data.validator.StringLengthValidator(
                        I18n.tr("validation.surname"), 1, 50))
                .bind("surname");
        result.forField(forename)
                .withValidator(new com.vaadin.flow.data.validator.StringLengthValidator(
                        I18n.tr("validation.name"), 1, 50))
                .bind("forename");
        result.bind(patronymic, "patronymic");
        result.forField(phone)
                .withValidator(new RegexpValidator(PHONE_PATTERN, I18n.tr("validation.phone")))
                .bind("phone");
        return result;
    }

    @Override
    protected void persist(Patient patient) throws Exception {
        if (patient.isPersisted()) {
            patientDao.updatePatient(patient);
        } else {
            patientDao.insertPatient(patient);
        }
        onSaved.run();
    }
}
