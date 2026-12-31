package com.haulmont.testtask.pharmacydb.hsqldb;

import com.haulmont.testtask.dao.HsqldbDao;
import com.haulmont.testtask.pharmacydb.dao.PatientDao;
import com.haulmont.testtask.pharmacydb.dto.Patient;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class HsqldbPatientDao extends HsqldbDao implements PatientDao {

    private static final String COLUMNS = "id, forename, patronymic, surname, phone";
    private static final String INSERT =
            "INSERT INTO patient (forename, patronymic, surname, phone) VALUES (?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE patient SET forename = ?, patronymic = ?, surname = ?, phone = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM patient WHERE id = ?";
    private static final String SELECT_ALL = "SELECT " + COLUMNS + " FROM patient ORDER BY id";
    private static final String SELECT_BY_SURNAME =
            "SELECT " + COLUMNS + " FROM patient WHERE LOWER(surname) LIKE LOWER(?) ORDER BY id";

    public HsqldbPatientDao(String dbUrl, String user, String password) {
        super(dbUrl, user, password);
    }

    @Override
    public int insertPatient(Patient patient) throws SQLException, ClassNotFoundException {
        return update(INSERT, statement -> bindPersonalData(statement, patient));
    }

    @Override
    public int updatePatient(Patient patient) throws SQLException, ClassNotFoundException {
        return update(UPDATE, statement -> {
            bindPersonalData(statement, patient);
            statement.setLong(5, patient.getId());
        });
    }

    @Override
    public int deletePatient(long id) throws SQLException, ClassNotFoundException {
        return update(DELETE, statement -> statement.setLong(1, id));
    }

    @Override
    public List<Patient> getAllPatients() throws SQLException, ClassNotFoundException {
        return queryList(SELECT_ALL, HsqldbPatientDao::map, null);
    }

    @Override
    public List<Patient> getPatientsBySurname(String surname) throws SQLException, ClassNotFoundException {
        return queryList(SELECT_BY_SURNAME, HsqldbPatientDao::map,
                statement -> statement.setString(1, "%" + surname + "%"));
    }

    private static void bindPersonalData(PreparedStatement statement, Patient patient) throws SQLException {
        statement.setString(1, patient.getForename());
        statement.setString(2, patient.getPatronymic());
        statement.setString(3, patient.getSurname());
        statement.setString(4, patient.getPhone());
    }

    private static Patient map(ResultSet resultSet) throws SQLException {
        return new Patient(
                resultSet.getLong("id"),
                resultSet.getString("forename"),
                resultSet.getString("patronymic"),
                resultSet.getString("surname"),
                resultSet.getString("phone").trim());
    }
}
