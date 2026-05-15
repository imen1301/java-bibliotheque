package projet;

public class LivreFiction extends Document {
    private String genre;
    private String auteur;

    public LivreFiction(int ISBN, String titre, int stock, int annepub,
                        String motCle, int nbdepage, String genre, String auteur) {
        super(ISBN, titre, stock, annepub, motCle, nbdepage);
        this.genre  = genre;
        this.auteur = auteur;
    }

    public LivreFiction() { super(); }

    public String getGenre()  { return genre; }
    public void   setGenre(String genre) { this.genre = genre; }

    public String getAuteur() { return auteur; }
    public void   setAuteur(String auteur) { this.auteur = auteur; }
}