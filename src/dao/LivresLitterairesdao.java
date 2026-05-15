package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.LivresLitteraires;
import util.SingletonConnection;

public class LivresLitterairesdao extends Documentdao {

    public LivresLitterairesdao() throws SQLException {
        connection = SingletonConnection.getInstance();
    }

    public void ajouter(LivresLitteraires ll) throws SQLException {
        String sqlDoc = "INSERT INTO DOCUMENT (titre, stock, annepub, motcle, nbdepage) VALUES (?, ?, ?, ?, ?)";
        String sqlLit = "INSERT INTO LIVRESLITTERAIRES (ISBN, poete, genre) VALUES (?, ?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc, Statement.RETURN_GENERATED_KEYS);
            setBaseDocumentProps(ps1, ll);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlLit);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, ll.getPoete());
                ps2.setString(3, ll.getGenre());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifier(LivresLitteraires ll) throws SQLException {
        String sqlDoc = "UPDATE DOCUMENT SET titre=?, stock=?, annepub=?, motcle=?, nbdepage=? WHERE ISBN=?";
        String sqlLit = "UPDATE LIVRESLITTERAIRES SET poete=?, genre=? WHERE ISBN=?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc);
            ps1.setString(1, ll.getTitre());
            ps1.setInt(2, ll.getStock());
            ps1.setInt(3, ll.getAnnepub());
            ps1.setString(4, ll.getMotCle());
            ps1.setInt(5, ll.getNbdepage());
            ps1.setInt(6, ll.getISBN());
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sqlLit);
            ps2.setString(1, ll.getPoete());
            ps2.setString(2, ll.getGenre());
            ps2.setInt(3, ll.getISBN());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<LivresLitteraires> lister() throws SQLException {
        String query = "SELECT d.*, l.poete, l.genre FROM DOCUMENT d JOIN LIVRESLITTERAIRES l ON d.ISBN = l.ISBN";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<LivresLitteraires> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new LivresLitteraires(
                rs.getInt("ISBN"), rs.getString("titre"), rs.getInt("stock"),
                rs.getInt("annepub"), rs.getString("motcle"), rs.getInt("nbdepage"),
                rs.getString("poete"), rs.getString("genre")
            ));
        }
        return list;
    }
}