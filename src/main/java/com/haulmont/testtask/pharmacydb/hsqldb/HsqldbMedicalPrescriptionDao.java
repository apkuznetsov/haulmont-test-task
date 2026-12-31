package com.haulmont.testtask.pharmacydb.hsqldb;

import com.haulmont.testtask.dao.HsqldbDao;
import com.haulmont.testtask.pharmacydb.dao.MedicalPrescriptionDao;
import com.haulmont.testtask.pharmacydb.dto.MedicalPrescription;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HsqldbMedicalPrescriptionDao extends HsqldbDao implements MedicalPrescriptionDao {

    private static final String COLUMNS =
            "id, description, patient_id, doctor_id, creation_date, validity_date, priority";
    private static final String INSERT =
            "INSERT INTO medical_prescription (description, patient_id, doctor_id, creation_date, validity_date, priority) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String UPDATE =
            "UPDATE medical_prescription SET description = ?, patient_id = ?, doctor_id = ?, "
                    + "creation_date = ?, validity_date = ?, priority = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM medical_prescription WHERE id = ?";
    private static final String SELECT_ALL = "SELECT " + COLUMNS + " FROM medical_prescription ORDER BY id";

    public HsqldbMedicalPrescriptionDao(String dbUrl, String user, String password) {
        super(dbUrl, user, password);
    }

    @Override
    public int insertMedicalPrescription(MedicalPrescription medicalPrescription)
            throws SQLException, ClassNotFoundException {
        return update(INSERT, statement -> {
            bindFields(statement, medicalPrescription);
        });
    }

    @Override
    public int updateMedicalPrescription(MedicalPrescription medicalPrescription)
            throws SQLException, ClassNotFoundException {
        return update(UPDATE, statement -> {
            bindFields(statement, medicalPrescription);
            statement.setLong(7, medicalPrescription.getId());
        });
    }

    @Override
    public int deleteMedicalPrescription(long id) throws SQLException, ClassNotFoundException {
        return update(DELETE, statement -> statement.setLong(1, id));
    }

    @Override
    public List<MedicalPrescription> getAllMedicalPrescriptions() throws SQLException, ClassNotFoundException {
        return queryList(SELECT_ALL, HsqldbMedicalPrescriptionDao::map, null);
    }

    @Override
    public List<MedicalPrescription> getMedicalPrescriptionsByFilters(String description, long patientId, byte priority)
            throws SQLException, ClassNotFoundException {
        StringBuilder sql = new StringBuilder("SELECT ").append(COLUMNS).append(" FROM medical_prescription WHERE 1 = 1");
        List<Object> parameters = new ArrayList<>();

        if (description != null && !description.isEmpty()) {
            sql.append(" AND LOWER(description) LIKE LOWER(?)");
            parameters.add("%" + description + "%");
        }
        if (patientId > -1) {
            sql.append(" AND patient_id = ?");
            parameters.add(patientId);
        }
        if (priority > 0) {
            sql.append(" AND priority = ?");
            parameters.add(priority);
        }
        sql.append(" ORDER BY id");

        return queryList(sql.toString(), HsqldbMedicalPrescriptionDao::map, statement -> {
            for (int i = 0; i < parameters.size(); i++) {
                Object value = parameters.get(i);
                if (value instanceof Long) {
                    statement.setLong(i + 1, (Long) value);
                } else if (value instanceof Byte) {
                    statement.setByte(i + 1, (Byte) value);
                } else {
                    statement.setString(i + 1, (String) value);
                }
            }
        });
    }

    private static void bindFields(java.sql.PreparedStatement statement, MedicalPrescription prescription)
            throws SQLException {
        statement.setString(1, prescription.getDescription());
        statement.setLong(2, prescription.getPatientId());
        statement.setLong(3, prescription.getDoctorId());
        statement.setTimestamp(4, prescription.getCreationDate());
        statement.setTimestamp(5, prescription.getValidityDate());
        statement.setByte(6, prescription.getPriority());
    }

    private static MedicalPrescription map(ResultSet resultSet) throws SQLException {
        return new MedicalPrescription(
                resultSet.getLong("id"),
                resultSet.getString("description"),
                resultSet.getLong("patient_id"),
                resultSet.getLong("doctor_id"),
                resultSet.getTimestamp("creation_date"),
                resultSet.getTimestamp("validity_date"),
                resultSet.getByte("priority"));
    }
}
