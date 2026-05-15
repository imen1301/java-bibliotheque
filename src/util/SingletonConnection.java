package util;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class SingletonConnection {
    private Properties props = new Properties();
    private static String user;
    private static String password;
    private static String url;

    private static Connection connect;

    private SingletonConnection() {
        try {
            props.load(getClass().getClassLoader().getResourceAsStream("configure.properties"));
            url      = props.getProperty("jdbc.url");
            user     = props.getProperty("jdbc.user");
            password = props.getProperty("jdbc.password");
            connect  = DriverManager.getConnection(url, user, password);
            System.out.println("Connexion établie.");
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Connection getInstance() throws SQLException {
        if (connect == null || connect.isClosed()) {
            new SingletonConnection();
        }
        return connect;
    }
}