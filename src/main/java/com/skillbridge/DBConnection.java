package com.skillbridge;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Backward-compatible facade delegating to com.skillbridge.util.DBConnection.
 */
public class DBConnection {

    public static Connection getConnection() throws SQLException {
        return com.skillbridge.util.DBConnection.getConnection();
    }

    public static void close(Connection conn, java.sql.Statement stmt, java.sql.ResultSet rs) {
        com.skillbridge.util.DBConnection.close(conn, stmt, rs);
    }
}
