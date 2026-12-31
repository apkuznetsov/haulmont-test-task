package com.haulmont.testtask.pharmacydb.hsqldb;

import com.haulmont.testtask.dao.HsqldbDao;
import com.haulmont.testtask.pharmacydb.dao.DoctorDao;
import com.haulmont.testtask.pharmacydb.dto.Doctor;
import com.haulmont.testtask.pharmacydb.dto.DoctorMedicalPrescriptionsNumber;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class HsqldbDoctorDao extends HsqldbDao implements DoctorDao {

    private static final String COLUMNS = "id, forename, patronymic, surname, specialization_id";
    private static final String INSERT =
            "INSERT INTO doctor (forename, patronymic, surname, specialization_id) VALUES (?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE doctor SET forename = ?, patronymic = ?, surname = ?, specialization_id = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM doctor WHERE id = ?";
    private static final String SELECT_ALL = "SELECT " + COLUMNS + " FROM doctor ORDER BY id";
    private static final String SELECT_BY_SURNAME =
            "SELECT " + COLUMNS + " FROM doctor WHERE LOWER(surname) LIKE LOWER(?) ORDER BY id";
    private static final String SELECT_STATISTICS =
            "SELECT d.id, d.forename, d.patronymic, d.surname, COUNT(mp.id) AS prescriptions_number "
                    + "FROM doctor d LEFT JOIN medical_prescription mp ON mp.doctor_id = d.id "
                    + "GROUP BY d.id, d.forename, d.patronymic, d.surname "
                    + "ORDER BY d.surname, d.forename, d.id";

    public HsqldbDoctorDao(String dbUrl, String user, String password) {
        super(dbUrl, user, password);
    }

    @Override
    public int insertDoctor(Doctor doctor) throws SQLException, ClassNotFoundException {
        return update(INSERT, statement -> bindPersonalData(statement, doctor));
    }

    @Override
    public int updateDoctor(Doctor doctor) throws SQLException, ClassNotFoundException {
        return update(UPDATE, statement -> {
            bindPersonalData(statement, doctor);
            statement.setLong(5, doctor.getId());
        });
    }

    @Override
    public int deleteDoctor(long id) throws SQLException, ClassNotFoundException {
        return update(DELETE, statement -> statement.setLong(1, id));
    }

    @Override
    public List<Doctor> getAllDoctors() throws SQLException, ClassNotFoundException {
        return queryList(SELECT_ALL, HsqldbDoctorDao::map, null);
    }

    @Override
    public List<Doctor> getDoctorsBySurname(String surname) throws SQLException, ClassNotFoundException {
        return queryList(SELECT_BY_SURNAME, HsqldbDoctorDao::map,
                statement -> statement.setString(1, "%" + surname + "%"));
    }

    @Override
    public List<DoctorMedicalPrescriptionsNumber> getAllDoctorsMedicalPrescriptionsNumbers()
            throws SQLException, ClassNotFoundException {
        return queryList(SELECT_STATISTICS, resultSet -> new DoctorMedicalPrescriptionsNumber(
                resultSet.getLong("id"),
                resultSet.getString("forename"),
                resultSet.getString("patronymic"),
                resultSet.getString("surname"),
                resultSet.getLong("prescriptions_number")), null);
    }

    private static void bindPersonalData(java.sql.PreparedStatement statement, Doctor doctor) throws SQLException {
        statement.setString(1, doctor.getForename());
        statement.setString(2, doctor.getPatronymic());
        statement.setString(3, doctor.getSurname());
        statement.setLong(4, doctor.getSpecializationId());
    }

    private static Doctor map(ResultSet resultSet) throws SQLException {
        return new Doctor(
                resultSet.getLong("id"),
                resultSet.getString("forename"),
                resultSet.getString("patronymic"),
                resultSet.getString("surname"),
                resultSet.getLong("specialization_id"));
    }
}
