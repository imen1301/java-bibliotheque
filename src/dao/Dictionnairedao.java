package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.Dictionnaire;

public class Dictionnairedao extends Documentdao {

    public Dictionnairedao() throws SQLException { super(); }

    public void ajouter(Dictionnaire d) throws SQLException {
        String sqlDoc  = "INSERT INTO DOCUMENT (titre, stock, annepub, motcle, nbdepage) VALUES (?, ?, ?, ?, ?)";
        String sqlDict = "INSERT INTO DICTIONNAIRE (ISBN, langue) VALUES (?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc, Statement.RETURN_GENERATED_KEYS);
            setBaseDocumentProps(ps1, d);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlDict);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, d.getLangue());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
    public void modifier(Dictionnaire le) throws SQLException {
        String sqlDoc = "UPDATE DOCUMENT SET titre=?, stock=?, annepub=?, motcle=?, nbdepage=? WHERE ISBN=?";
        String sqlEnf = "UPDATE DICTIONNAIRE SET langue=? WHERE ISBN=?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc);
            ps1.setString(1, le.getTitre());
            ps1.setInt(2, le.getStock());
            ps1.setInt(3, le.getAnnepub());
            ps1.setString(4, le.getMotCle());
            ps1.setInt(5, le.getNbdepage());
            ps1.setInt(6, le.getISBN());
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sqlEnf);
            ps2.setString(1, le.getLangue());
            ps2.setInt(2, le.getISBN());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }


    public List<Dictionnaire> lister() throws SQLException {
        String query = "SELECT d.*, di.langue FROM DOCUMENT d JOIN DICTIONNAIRE di ON d.ISBN = di.ISBN";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<Dictionnaire> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Dictionnaire(
                rs.getInt("ISBN"), rs.getString("titre"), rs.getInt("stock"),
                rs.getInt("annepub"),
                rs.getString("motcle"), rs.getInt("nbdepage"),
                rs.getString("langue")
            ));
        }
        return list;
    }
}