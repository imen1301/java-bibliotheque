package projet;

public class LivresLitteraires extends Document {
    private String poete;
    private String genre;

    public LivresLitteraires(int ISBN, String titre, int stock, int annepub,
                              String motCle, int nbdepage, String poete, String genre) {
        super(ISBN, titre, stock, annepub, motCle, nbdepage);
        this.poete = poete;
        this.genre = genre;
    }

    public LivresLitteraires() { super(); }

    public String getPoete() { return poete; }
    public void   setPoete(String poete) { this.poete = poete; }

    public String getGenre() { return genre; }
    public void   setGenre(String genre) { this.genre = genre; }
}