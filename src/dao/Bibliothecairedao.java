package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.Bibliothecaire;
import util.SingletonConnection;

public class Bibliothecairedao {
    private Connection connection;

    public Bibliothecairedao() throws SQLException {
        this.connection = SingletonConnection.getInstance();
    }

    public Bibliothecaire trouverParUsername(String username, String password) throws SQLException {
        String query = "SELECT p.id, p.username, p.motdepasse, b.poste " +
                       "FROM PERSONNE p INNER JOIN BIBLIOTHECAIRE b ON p.id = b.id " +
                       "WHERE p.username = ? AND p.motdepasse = ?";
        PreparedStatement ps = connection.prepareStatement(query);
        ps.setString(1, username);
        ps.setString(2, password);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Bibliothecaire(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("motdepasse"),
                rs.getString("poste")
            );
        }
        return null;
    }

    public void ajouterBibliothecaire(Bibliothecaire b) throws SQLException {
        String sqlP = "INSERT INTO PERSONNE (username, motdepasse) VALUES (?, ?)";
        String sqlB = "INSERT INTO BIBLIOTHECAIRE (id, poste) VALUES (?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlP, Statement.RETURN_GENERATED_KEYS);
            ps1.setString(1, b.getUsername());
            ps1.setString(2, b.getMotDePasse());
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlB);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, b.getPoste());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void supprimerBibliothecaire(int id) throws SQLException {
        String sql1 = "DELETE FROM BIBLIOTHECAIRE WHERE id = ?";
        String sql2 = "DELETE FROM PERSONNE WHERE id = ?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sql1);
            ps1.setInt(1, id);
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sql2);
            ps2.setInt(1, id);
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifierBibliothecaire(Bibliothecaire b) throws SQLException {
        String sqlP = "UPDATE PERSONNE SET username = ? WHERE id = ?";
        String sqlB = "UPDATE BIBLIOTHECAIRE SET poste = ? WHERE id = ?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlP);
            ps1.setString(1, b.getUsername());
            ps1.setInt(2, b.getId());
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sqlB);
            ps2.setString(1, b.getPoste());
            ps2.setInt(2, b.getId());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<Bibliothecaire> listerBibliothecaires() throws SQLException {
        String query = "SELECT p.id, p.username, p.motdepasse, b.poste " +
                       "FROM PERSONNE p INNER JOIN BIBLIOTHECAIRE b ON p.id = b.id";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<Bibliothecaire> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Bibliothecaire(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("motdepasse"),
                rs.getString("poste")
            ));
        }
        return list;
    }

    public Bibliothecaire trouverParId(int id) throws SQLException {
        String query = "SELECT p.id, p.username, p.motdepasse, b.poste " +
                       "FROM PERSONNE p INNER JOIN BIBLIOTHECAIRE b ON p.id = b.id " +
                       "WHERE p.id = ?";
        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Bibliothecaire(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("motdepasse"),
                rs.getString("poste")
            );
        }
        return null;
    }
}