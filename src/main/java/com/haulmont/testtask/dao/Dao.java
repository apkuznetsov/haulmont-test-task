package com.haulmont.testtask.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for JDBC DAOs: keeps one lazily opened connection and runs every statement
 * through {@link PreparedStatement}, so values coming from the UI are never concatenated
 * into SQL.
 */
public abstract class Dao implements AutoCloseable {

    /** Maps the current row of a result set to a domain object. */
    protected interface RowMapper<T> {
        T map(ResultSet resultSet) throws SQLException;
    }

    /** Binds parameters to a prepared statement. */
    protected interface ParameterBinder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    protected final String jdbcDriver;
    protected final String dbUrl;
    protected final String user;
    protected final String password;

    private Connection connection;

    protected Dao(String jdbcDriver, String dbUrl, String user, String password) {
        this.jdbcDriver = jdbcDriver;
        this.dbUrl = dbUrl;
        this.user = user;
        this.password = password;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    /** Opens the connection on first use and reuses it afterwards. */
    protected Connection connection() throws SQLException, ClassNotFoundException {
        if (connection == null || connection.isClosed()) {
            Class.forName(jdbcDriver);
            connection = DriverManager.getConnection(dbUrl, user, password);
        }
        return connection;
    }

    @Override
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
                // nothing useful to do while closing a resource on shutdown
            }
            connection = null;
        }
    }

    /** Runs a query and collects all rows. */
    protected <T> List<T> queryList(String sql, RowMapper<T> mapper, ParameterBinder binder)
            throws SQLException, ClassNotFoundException {
        List<T> result = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(statement);
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    result.add(mapper.map(resultSet));
                }
            }
        }
        return result;
    }

    /** Runs a query and returns the first row, or {@code null} when there is none. */
    protected <T> T queryOne(String sql, RowMapper<T> mapper, ParameterBinder binder)
            throws SQLException, ClassNotFoundException {
        List<T> rows = queryList(sql, mapper, binder);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** Runs an insert, update or delete and returns the number of affected rows. */
    protected int update(String sql, ParameterBinder binder) throws SQLException, ClassNotFoundException {
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            if (binder != null) {
                binder.bind(statement);
            }
            return statement.executeUpdate();
        }
    }
}
