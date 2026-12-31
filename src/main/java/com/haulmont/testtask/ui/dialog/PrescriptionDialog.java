package com.haulmont.testtask.ui.dialog;

import com.haulmont.testtask.pharmacydb.dao.MedicalPrescriptionDao;
import com.haulmont.testtask.pharmacydb.dto.Doctor;
import com.haulmont.testtask.pharmacydb.dto.MedicalPrescription;
import com.haulmont.testtask.pharmacydb.dto.Patient;
import com.haulmont.testtask.pharmacydb.dto.PrescriptionPriority;
import com.haulmont.testtask.ui.AbstractEditDialog;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.StringLengthValidator;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

/**
 * Prescription editor. Priority is stored as 1..3 — the values allowed by the database check
 * constraint ({@code priority > 0 AND priority < 4}); the form offers the three labels of the
 * assignment (Normal, Cito, Statim), mapped to those numbers by {@link PrescriptionPriority}.
 */
public class PrescriptionDialog extends AbstractEditDialog<MedicalPrescription> {

    private final MedicalPrescriptionDao prescriptionDao;
    private final Runnable onSaved;

    private final TextArea description = new TextArea("Description");
    private final ComboBox<Patient> patient = new ComboBox<>("Patient");
    private final ComboBox<Doctor> doctor = new ComboBox<>("Doctor");
    private final DatePicker validityDate = new DatePicker("Valid until");
    private final ComboBox<PrescriptionPriority> priority = new ComboBox<>("Priority");

    public PrescriptionDialog(MedicalPrescriptionDao prescriptionDao, List<Patient> patients,
                              List<Doctor> doctors, Runnable onSaved) {
        super("Prescription");
        this.prescriptionDao = prescriptionDao;
        this.onSaved = onSaved;

        description.setHelperText("up to 1000 characters");
        patient.setItems(patients);
        patient.setItemLabelGenerator(p -> p.getSurname() + " " + p.getForename());
        doctor.setItems(doctors);
        doctor.setItemLabelGenerator(d -> d.getSurname() + " " + d.getForename());
        priority.setItems(PrescriptionPriority.values());
        priority.setItemLabelGenerator(PrescriptionPriority::getLabel);
        priority.setHelperText("stored as 1..3 in the database");

        Binder<MedicalPrescription> binder = new Binder<>(MedicalPrescription.class);
        binder.forField(description)
                .withValidator(new StringLengthValidator("Description is required", 1, 1000))
                .bind("description");
        binder.forField(patient)
                .withValidator(value -> value != null, "Patient is required")
                .withConverter((Patient value) -> value == null ? -1L : value.getId(),
                        id -> id == null || id < 0 ? null : find(patientItems(), id), "Unknown patient")
                .bind(MedicalPrescription::getPatientId, MedicalPrescription::setPatientId);
        binder.forField(doctor)
                .withValidator(value -> value != null, "Doctor is required")
                .withConverter((Doctor value) -> value == null ? -1L : value.getId(),
                        id -> id == null || id < 0 ? null : find(doctorItems(), id), "Unknown doctor")
                .bind(MedicalPrescription::getDoctorId, MedicalPrescription::setDoctorId);
        binder.forField(validityDate)
                .withValidator(value -> value != null, "Validity date is required")
                .withConverter(PrescriptionDialog::toTimestamp, PrescriptionDialog::toDate,
                        "Invalid date")
                .bind(MedicalPrescription::getValidityDate, MedicalPrescription::setValidityDate);
        binder.forField(priority)
                .withValidator(value -> value != null, "Priority is required")
                .withConverter((PrescriptionPriority value) -> value == null ? 0 : value.getValue(),
                        PrescriptionPriority::of, "Unknown priority")
                .bind(MedicalPrescription::getPriority, MedicalPrescription::setPriority);
        initForm(binder, description, patient, doctor, validityDate, priority);
    }

    @Override
    protected void afterBind(MedicalPrescription prescription) {
        if (prescription.getCreationDate() == null) {
            prescription.setCreationDate(new Timestamp(System.currentTimeMillis()));
        }
    }

    private List<Patient> patientItems() {
        return (List<Patient>) ((com.vaadin.flow.data.provider.ListDataProvider<Patient>) patient.getDataProvider())
                .getItems();
    }

    private List<Doctor> doctorItems() {
        return (List<Doctor>) ((com.vaadin.flow.data.provider.ListDataProvider<Doctor>) doctor.getDataProvider())
                .getItems();
    }

    private static <T> T find(List<T> items, long id) {
        for (T item : items) {
            long itemId = item instanceof Patient ? ((Patient) item).getId() : ((Doctor) item).getId();
            if (itemId == id) {
                return item;
            }
        }
        return null;
    }

    private static Timestamp toTimestamp(LocalDate date) {
        return date == null ? null : Timestamp.valueOf(date.atStartOfDay());
    }

    private static LocalDate toDate(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime().toLocalDate();
    }

    @Override
    protected void persist(MedicalPrescription prescription) throws Exception {
        if (prescription.isPersisted()) {
            prescriptionDao.updateMedicalPrescription(prescription);
        } else {
            prescriptionDao.insertMedicalPrescription(prescription);
        }
        onSaved.run();
    }
}
