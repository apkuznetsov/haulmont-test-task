package com.haulmont.testtask.pharmacydb.hsqldb;

import com.haulmont.testtask.dao.HsqldbDao;
import com.haulmont.testtask.pharmacydb.dao.DoctorSpecializationDao;
import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class HsqldbDoctorSpecializationDao extends HsqldbDao implements DoctorSpecializationDao {

    private static final String INSERT = "INSERT INTO doctor_specialization (name) VALUES (?)";
    private static final String UPDATE = "UPDATE doctor_specialization SET name = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM doctor_specialization WHERE id = ?";
    private static final String SELECT_ALL = "SELECT id, name FROM doctor_specialization ORDER BY id";
    private static final String SELECT_BY_NAME =
            "SELECT id, name FROM doctor_specialization WHERE LOWER(name) LIKE LOWER(?) ORDER BY id";

    public HsqldbDoctorSpecializationDao(String dbUrl, String user, String password) {
        super(dbUrl, user, password);
    }

    @Override
    public int insertDoctorSpecialization(DoctorSpecialization doctorSpecialization)
            throws SQLException, ClassNotFoundException {
        return update(INSERT, statement -> statement.setString(1, doctorSpecialization.getName()));
    }

    @Override
    public int updateDoctorSpecialization(DoctorSpecialization doctorSpecialization)
            throws SQLException, ClassNotFoundException {
        return update(UPDATE, statement -> {
            statement.setString(1, doctorSpecialization.getName());
            statement.setLong(2, doctorSpecialization.getId());
        });
    }

    @Override
    public int deleteDoctorSpecialization(long id) throws SQLException, ClassNotFoundException {
        return update(DELETE, statement -> statement.setLong(1, id));
    }

    @Override
    public List<DoctorSpecialization> getAllDoctorSpecializations() throws SQLException, ClassNotFoundException {
        return queryList(SELECT_ALL, HsqldbDoctorSpecializationDao::map, null);
    }

    @Override
    public List<DoctorSpecialization> getDoctorSpecializationsByName(String name)
            throws SQLException, ClassNotFoundException {
        return queryList(SELECT_BY_NAME, HsqldbDoctorSpecializationDao::map,
                statement -> statement.setString(1, "%" + name + "%"));
    }

    private static DoctorSpecialization map(ResultSet resultSet) throws SQLException {
        return new DoctorSpecialization(resultSet.getLong("id"), resultSet.getString("name"));
    }
}
