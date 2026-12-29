package com.trebol.travelstats.services;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

// Builds a SQL script with the data of the application, to be restored in MySQL.
// The structure is not included: Liquibase creates it when the application starts.
@Service
public class DatabaseExportService {

    // Parents before children. New tables must be added here
    private static final List<String> TABLES =
            List.of("role", "user", "country", "carrier", "airport", "flight", "place");

    private final JdbcTemplate jdbcTemplate;

    public DatabaseExportService(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // A single transaction, so all tables are read at the same point in time
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public String export() {
        final var script = new StringBuilder("SET NAMES utf8mb4;\nSET FOREIGN_KEY_CHECKS = 0;\nSTART TRANSACTION;\n");
        TABLES.reversed().forEach(table -> script.append("DELETE FROM ").append(table).append(";\n"));
        TABLES.forEach(table -> appendRows(script, table));
        return script.append("COMMIT;\nSET FOREIGN_KEY_CHECKS = 1;\n").toString();
    }

    private void appendRows(final StringBuilder script, final String table) {
        final var columns = jdbcTemplate.query("SELECT * FROM " + table + " WHERE 1 = 0",
                (ResultSet resultSet) -> columnsOf(resultSet.getMetaData()));
        final var names = String.join(", ", columns.stream().map(Column::name).toList());
        final var select = String.join(", ", columns.stream().map(Column::expression).toList());

        final RowCallbackHandler appendRow = resultSet -> {
            final var values = new ArrayList<String>();
            for (int i = 1; i <= columns.size(); i++) {
                values.add(toLiteral(resultSet, i));
            }
            script.append("INSERT INTO ").append(table).append(" (").append(names).append(") VALUES (")
                  .append(String.join(", ", values)).append(");\n");
        };
        jdbcTemplate.query("SELECT " + select + " FROM " + table + " ORDER BY id", appendRow);
    }

    private static List<Column> columnsOf(final ResultSetMetaData metaData) throws SQLException {
        final var columns = new ArrayList<Column>();
        for (int i = 1; i <= metaData.getColumnCount(); i++) {
            final var name = metaData.getColumnName(i);
            final var type = metaData.getColumnType(i);
            // MySQL rounds FLOAT values when reading them; adding 0E0 keeps all the decimals
            final var isFloat = type == Types.REAL || type == Types.FLOAT;
            columns.add(new Column(name, isFloat ? name + " + 0E0" : name));
        }
        return columns;
    }

    private static String toLiteral(final ResultSet resultSet, final int index) throws SQLException {
        final var value = resultSet.getObject(index);
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        return "'" + resultSet.getString(index).replace("\\", "\\\\").replace("'", "''") + "'";
    }

    private record Column(String name, String expression) {
    }
}
