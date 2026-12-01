
package main.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection conn = null;

    public static Connection getConnection() {

        try {

            // Create a new connection if connection is missing or closed
            if (conn == null || conn.isClosed()) {

                Class.forName("com.mysql.cj.jdbc.Driver");

                conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/library_db",
                        "root",
                        "YOUR_PASSWORD"
                );

                System.out.println(
                        "Database connected successfully!"
                );
            }

        } catch (ClassNotFoundException | SQLException e) {

            e.printStackTrace();

        }

        return conn;
    }

    public static void main(String[] args) {

        getConnection();

    }
}