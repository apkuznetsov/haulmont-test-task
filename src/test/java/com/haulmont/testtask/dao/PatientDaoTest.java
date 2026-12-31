package com.haulmont.testtask.dao;

import com.haulmont.testtask.pharmacydb.dao.PatientDao;
import com.haulmont.testtask.pharmacydb.dto.Patient;
import com.haulmont.testtask.pharmacydb.hsqldb.HsqldbPatientDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatientDaoTest {

    private String url;
    private PatientDao dao;

    @BeforeEach
    void setUp() {
        url = SchemaFixture.freshDatabase();
        dao = new HsqldbPatientDao(url, "SA", "");
    }

    @Test
    @DisplayName("insert and read back a patient")
    void insertAndRead() throws Exception {
        assertEquals(1, dao.insertPatient(new Patient("Pavel", "Ipatievich", "Kamkin", "8680602898")));

        List<Patient> all = dao.getAllPatients();
        assertEquals(1, all.size());
        Patient p = all.get(0);
        assertEquals("Pavel", p.getForename());
        assertEquals("Kamkin", p.getSurname());
        assertEquals("8680602898", p.getPhone().trim());
        assertTrue(p.isPersisted());
    }

    @Test
    @DisplayName("update changes the stored row")
    void update() throws Exception {
        dao.insertPatient(new Patient("Pavel", "Ipatievich", "Kamkin", "8680602898"));
        Patient stored = dao.getAllPatients().get(0);

        stored.setSurname("Sukhov");
        assertEquals(1, dao.updatePatient(stored));
        assertEquals("Sukhov", dao.getAllPatients().get(0).getSurname());
    }

    @Test
    @DisplayName("delete removes the row")
    void delete() throws Exception {
        dao.insertPatient(new Patient("Pavel", "Ipatievich", "Kamkin", "8680602898"));
        Patient stored = dao.getAllPatients().get(0);

        assertEquals(1, dao.deletePatient(stored.getId()));
        assertTrue(dao.getAllPatients().isEmpty());
    }

    @Test
    @DisplayName("surname search is case-insensitive substring")
    void searchBySurname() throws Exception {
        dao.insertPatient(new Patient("A", "B", "Ugolnikov", "11111111111"));
        dao.insertPatient(new Patient("A", "B", "Martsenko", "22222222222"));

        assertEquals(1, dao.getPatientsBySurname("oln").size());
        assertEquals(2, dao.getPatientsBySurname("N").size(), "search must be case-insensitive");
        assertTrue(dao.getPatientsBySurname("zzz").isEmpty());
    }

    @Test
    @DisplayName("an apostrophe in a name is stored verbatim")
    void apostropheIsStoredVerbatim() throws Exception {
        assertEquals(1, dao.insertPatient(new Patient("O'", "B", "O'Brien", "33333333333")));

        List<Patient> stored = dao.getPatientsBySurname("Brien");
        assertEquals(1, stored.size());
        assertEquals("O'Brien", stored.get(0).getSurname());
    }

    @Test
    @DisplayName("input cannot carry a second statement")
    void secondStatementIsNotExecuted() throws Exception {
        dao.insertPatient(new Patient("Ivan", "Ivanovich", "Ivanov", "44444444444"));

        // surname is a free-text column: the phone column is guarded by a trigger, so a payload
        // there would be rejected for a different reason and prove nothing.
        String evil = "a'); UPDATE patient SET surname='HACKED'; --";
        assertTrue(evil.length() <= 50, "payload must fit VARCHAR(50): " + evil.length());
        assertEquals(1, dao.insertPatient(new Patient("Pet", "Petrovich", evil, "55555555555")));

        List<Patient> patients = dao.getAllPatients();
        assertEquals(2, patients.size());
        assertFalse(patients.stream().anyMatch(p -> "HACKED".equals(p.getSurname())),
                "the injected UPDATE must not run");
        assertTrue(patients.stream().anyMatch(p -> p.getSurname().startsWith("a'); UPDATE")),
                "the payload must be stored as data");
    }

    @Test
    @DisplayName("a patient with prescriptions cannot be deleted")
    void deleteProtectedByDatabase() throws Exception {
        try (Connection c = DriverManager.getConnection(url, "SA", "")) {
            c.createStatement().execute("INSERT INTO doctor_specialization (id, name) VALUES (1, 'therapist')");
            c.createStatement().execute("INSERT INTO doctor (id, forename, patronymic, surname, specialization_id) "
                    + "VALUES (1, 'a', 'b', 'c', 1)");
        }
        dao.insertPatient(new Patient("P", "P", "Locked", "66666666666"));
        long patientId = dao.getAllPatients().get(0).getId();
        try (Connection c = DriverManager.getConnection(url, "SA", "")) {
            c.createStatement().execute("INSERT INTO medical_prescription (id, description, patient_id, doctor_id, "
                    + "validity_date, priority) VALUES (1, 'd', " + patientId + ", 1, CURRENT_TIMESTAMP, 2)");
        }

        assertThrows(java.sql.SQLException.class, () -> dao.deletePatient(patientId));
    }
}
