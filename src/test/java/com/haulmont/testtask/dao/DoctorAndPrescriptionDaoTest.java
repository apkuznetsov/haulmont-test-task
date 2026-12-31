package com.haulmont.testtask.dao;

import com.haulmont.testtask.pharmacydb.dao.DoctorDao;
import com.haulmont.testtask.pharmacydb.dao.DoctorSpecializationDao;
import com.haulmont.testtask.pharmacydb.dao.MedicalPrescriptionDao;
import com.haulmont.testtask.pharmacydb.dao.PatientDao;
import com.haulmont.testtask.pharmacydb.dto.Doctor;
import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;
import com.haulmont.testtask.pharmacydb.dto.MedicalPrescription;
import com.haulmont.testtask.pharmacydb.dto.Patient;
import com.haulmont.testtask.pharmacydb.hsqldb.HsqldbDoctorDao;
import com.haulmont.testtask.pharmacydb.hsqldb.HsqldbDoctorSpecializationDao;
import com.haulmont.testtask.pharmacydb.hsqldb.HsqldbMedicalPrescriptionDao;
import com.haulmont.testtask.pharmacydb.hsqldb.HsqldbPatientDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DoctorAndPrescriptionDaoTest {

    private String url;
    private DoctorSpecializationDao specializationDao;
    private DoctorDao doctorDao;
    private PatientDao patientDao;
    private MedicalPrescriptionDao prescriptionDao;

    @BeforeEach
    void setUp() throws Exception {
        url = SchemaFixture.freshDatabase();
        specializationDao = new HsqldbDoctorSpecializationDao(url, "SA", "");
        doctorDao = new HsqldbDoctorDao(url, "SA", "");
        patientDao = new HsqldbPatientDao(url, "SA", "");
        prescriptionDao = new HsqldbMedicalPrescriptionDao(url, "SA", "");

        specializationDao.insertDoctorSpecialization(new DoctorSpecialization("therapist"));
        specializationDao.insertDoctorSpecialization(new DoctorSpecialization("surgeon"));
    }

    private long specializationId(String name) throws Exception {
        return specializationDao.getAllDoctorSpecializations().stream()
                .filter(s -> name.equals(s.getName()))
                .map(DoctorSpecialization::getId)
                .findFirst()
                .orElseThrow(IllegalStateException::new);
    }

    private long doctorId(String surname) throws Exception {
        return doctorDao.getDoctorsBySurname(surname).get(0).getId();
    }

    private long patientId(String surname) throws Exception {
        return patientDao.getPatientsBySurname(surname).get(0).getId();
    }

    private void addPatient(String surname) throws Exception {
        patientDao.insertPatient(new Patient("Ivan", "Ivanovich", surname, "11111111111"));
    }

    private void addPrescription(String description, long patientId, long doctorId, byte priority) throws Exception {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        prescriptionDao.insertMedicalPrescription(
                new MedicalPrescription(description, patientId, doctorId, now, now, priority));
    }

    @Test
    @DisplayName("doctor CRUD round trip")
    void doctorCrud() throws Exception {
        long spec = specializationId("therapist");
        assertEquals(1, doctorDao.insertDoctor(new Doctor("Mikhail", "Sergeevich", "Smirnov", spec)));

        Doctor stored = doctorDao.getAllDoctors().get(0);
        assertEquals("Smirnov", stored.getSurname());
        assertTrue(stored.isPersisted());

        stored.setSurname("Krylov");
        assertEquals(1, doctorDao.updateDoctor(stored));
        assertEquals("Krylov", doctorDao.getAllDoctors().get(0).getSurname());

        assertEquals(1, doctorDao.deleteDoctor(stored.getId()));
        assertTrue(doctorDao.getAllDoctors().isEmpty());
    }

    @Test
    @DisplayName("a doctor pointing at a missing specialization is rejected by the database")
    void doctorRequiresExistingSpecialization() {
        assertThrows(Exception.class, () -> doctorDao.insertDoctor(new Doctor("a", "b", "c", 999)));
    }

    @Test
    @DisplayName("specialization CRUD and name search")
    void specializationCrud() throws Exception {
        assertEquals(2, specializationDao.getAllDoctorSpecializations().size());
        assertEquals(1, specializationDao.getDoctorSpecializationsByName("surge").size());

        DoctorSpecialization therapist = specializationDao.getAllDoctorSpecializations().stream()
                .filter(s -> "therapist".equals(s.getName())).findFirst().orElseThrow(IllegalStateException::new);
        therapist.setName("physiotherapist");
        assertEquals(1, specializationDao.updateDoctorSpecialization(therapist));
        assertEquals(1, specializationDao.getDoctorSpecializationsByName("physio").size());

        assertEquals(1, specializationDao.deleteDoctorSpecialization(therapist.getId()));
        assertEquals(1, specializationDao.getAllDoctorSpecializations().size());
    }

    @Test
    @DisplayName("a specialization in use by a doctor cannot be deleted")
    void specializationInUseIsProtected() throws Exception {
        doctorDao.insertDoctor(new Doctor("a", "b", "Busy", specializationId("therapist")));
        Doctor stored = doctorDao.getDoctorsBySurname("Busy").get(0);
        long spec = stored.getSpecializationId();

        assertThrows(Exception.class, () -> specializationDao.deleteDoctorSpecialization(spec));
    }

    @Test
    @DisplayName("prescription CRUD")
    void prescriptionCrud() throws Exception {
        addPatient("Walker");
        long doctor = doctorId2("therapist");
        long patient = patientId("Walker");

        assertEquals(1, prescriptionDao.insertMedicalPrescription(new MedicalPrescription(
                "Aspirin Cito", patient, doctor,
                new Timestamp(System.currentTimeMillis()), new Timestamp(System.currentTimeMillis()), (byte) 2)));

        List<MedicalPrescription> all = prescriptionDao.getAllMedicalPrescriptions();
        assertEquals(1, all.size());
        MedicalPrescription stored = all.get(0);
        assertEquals("Aspirin Cito", stored.getDescription());
        assertEquals(2, stored.getPriority());

        stored.setDescription("Aspirin");
        assertEquals(1, prescriptionDao.updateMedicalPrescription(stored));
        assertEquals("Aspirin", prescriptionDao.getAllMedicalPrescriptions().get(0).getDescription());

        assertEquals(1, prescriptionDao.deleteMedicalPrescription(stored.getId()));
        assertTrue(prescriptionDao.getAllMedicalPrescriptions().isEmpty());
    }

    private long doctorId2(String specialization) throws Exception {
        doctorDao.insertDoctor(new Doctor("Boris", "Borisovich", "Doktor", specializationId(specialization)));
        return doctorId("Doktor");
    }

    @Test
    @DisplayName("filter by description, patient and priority")
    void filters() throws Exception {
        addPatient("First");
        addPatient("Second");
        long doctor = doctorId2("therapist");
        long first = patientId("First");
        long second = patientId("Second");

        addPrescription("Aspirin", first, doctor, (byte) 3);
        addPrescription("Analgin", second, doctor, (byte) 2);
        addPrescription("Aspirin UPS", second, doctor, (byte) 1);

        assertEquals(3, prescriptionDao.getMedicalPrescriptionsByFilters("", -1, (byte) 0).size());
        assertEquals(2, prescriptionDao.getMedicalPrescriptionsByFilters("aspirin", -1, (byte) 0).size());
        assertEquals(2, prescriptionDao.getMedicalPrescriptionsByFilters("", second, (byte) 0).size());
        assertEquals(1, prescriptionDao.getMedicalPrescriptionsByFilters("", -1, (byte) 2).size());
        assertEquals(1, prescriptionDao.getMedicalPrescriptionsByFilters("aspirin", second, (byte) 1).size());
        assertEquals(0, prescriptionDao.getMedicalPrescriptionsByFilters("analgin", first, (byte) 0).size());
    }

    @Test
    @DisplayName("statistics counts prescriptions per doctor, zero included")
    void statisticsPerDoctor() throws Exception {
        addPatient("Sitter");
        long doc1 = doctorId2("therapist");
        doctorDao.insertDoctor(new Doctor("Anna", "Pavlovna", "Bezrezept", specializationId("surgeon")));
        long doc2 = doctorId("Bezrezept");
        long patient = patientId("Sitter");

        addPrescription("Aspirin", patient, doc1, (byte) 3);
        addPrescription("Analgin", patient, doc1, (byte) 2);

        java.util.Map<Long, Long> byDoctor = new java.util.HashMap<>();
        doctorDao.getAllDoctorsMedicalPrescriptionsNumbers()
                .forEach(n -> byDoctor.put(n.getId(), n.getPrescriptionsNumber()));

        assertEquals(2, doctorDao.getAllDoctorsMedicalPrescriptionsNumbers().size());
        assertEquals(2L, byDoctor.get(doc1));
        assertEquals(0L, byDoctor.get(doc2), "a doctor without prescriptions must be listed with zero");
    }
}
