package com.haulmont.testtask.pharmacydb.dao;

import com.haulmont.testtask.pharmacydb.dto.DoctorSpecialization;

import java.sql.SQLException;
import java.util.List;

public interface DoctorSpecializationDao {
    String ID = "id";
    String NAME = "name";



    int insertDoctorSpecialization(DoctorSpecialization doctorSpecialization) throws SQLException, ClassNotFoundException;

    int updateDoctorSpecialization(DoctorSpecialization doctorSpecialization) throws SQLException, ClassNotFoundException;

    int deleteDoctorSpecialization(long id) throws SQLException, ClassNotFoundException;

    List<DoctorSpecialization> getAllDoctorSpecializations() throws SQLException, ClassNotFoundException;

    List<DoctorSpecialization> getDoctorSpecializationsByName(String name) throws SQLException, ClassNotFoundException;
}
