package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.LivreDocumentaire;

public class LivreDocumentairedao extends Documentdao {

    public LivreDocumentairedao() throws SQLException { super(); }

    public void ajouter(LivreDocumentaire ld) throws SQLException {
        String sqlDoc  = "INSERT INTO DOCUMENT (titre, stock, annepub, motcle, nbdepage) VALUES (?, ?, ?, ?, ?)";
        String sqlSpec = "INSERT INTO LIVREDOCUMENTAIRE (ISBN, domaine) VALUES (?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc, Statement.RETURN_GENERATED_KEYS);
            setBaseDocumentProps(ps1, ld);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlSpec);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, ld.getDomaine());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifier(LivreDocumentaire ld) throws SQLException {
        String sqlDoc  = "UPDATE DOCUMENT SET titre=?, stock=?, annepub=?, motcle=?, nbdepage=? WHERE ISBN=?";
        String sqlSpec = "UPDATE LIVREDOCUMENTAIRE SET domaine=? WHERE ISBN=?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc);
            ps1.setString(1, ld.getTitre());
            ps1.setInt(2, ld.getStock());
            ps1.setInt(3, ld.getAnnepub());
            ps1.setString(4, ld.getMotCle());
            ps1.setInt(5, ld.getNbdepage());
            ps1.setInt(6, ld.getISBN());
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sqlSpec);
            ps2.setString(1, ld.getDomaine());
            ps2.setInt(2, ld.getISBN());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<LivreDocumentaire> lister() throws SQLException {
        String query = "SELECT d.*, ld.domaine FROM DOCUMENT d JOIN LIVREDOCUMENTAIRE ld ON d.ISBN = ld.ISBN";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<LivreDocumentaire> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new LivreDocumentaire(
                rs.getInt("ISBN"), rs.getString("titre"), rs.getInt("stock"),
                rs.getInt("annepub"), rs.getString("motcle"), rs.getInt("nbdepage"),
                rs.getString("domaine")
            ));
        }
        return list;
    }
}