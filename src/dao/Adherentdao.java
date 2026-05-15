package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.Adherent;
import util.SingletonConnection;

public class Adherentdao {
    private static Connection connection;

    public Adherentdao() throws SQLException {
        connection = SingletonConnection.getInstance();
    }
    private static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = SingletonConnection.getInstance();
        }
        return connection;
    }

    public Adherent trouverParUsername(String username, String password) throws SQLException {
        String query = "SELECT p.id, p.username, p.motdepasse, a.age, a.statut " +
                       "FROM PERSONNE p INNER JOIN ADHERENT a ON p.id = a.id " +
                       "WHERE p.username = ? AND p.motdepasse = ?";
        PreparedStatement ps = getConnection().prepareStatement(query);
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Adherent(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("motdepasse"),
                rs.getInt("age"),
                rs.getString("statut")
            );
        }
        return null;
    }

    public void ajouterAdherent(Adherent a) throws SQLException {
        String queryPersonne = "INSERT INTO PERSONNE (username, motdepasse) VALUES (?, ?)";
        String queryAdherent = "INSERT INTO ADHERENT (id, age, statut) VALUES (?, ?, ?)";
        try {
            getConnection().setAutoCommit(false);
            PreparedStatement ps1 = getConnection().prepareStatement(queryPersonne, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, a.getUsername());
            ps1.setString(2, a.getMotDePasse());
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                int generatedId = rs.getInt(1);
                PreparedStatement ps2 = getConnection().prepareStatement(queryAdherent);
                ps2.setInt(1, generatedId);
                ps2.setInt(2, a.getAge());
                ps2.setString(3, a.getStatut());
                ps2.executeUpdate();
            }
            getConnection().commit();
        } catch (SQLException e) {
            getConnection().rollback();
            throw e;
        } finally {
            getConnection().setAutoCommit(true);
        }
    }

    public void supprimerAdherent(int id) throws SQLException {
        String query1 = "DELETE FROM ADHERENT WHERE id = ?";
        String query2 = "DELETE FROM PERSONNE WHERE id = ?";
        try {
            getConnection().setAutoCommit(false);
            PreparedStatement ps1 = getConnection().prepareStatement(query1);
            ps1.setInt(1, id);
            ps1.executeUpdate();
            PreparedStatement ps2 = getConnection().prepareStatement(query2);
            ps2.setInt(1, id);
            ps2.executeUpdate();
            getConnection().commit();
        } catch (SQLException e) {
            getConnection().rollback();
            throw e;
        } finally {
            getConnection().setAutoCommit(true);
        }
    }

    public void modifierAdherent(Adherent a) throws SQLException {
        String queryPers = "UPDATE PERSONNE SET username = ? WHERE id = ?";
        String queryAdh  = "UPDATE ADHERENT SET age = ?, statut = ? WHERE id = ?";
        try {
            getConnection().setAutoCommit(false);
            PreparedStatement ps1 = getConnection().prepareStatement(queryPers);
            ps1.setString(1, a.getUsername());
            ps1.setInt(2, a.getId());
            ps1.executeUpdate();
            PreparedStatement ps2 = getConnection().prepareStatement(queryAdh);
            ps2.setInt(1, a.getAge());
            ps2.setString(2, a.getStatut());
            ps2.setInt(3, a.getId());
            ps2.executeUpdate();
            getConnection().commit();
        } catch (SQLException e) {
            getConnection().rollback();
            throw e;
        } finally {
            getConnection().setAutoCommit(true);
        }
    }

    public static List<Adherent> listerAdherents() throws SQLException {
        String query = "SELECT p.id, p.username, p.motdepasse, a.age, a.statut " +
                       "FROM PERSONNE p INNER JOIN ADHERENT a ON p.id = a.id";
        Statement statement = getConnection().createStatement();
        ResultSet resultSet = statement.executeQuery(query);
        List<Adherent> adherents = new ArrayList<>();
        while (resultSet.next()) {
            adherents.add(new Adherent(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("motdepasse"),
                resultSet.getInt("age"),
                resultSet.getString("statut")
            ));
        }
        return adherents;
    }

    public Adherent trouverParId(int id) throws SQLException {
        String query = "SELECT p.id, p.username, p.motdepasse, a.age, a.statut " +
                       "FROM PERSONNE p INNER JOIN ADHERENT a ON p.id = a.id WHERE p.id = ?";
        PreparedStatement ps = getConnection().prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Adherent(
                id,
                rs.getString("username"),
                rs.getString("motdepasse"),
                rs.getInt("age"),
                rs.getString("statut")
            );
        }
        return null;
    }

    public static List<Adherent> filtrerAdherents(List<Adherent> allAdherents, String recherche) {
        if (recherche == null || recherche.trim().isEmpty()) return allAdherents;
        List<Adherent> filtered = new ArrayList<>();
        for (Adherent a : allAdherents) {
            if (a.getUsername().toLowerCase().contains(recherche.toLowerCase())
                    || String.valueOf(a.getAge()).contains(recherche)
                    || a.getStatut().toLowerCase().contains(recherche.toLowerCase())) {
                filtered.add(a);
            }
        }
        return filtered;
    }
}