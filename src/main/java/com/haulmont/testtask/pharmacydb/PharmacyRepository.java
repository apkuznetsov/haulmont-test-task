package com.haulmont.testtask.pharmacydb;

import com.haulmont.testtask.pharmacydb.dao.PharmacyDbDao;
import com.haulmont.testtask.pharmacydb.hsqldb.HsqldbPharmacyDbDao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Single access point to the data layer: builds the DAO facade once and shuts the in-process
 * database down when the web application stops.
 *
 * <p>The JDBC URL comes from the {@code haulmont.db.url} system property so that tests and the
 * "clean room" run can point the application at another database; the default keeps the file
 * database delivered with the project.
 */
public final class PharmacyRepository {

    public static final String DB_URL_PROPERTY = "haulmont.db.url";
    public static final String DEFAULT_DB_URL = "jdbc:hsqldb:file:testdb";

    private static final String DRIVER = "org.hsqldb.jdbc.JDBCDriver";
    private static final String USER = "SA";
    private static final String PASSWORD = "";

    private static PharmacyRepository instance;

    private final String dbUrl;
    private final PharmacyDbDao dao;

    private PharmacyRepository(String dbUrl) {
        this.dbUrl = dbUrl;
        this.dao = new HsqldbPharmacyDbDao(dbUrl, USER, PASSWORD);
    }

    public static synchronized PharmacyRepository getInstance() {
        if (instance == null) {
            instance = new PharmacyRepository(System.getProperty(DB_URL_PROPERTY, DEFAULT_DB_URL));
        }
        return instance;
    }

    /** Replaces the singleton; used by tests. */
    public static synchronized void setInstance(PharmacyRepository repository) {
        instance = repository;
    }

    public PharmacyDbDao getDao() {
        return dao;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    /**
     * Closes the HSQLDB engine so that the file database is flushed and the lock file removed.
     * A fresh connection is used on purpose: {@code SHUTDOWN} must not depend on a DAO state.
     */
    public void shutdown() {
        if (dao instanceof HsqldbPharmacyDbDao) {
            ((HsqldbPharmacyDbDao) dao).close();
        }
        try {
            Class.forName(DRIVER);
            try (Connection connection = DriverManager.getConnection(dbUrl, USER, PASSWORD);
                 Statement statement = connection.createStatement()) {
                statement.execute("SHUTDOWN");
            }
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("HSQLDB shutdown failed: " + e.getMessage());
        }
    }
}
