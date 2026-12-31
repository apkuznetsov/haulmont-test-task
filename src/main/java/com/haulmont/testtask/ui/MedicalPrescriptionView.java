package com.haulmont.testtask.ui;

import com.haulmont.testtask.pharmacydb.PharmacyRepository;
import com.haulmont.testtask.pharmacydb.dao.DoctorDao;
import com.haulmont.testtask.pharmacydb.dao.MedicalPrescriptionDao;
import com.haulmont.testtask.pharmacydb.dao.PatientDao;
import com.haulmont.testtask.pharmacydb.dto.Doctor;
import com.haulmont.testtask.pharmacydb.dto.MedicalPrescription;
import com.haulmont.testtask.pharmacydb.dto.Patient;
import com.haulmont.testtask.pharmacydb.dto.PrescriptionPriority;
import com.haulmont.testtask.ui.dialog.PrescriptionDialog;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Route(value = MainLayout.PRESCRIPTIONS, layout = MainLayout.class)
@PageTitle("Prescriptions")
public class MedicalPrescriptionView extends AbstractListView<MedicalPrescription> {

    /** Filter state meaning “do not filter by patient”; matches the DAO contract (patientId &lt; 0). */
    private static final long ANY_PATIENT = -1L;
    /** Filter state meaning “any priority”; the stored priorities are 1..3, so 0 cannot match a row. */
    private static final byte ANY_PRIORITY = 0;

    private final MedicalPrescriptionDao prescriptionDao =
            PharmacyRepository.getInstance().getDao().getMedicalPrescriptionDao();
    private final PatientDao patientDao = PharmacyRepository.getInstance().getDao().getPatientDao();
    private final DoctorDao doctorDao = PharmacyRepository.getInstance().getDao().getDoctorDao();

    private final ComboBox<Patient> patientFilter = new ComboBox<>("Patient");
    private final ComboBox<PrescriptionPriority> priorityFilter = new ComboBox<>("Priority");

    private Map<Long, String> patientNames = new HashMap<>();
    private Map<Long, String> doctorNames = new HashMap<>();

    public MedicalPrescriptionView() {
        super(I18n.tr("nav.prescriptions"));

        patientFilter.setItemLabelGenerator(p -> p.getSurname() + " " + p.getForename());
        patientFilter.setPlaceholder(I18n.tr("filter.anyPatient"));
        patientFilter.setClearButtonVisible(true);
        priorityFilter.setItemLabelGenerator(PrescriptionDialog::label);
        priorityFilter.setPlaceholder(I18n.tr("filter.anyPriority"));
        priorityFilter.setClearButtonVisible(true);
        patientFilter.addValueChangeListener(event -> refresh());
        priorityFilter.addValueChangeListener(event -> refresh());
        addFilterControl(patientFilter);
        addFilterControl(priorityFilter);

        run(() -> {
            List<Patient> patients = patientDao.getAllPatients();
            patientFilter.setItems(patients);
            patientNames = namesById(patients, Patient::getId, MedicalPrescriptionView::personName);
        });
        priorityFilter.setItems(PrescriptionPriority.values());
        refresh();
    }

    @Override
    protected void addColumns(Grid<MedicalPrescription> grid) {
        grid.addColumn(MedicalPrescription::getId).setHeader(I18n.tr("column.number")).setWidth("5rem");
        grid.addColumn(MedicalPrescription::getDescription).setHeader(I18n.tr("column.description")).setFlexGrow(2);
        grid.addColumn(this::patientName).setHeader(I18n.tr("column.patient"));
        grid.addColumn(this::doctorName).setHeader(I18n.tr("column.doctor"));
        grid.addColumn(p -> String.valueOf(p.getCreationDate()).substring(0, 16))
                .setHeader(I18n.tr("column.created"));
        grid.addColumn(p -> String.valueOf(p.getValidityDate()).substring(0, 16))
                .setHeader(I18n.tr("column.validUntil"));
        grid.addColumn(p -> PrescriptionDialog.caption(p.getPriority()))
                .setHeader(I18n.tr("column.priority")).setWidth("9rem");
    }

    @Override
    protected String searchPlaceholder() {
        return I18n.tr("search.description");
    }

    @Override
    protected List<MedicalPrescription> fetch(String filterValue) throws Exception {
        patientNames = loadPatientNames();
        doctorNames = loadDoctorNames();
        Patient patient = patientFilter.getValue();
        PrescriptionPriority priority = priorityFilter.getValue();
        return prescriptionDao.getMedicalPrescriptionsByFilters(
                filterValue,
                patient == null ? ANY_PATIENT : patient.getId(),
                priority == null ? ANY_PRIORITY : priority.getValue());
    }

    @Override
    protected void create() {
        openDialog(new MedicalPrescription());
    }

    @Override
    protected void edit(MedicalPrescription entity) {
        openDialog(entity);
    }

    @Override
    protected void delete(MedicalPrescription entity) throws Exception {
        prescriptionDao.deleteMedicalPrescription(entity.getId());
        refresh();
    }

    private void openDialog(MedicalPrescription entity) {
        try {
            List<Patient> patients = patientDao.getAllPatients();
            List<Doctor> doctors = doctorDao.getAllDoctors();
            new PrescriptionDialog(prescriptionDao, patients, doctors, this::refresh).edit(entity);
        } catch (Exception e) {
            com.vaadin.flow.component.notification.Notification.show(
                    I18n.tr("error.form") + " " + String.valueOf(e.getMessage()).split("\n")[0]);
        }
    }

    private String patientName(MedicalPrescription prescription) {
        return nameOf(patientNames, prescription.getPatientId());
    }

    private String doctorName(MedicalPrescription prescription) {
        return nameOf(doctorNames, prescription.getDoctorId());
    }

    private Map<Long, String> loadPatientNames() throws Exception {
        return namesById(patientDao.getAllPatients(), Patient::getId, MedicalPrescriptionView::personName);
    }

    private Map<Long, String> loadDoctorNames() throws Exception {
        return namesById(doctorDao.getAllDoctors(), Doctor::getId, MedicalPrescriptionView::personName);
    }

    /** id → display-name map for the grid and filter reference columns. */
    private static <T> Map<Long, String> namesById(List<T> entities, Function<T, Long> id, Function<T, String> name) {
        Map<Long, String> names = new HashMap<>();
        for (T entity : entities) {
            names.put(id.apply(entity), name.apply(entity));
        }
        return names;
    }

    private static String personName(Patient patient) {
        return patient.getSurname() + " " + patient.getForename();
    }

    private static String personName(Doctor doctor) {
        return doctor.getSurname() + " " + doctor.getForename();
    }

    private static String nameOf(Map<Long, String> names, long id) {
        String name = names.get(id);
        return name == null ? "#" + id : name;
    }
}
