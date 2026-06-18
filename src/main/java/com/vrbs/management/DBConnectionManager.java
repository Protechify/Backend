package com.vrbs.management;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnectionManager {

    public static Connection getConnection() {
        Properties props = new Properties();
        try {
            InputStream is = DBConnectionManager.class.getClassLoader().getResourceAsStream("database.properties");
            if (is == null) {
                System.out.println("database.properties not found in classpath.");
                return null;
            }
            props.load(is);
            is.close();

            String driver = props.getProperty("db.driver");
            String url = props.getProperty("db.url");
            String user = props.getProperty("db.username");
            String password = props.getProperty("db.password");

            Class.forName(driver);
            return DriverManager.getConnection(url, user, password);

        } catch (IOException e) {
            System.out.println("Error reading database.properties: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver JAR not in classpath: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }
        return null;
    }
}
