package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.LivreFiction;
import util.SingletonConnection;

public class LivreFictiondao extends Documentdao {

    public LivreFictiondao() throws SQLException {
        connection = SingletonConnection.getInstance();
    }

    public void ajouter(LivreFiction lf) throws SQLException {
        String sqlDoc = "INSERT INTO DOCUMENT (titre, stock, annepub, motcle, nbdepage) VALUES (?, ?, ?, ?, ?)";
        String sqlFic = "INSERT INTO LIVREFICTION (ISBN, genre, auteur) VALUES (?, ?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc, Statement.RETURN_GENERATED_KEYS);
            setBaseDocumentProps(ps1, lf);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlFic);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, lf.getGenre());
                ps2.setString(3, lf.getAuteur());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifier(LivreFiction lf) throws SQLException {
        String sqlDoc = "UPDATE DOCUMENT SET titre=?, stock=?, annepub=?, motcle=?, nbdepage=? WHERE ISBN=?";
        String sqlFic = "UPDATE LIVREFICTION SET genre=?, auteur=? WHERE ISBN=?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc);
            ps1.setString(1, lf.getTitre());
            ps1.setInt(2, lf.getStock());
            ps1.setInt(3, lf.getAnnepub());
            ps1.setString(4, lf.getMotCle());
            ps1.setInt(5, lf.getNbdepage());
            ps1.setInt(6, lf.getISBN());
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sqlFic);
            ps2.setString(1, lf.getGenre());
            ps2.setString(2, lf.getAuteur());
            ps2.setInt(3, lf.getISBN());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<LivreFiction> lister() throws SQLException {
        String query = "SELECT d.*, f.genre, f.auteur FROM DOCUMENT d JOIN LIVREFICTION f ON d.ISBN = f.ISBN";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<LivreFiction> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new LivreFiction(
                rs.getInt("ISBN"), rs.getString("titre"), rs.getInt("stock"),
                rs.getInt("annepub"), rs.getString("motcle"), rs.getInt("nbdepage"),
                rs.getString("genre"), rs.getString("auteur")
            ));
        }
        return list;
    }
}