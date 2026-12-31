package com.haulmont.testtask.dao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that the delivered DDL script builds a usable schema in memory and that the
 * database-level protections required by the assignment really work.
 */
class SchemaFixtureTest {

    private static final String VALID_PHONE = "12345678901";

    private String url;

    @BeforeEach
    void setUp() {
        url = SchemaFixture.freshDatabase();
    }

    @Test
    @DisplayName("create-tables.sql creates all four tables")
    void createsAllTables() throws Exception {
        try (Connection c = DriverManager.getConnection(url, "SA", ""); Statement s = c.createStatement()) {
            for (String table : new String[]{"patient", "doctor", "doctor_specialization", "medical_prescription"}) {
                try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM " + table)) {
                    assertTrue(r.next(), table + ": no result row");
                    assertEquals(0, r.getInt(1), table + " should start empty");
                }
            }
        }
    }

    @Test
    @DisplayName("Every table has a BIGINT primary key named id")
    void primaryKeysAreLong() throws Exception {
        try (Connection c = DriverManager.getConnection(url, "SA", ""); Statement s = c.createStatement()) {
            for (String table : new String[]{"PATIENT", "DOCTOR", "DOCTOR_SPECIALIZATION", "MEDICAL_PRESCRIPTION"}) {
                try (ResultSet r = s.executeQuery(
                        "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.SYSTEM_PRIMARYKEYS WHERE TABLE_NAME = '" + table + "'")) {
                    assertTrue(r.next(), table + " has no primary key");
                    assertEquals("ID", r.getString(1));
                }
                try (ResultSet r = s.executeQuery(
                        "SELECT TYPE_NAME FROM INFORMATION_SCHEMA.SYSTEM_COLUMNS "
                                + "WHERE TABLE_NAME = '" + table + "' AND COLUMN_NAME = 'ID'")) {
                    assertTrue(r.next(), table + ".id not found");
                    assertEquals("BIGINT", r.getString(1));
                }
            }
        }
    }

    @Test
    @DisplayName("Patient with prescriptions cannot be deleted")
    void patientWithPrescriptionsIsProtected() throws Exception {
        try (Connection c = DriverManager.getConnection(url, "SA", ""); Statement s = c.createStatement()) {
            seedPrescription(s);
            SQLException e = assertThrows(SQLException.class, () -> {
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM patient WHERE id = 1");
                }
            });
            assertReferentialIntegrity(e);
        }
    }

    @Test
    @DisplayName("Doctor with prescriptions cannot be deleted")
    void doctorWithPrescriptionsIsProtected() throws Exception {
        try (Connection c = DriverManager.getConnection(url, "SA", ""); Statement s = c.createStatement()) {
            seedPrescription(s);
            SQLException e = assertThrows(SQLException.class, () -> {
                try (Statement st = c.createStatement()) {
                    st.execute("DELETE FROM doctor WHERE id = 1");
                }
            });
            assertReferentialIntegrity(e);
        }
    }

    @Test
    @DisplayName("Phone trigger accepts 1..11 digits and rejects anything else")
    void phoneTriggerAcceptsDigitsOnly() throws Exception {
        try (Connection c = DriverManager.getConnection(url, "SA", ""); Statement s = c.createStatement()) {
            s.execute("INSERT INTO patient (forename, patronymic, surname, phone) VALUES ('a', 'b', 'ok', '" + VALID_PHONE + "')");
            s.execute("INSERT INTO patient (forename, patronymic, surname, phone) VALUES ('a', 'b', 'short', '123')");

            for (String bad : new String[]{"abc12345678", "abcdefghijk", "+71234567890", "123456789012"}) {
                SQLException e = assertThrows(SQLException.class, () -> {
                    try (Statement st = c.createStatement()) {
                        st.execute("INSERT INTO patient (forename, patronymic, surname, phone) "
                                + "VALUES ('a', 'b', '" + bad + "', '" + bad + "')");
                    }
                }, "phone should be rejected: " + bad);
                assertEquals("wrong phone number", e.getMessage().trim());
            }

            try (ResultSet r = s.executeQuery("SELECT COUNT(*) FROM patient")) {
                r.next();
                assertEquals(2, r.getInt(1));
            }
        }
    }

    /**
     * Deletion of a referenced row is blocked. The foreign key fires first (SQL state 23504),
     * so the "deleting_patient"/"deleting_doctor" triggers are the second line of defence —
     * both are required by the assignment, the observable behaviour is the FK violation.
     */
    private static void assertReferentialIntegrity(SQLException e) {
        assertTrue(e.getSQLState().startsWith("23"), "unexpected SQL state: " + e.getSQLState());
        assertTrue(e.getMessage().contains("integrity constraint violation"), e.getMessage());
    }

    /** One specialization, one doctor, one patient and one prescription linking them. */
    private static void seedPrescription(Statement s) throws SQLException {
        s.execute("INSERT INTO doctor_specialization (id, name) VALUES (1, 'therapist')");
        s.execute("INSERT INTO doctor (id, forename, patronymic, surname, specialization_id) VALUES (1, 'a', 'b', 'c', 1)");
        s.execute("INSERT INTO patient (id, forename, patronymic, surname, phone) VALUES (1, 'p', 'p', 'p', '" + VALID_PHONE + "')");
        s.execute("INSERT INTO medical_prescription (id, description, patient_id, doctor_id, validity_date, priority) "
                + "VALUES (1, 'd', 1, 1, CURRENT_TIMESTAMP, 2)");
    }
}
