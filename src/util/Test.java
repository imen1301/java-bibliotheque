package util;

import java.sql.Connection;
import java.sql.SQLException;

public class Test {
    public static void main(String[] args) {
        try {
            Connection con = SingletonConnection.getInstance();
            if (con != null) {
                System.out.println("Connexion réussie !");
            } else {
                System.out.println("Echec de la connexion.");
            }
        } catch (SQLException e) {
            System.out.println("Erreur SQL : " + e.getMessage());
            e.printStackTrace();
        }
    }
}