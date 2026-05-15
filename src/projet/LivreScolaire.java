package projet;

public class LivreScolaire extends Document {
    private String anneeScolaire;

    public LivreScolaire(int ISBN, String titre, int stock, int annepub,
                         String motCle, int nbdepage, String anneeScolaire) {
        super(ISBN, titre, stock, annepub, motCle, nbdepage);
        this.anneeScolaire = anneeScolaire;
    }

    public LivreScolaire() { super(); }

    public String getAnneeScolaire() { return anneeScolaire; }
    public void   setAnneeScolaire(String anneeScolaire) { this.anneeScolaire = anneeScolaire; }
}