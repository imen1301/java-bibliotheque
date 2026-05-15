package projet;

import java.util.Date;

public class Emprunt {
    private int idPret;
    private Date datePret;
    private Date datefin;
    private Document document;
    private Adherent adherent;
    private Bibliothecaire bibliothecaire;
    private int isbn; 

    public Emprunt(int idPret, Date datePret, Date datefin,
                   Document document, Adherent adherent, Bibliothecaire bibliothecaire) {
        this.idPret = idPret;
        this.datePret = datePret;
        this.datefin = datefin;
        this.document = document;
        this.adherent = adherent;
        this.bibliothecaire = bibliothecaire;
    }

    public Emprunt() {}

    public int getIdPret() { return idPret; }
    public void setIdPret(int idPret) { this.idPret = idPret; }

    public Date getDatePret() { return datePret; }
    public void setDatePret(Date datePret) { this.datePret = datePret; }

    public Date getDatefin() { return datefin; }
    public void setDatefin(Date datefin) { this.datefin = datefin; }

    public Document getDocument() { return document; }
    public void setDocument(Document document) { this.document = document; }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Bibliothecaire getBibliothecaire() { return bibliothecaire; }
    public void setBibliothecaire(Bibliothecaire bibliothecaire) { this.bibliothecaire = bibliothecaire; }

    public int getIsbn() {
        if (document != null) return document.getISBN();
        return isbn;
    }

    public void setIsbn(int isbn) {
        this.isbn = isbn;
    }

    public int getAdherentId() {
        return (adherent != null) ? adherent.getId() : 0;
    }

    public int getBibliothecaireId() {
        return (bibliothecaire != null) ? bibliothecaire.getId() : 0;
    }

    public void enregistrerPrets() {
        System.out.println("Prêt enregistré: " + idPret);
    }

    public boolean verifierDisponibilite() {
        if (document == null) return false;
        return document.getStock() > 0;
    }

    public void validerRetours() {
        System.out.println("Retour validé pour le prêt: " + idPret);
    }

    public void envoyerConfirmation() {
        System.out.println("Confirmation envoyée à: " +
            (adherent != null ? adherent.getUsername() : "inconnu"));
    }
}