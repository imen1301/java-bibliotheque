package projet;

public class LivreEnfant extends Document {
    private String auteur;

    public LivreEnfant(int ISBN, String titre, int stock, int annepub,
                       String motCle, int nbdepage, String auteur) {
        super(ISBN, titre, stock, annepub, motCle, nbdepage);
        this.auteur = auteur;
    }

    public LivreEnfant() { super(); }

    public String getAuteur() { return auteur; }
    public void   setAuteur(String auteur) { this.auteur = auteur; }
}