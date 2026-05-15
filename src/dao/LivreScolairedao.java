package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.LivreScolaire;
import util.SingletonConnection;

public class LivreScolairedao extends Documentdao {

    public LivreScolairedao() throws SQLException {
        connection = SingletonConnection.getInstance();
    }

    public void ajouter(LivreScolaire ls) throws SQLException {
        String sqlDoc  = "INSERT INTO DOCUMENT (titre, stock, annepub, motcle, nbdepage) VALUES (?, ?, ?, ?, ?)";
        String sqlScol = "INSERT INTO LIVRESCOLAIRE (ISBN, anneeScolaire) VALUES (?, ?)";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc, Statement.RETURN_GENERATED_KEYS);
            setBaseDocumentProps(ps1, ls);
            ps1.executeUpdate();
            ResultSet rs = ps1.getGeneratedKeys();
            if (rs.next()) {
                PreparedStatement ps2 = connection.prepareStatement(sqlScol);
                ps2.setInt(1, rs.getInt(1));
                ps2.setString(2, ls.getAnneeScolaire());
                ps2.executeUpdate();
            }
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifier(LivreScolaire ls) throws SQLException {
        String sqlDoc  = "UPDATE DOCUMENT SET titre=?, stock=?, annepub=?, motcle=?, nbdepage=? WHERE ISBN=?";
        String sqlScol = "UPDATE LIVRESCOLAIRE SET anneeScolaire=? WHERE ISBN=?";
        try {
            connection.setAutoCommit(false);
            PreparedStatement ps1 = connection.prepareStatement(sqlDoc);
            ps1.setString(1, ls.getTitre());
            ps1.setInt(2, ls.getStock());
            ps1.setInt(3, ls.getAnnepub());
            ps1.setString(4, ls.getMotCle());
            ps1.setInt(5, ls.getNbdepage());
            ps1.setInt(6, ls.getISBN());
            ps1.executeUpdate();
            PreparedStatement ps2 = connection.prepareStatement(sqlScol);
            ps2.setString(1, ls.getAnneeScolaire());
            ps2.setInt(2, ls.getISBN());
            ps2.executeUpdate();
            connection.commit();
        } catch (SQLException e) {
            connection.rollback(); throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public List<LivreScolaire> lister() throws SQLException {
        String query = "SELECT d.*, s.anneeScolaire FROM DOCUMENT d JOIN LIVRESCOLAIRE s ON d.ISBN = s.ISBN";
        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<LivreScolaire> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new LivreScolaire(
                rs.getInt("ISBN"), rs.getString("titre"), rs.getInt("stock"),
                rs.getInt("annepub"), rs.getString("motcle"), rs.getInt("nbdepage"),
                rs.getString("anneeScolaire")
            ));
        }
        return list;
    }
}