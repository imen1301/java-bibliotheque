package dao;

import java.sql.*;
import projet.Document;
import util.SingletonConnection;

public class Documentdao {
    protected Connection connection;

    public Documentdao() throws SQLException {
        this.connection = SingletonConnection.getInstance();
    }

    public void supprimerDocument(int isbn) throws SQLException {
        String query = "DELETE FROM DOCUMENT WHERE ISBN = ?";
        PreparedStatement ps = connection.prepareStatement(query);
        ps.setInt(1, isbn);
        ps.executeUpdate();
    }

    protected void setBaseDocumentProps(PreparedStatement ps, Document d) throws SQLException {
        ps.setString(1, d.getTitre());
        ps.setInt(2, d.getStock());
        ps.setInt(3, d.getAnnepub());   
        ps.setString(4, d.getMotCle());
        ps.setInt(5, d.getNbdepage());
    }
}