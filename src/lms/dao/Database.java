package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String DEFAULT_URL = "jdbc:sqlite:lms.db";

    public static String getUrl() {
        return System.getProperty("lms.db.url", DEFAULT_URL);
    }

    public static Connection getConnection() {
        String url = getUrl();
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(url);
            if (url.startsWith("jdbc:sqlite:")) {
                try (Statement st = conn.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }
            return conn;
        } catch (ClassNotFoundException | SQLException e) {
            throw new DataAccessException("Could not connect to database: " + url, e);
        }
    }

    public static void init() {
        String createItems = """
                CREATE TABLE IF NOT EXISTS items (
                    id VARCHAR(20) PRIMARY KEY,
                    type VARCHAR(10) NOT NULL,
                    title VARCHAR(200) NOT NULL,
                    detail VARCHAR(200) NOT NULL
                )
                """;

        String createMembers = """
                CREATE TABLE IF NOT EXISTS members (
                    id VARCHAR(20) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    type VARCHAR(10) NOT NULL
                )
                """;

        String createLoans = """
                CREATE TABLE IF NOT EXISTS loans (
                    item_id VARCHAR(20) NOT NULL,
                    borrowed_at VARCHAR(30) NOT NULL,
                    member_id VARCHAR(20) NOT NULL,
                    returned_at VARCHAR(30),
                    PRIMARY KEY (item_id, borrowed_at),
                    FOREIGN KEY (item_id) REFERENCES items(id),
                    FOREIGN KEY (member_id) REFERENCES members(id)
                )
                """;

        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.execute(createItems);
            st.execute(createMembers);
            st.execute(createLoans);
        } catch (SQLException e) {
            throw new DataAccessException("Could not initialize database tables", e);
        }
    }
}