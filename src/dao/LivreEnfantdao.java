package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.LivreEnfant;
import util.SingletonConnection;

public class LivreEnfantdao extends Documentdao {

    public LivreEnfantdao() throws SQLException {
        connection = SingletonConnection.getInstance();
    }

    public void ajouter(LivreEnfant le) throws SQLException {
        String sqlDoc = "INSERT INTO DOCUMENT (titre, stock, annepub, motcle, nbdepage) VALUES (?, ?, ?, ?, ?)";
        String sqlEnf = "INSERT INTO LIVREENFANT (ISBN, auteur) VALUES (?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc, Statement.RETURN_GENERATED_KEYS);
            setBaseDocumentProps(ps1, le);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlEnf);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, le.getAuteur());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifier(LivreEnfant le) throws SQLException {
        String sqlDoc = "UPDATE DOCUMENT SET titre=?, stock=?, annepub=?, motcle=?, nbdepage=? WHERE ISBN=?";
        String sqlEnf = "UPDATE LIVREENFANT SET auteur=? WHERE ISBN=?";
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
            ps2.setString(1, le.getAuteur());
            ps2.setInt(2, le.getISBN());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<LivreEnfant> lister() throws SQLException {
        String query = "SELECT d.*, e.auteur FROM DOCUMENT d JOIN LIVREENFANT e ON d.ISBN = e.ISBN";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<LivreEnfant> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new LivreEnfant(
                rs.getInt("ISBN"), rs.getString("titre"), rs.getInt("stock"),
                rs.getInt("annepub"), rs.getString("motcle"), rs.getInt("nbdepage"),
                rs.getString("auteur")
            ));
        }
        return list;
    }
}