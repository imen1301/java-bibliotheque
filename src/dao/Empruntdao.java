package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import projet.Emprunt;
import projet.Adherent;
import projet.Bibliothecaire;
import util.SingletonConnection;

public class Empruntdao {
    private Connection connection;

    public Empruntdao() throws SQLException {
        this.connection = SingletonConnection.getInstance();
    }

    public void enregistrerEmprunt(Emprunt e) throws SQLException {
        connection.setAutoCommit(false);
        try {
            // 1. Vérifier le stock
            String checkStock = "SELECT stock FROM DOCUMENT WHERE ISBN = ?";
            PreparedStatement psCheck = connection.prepareStatement(checkStock);
            psCheck.setInt(1, e.getIsbn());
            ResultSet rs = psCheck.executeQuery();

            if (!rs.next()) {
                throw new SQLException("Document introuvable avec ISBN : " + e.getIsbn());
            }
            int stock = rs.getInt("stock");
            if (stock <= 0) {
                throw new SQLException("Stock insuffisant : aucun exemplaire disponible.");
            }

            // 2. Insérer l'emprunt
            String insertEmprunt =
                "INSERT INTO EMPRUNT (datePret, datefin, ISBN, idAdherent, idBibliothecaire) " +
                "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psInsert = connection.prepareStatement(insertEmprunt);
            psInsert.setDate(1, new java.sql.Date(e.getDatePret().getTime()));
            psInsert.setDate(2, new java.sql.Date(e.getDatefin().getTime()));
            psInsert.setInt(3, e.getIsbn());
            psInsert.setInt(4, e.getAdherentId());
            psInsert.setInt(5, e.getBibliothecaireId());
            psInsert.executeUpdate();

            // 3. Décrémenter le stock
            String updateStock = "UPDATE DOCUMENT SET stock = stock - 1 WHERE ISBN = ?";
            PreparedStatement psUpdate = connection.prepareStatement(updateStock);
            psUpdate.setInt(1, e.getIsbn());
            psUpdate.executeUpdate();

            connection.commit();

        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void modifierEmprunt(Emprunt e) throws SQLException {
        String query =
            "UPDATE EMPRUNT SET datePret=?, datefin=?, ISBN=?, idAdherent=?, idBibliothecaire=? " +
            "WHERE idPret=?";
        PreparedStatement ps = connection.prepareStatement(query);
        ps.setDate(1, new java.sql.Date(e.getDatePret().getTime()));
        ps.setDate(2, new java.sql.Date(e.getDatefin().getTime()));
        ps.setInt(3, e.getIsbn());
        ps.setInt(4, e.getAdherentId());
        ps.setInt(5, e.getBibliothecaireId());
        ps.setInt(6, e.getIdPret());
        ps.executeUpdate();
    }

    public void supprimerEmprunt(int idPret) throws SQLException {
        connection.setAutoCommit(false);
        try {
            // 1. Récupérer l'ISBN avant suppression
            String getIsbn = "SELECT ISBN FROM EMPRUNT WHERE idPret = ?";
            PreparedStatement psGet = connection.prepareStatement(getIsbn);
            psGet.setInt(1, idPret);
            ResultSet rs = psGet.executeQuery();

            if (!rs.next()) {
                throw new SQLException("Prêt introuvable avec ID : " + idPret);
            }
            int isbn = rs.getInt("ISBN");

            // 2. Supprimer l'emprunt
            String deleteEmprunt = "DELETE FROM EMPRUNT WHERE idPret = ?";
            PreparedStatement psDelete = connection.prepareStatement(deleteEmprunt);
            psDelete.setInt(1, idPret);
            psDelete.executeUpdate();

            // 3. Remettre le stock
            String updateStock = "UPDATE DOCUMENT SET stock = stock + 1 WHERE ISBN = ?";
            PreparedStatement psUpdate = connection.prepareStatement(updateStock);
            psUpdate.setInt(1, isbn);
            psUpdate.executeUpdate();

            connection.commit();

        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public void validerRetour(int idPret, String etat) throws SQLException {
        connection.setAutoCommit(false);
        try {
            // 1. Récupérer l'ISBN avant suppression
            String getIsbn = "SELECT ISBN FROM EMPRUNT WHERE idPret = ?";
            PreparedStatement psGet = connection.prepareStatement(getIsbn);
            psGet.setInt(1, idPret);
            ResultSet rs = psGet.executeQuery();

            if (!rs.next()) {
                throw new SQLException("Prêt introuvable avec ID : " + idPret);
            }
            int isbn = rs.getInt("ISBN");

            // 2. Supprimer l'emprunt
            String deleteEmprunt = "DELETE FROM EMPRUNT WHERE idPret = ?";
            PreparedStatement psDelete = connection.prepareStatement(deleteEmprunt);
            psDelete.setInt(1, idPret);
            psDelete.executeUpdate();

            // 3. Remettre le stock UNIQUEMENT si pas perdu
            if (!"Perdu".equals(etat)) {
                String updateStock = "UPDATE DOCUMENT SET stock = stock + 1 WHERE ISBN = ?";
                PreparedStatement psUpdate = connection.prepareStatement(updateStock);
                psUpdate.setInt(1, isbn);
                psUpdate.executeUpdate();
            }

            connection.commit();

        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    /**
     * Affichage uniquement — aucune colonne supplémentaire requise en base.
     * Vérifie juste que le prêt existe, puis retourne sans modifier la BD.
     */
    public void imposerPenalite(int idPret, double montant) throws SQLException {
        String checkPret = "SELECT idPret FROM EMPRUNT WHERE idPret = ?";
        PreparedStatement psCheck = connection.prepareStatement(checkPret);
        psCheck.setInt(1, idPret);
        ResultSet rs = psCheck.executeQuery();

        if (!rs.next()) {
            throw new SQLException("Prêt introuvable avec ID : " + idPret);
        }
        // Pas de modification en base — la pénalité est affichée côté interface uniquement.
    }

    public Emprunt trouverParId(int idPret) throws SQLException {
        String query =
            "SELECT e.*, " +
            "p.username AS adherentName, p.motdepasse AS adherentPass, a.age, a.statut, " +
            "pb.username AS bibName, pb.motdepasse AS bibPass, b.poste " +
            "FROM EMPRUNT e " +
            "JOIN ADHERENT a ON e.idAdherent = a.id " +
            "JOIN PERSONNE p ON a.id = p.id " +
            "JOIN BIBLIOTHECAIRE b ON e.idBibliothecaire = b.id " +
            "JOIN PERSONNE pb ON b.id = pb.id " +
            "WHERE e.idPret = ?";

        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, idPret);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            Adherent adherent = new Adherent(
                rs.getInt("idAdherent"),
                rs.getString("adherentName"),
                rs.getString("adherentPass"),
                rs.getInt("age"),
                rs.getString("statut")
            );
            Bibliothecaire bib = new Bibliothecaire(
                rs.getInt("idBibliothecaire"),
                rs.getString("bibName"),
                rs.getString("bibPass"),
                rs.getString("poste")
            );
            Emprunt emprunt = new Emprunt(
                rs.getInt("idPret"),
                rs.getDate("datePret"),
                rs.getDate("datefin"),
                null,
                adherent,
                bib
            );
            emprunt.setIsbn(rs.getInt("ISBN"));
            return emprunt;
        }
        return null;
    }

    public List<Emprunt> listerEmprunts() throws SQLException {
        String query =
            "SELECT e.*, " +
            "p.username AS adherentName, p.motdepasse AS adherentPass, a.age, a.statut, " +
            "pb.username AS bibName, pb.motdepasse AS bibPass, b.poste " +
            "FROM EMPRUNT e " +
            "JOIN ADHERENT a ON e.idAdherent = a.id " +
            "JOIN PERSONNE p ON a.id = p.id " +
            "JOIN BIBLIOTHECAIRE b ON e.idBibliothecaire = b.id " +
            "JOIN PERSONNE pb ON b.id = pb.id";

        Statement st = connection.createStatement();
        ResultSet rs = st.executeQuery(query);
        List<Emprunt> list = new ArrayList<>();

        while (rs.next()) {
            Adherent adherent = new Adherent(
                rs.getInt("idAdherent"),
                rs.getString("adherentName"),
                rs.getString("adherentPass"),
                rs.getInt("age"),
                rs.getString("statut")
            );
            Bibliothecaire bib = new Bibliothecaire(
                rs.getInt("idBibliothecaire"),
                rs.getString("bibName"),
                rs.getString("bibPass"),
                rs.getString("poste")
            );
            Emprunt emprunt = new Emprunt(
                rs.getInt("idPret"),
                rs.getDate("datePret"),
                rs.getDate("datefin"),
                null,
                adherent,
                bib
            );
            emprunt.setIsbn(rs.getInt("ISBN"));
            list.add(emprunt);
        }
        return list;
    }
}