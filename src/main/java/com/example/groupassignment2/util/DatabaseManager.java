package com.example.groupassignment2.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private static final String JDBC_URL = "jdbc:postgresql://dpg-d7nmmlrbc2fs738tgh50-a.oregon-postgres.render.com:5432/kholekhotha?sslmode=require";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "GCMdVF9shwoCh5QeeJptG1cXQ13Iuhs3";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USERNAME, PASSWORD);
    }
}
