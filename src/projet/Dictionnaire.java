package projet;

public class Dictionnaire extends Document {
    private String langue;

    public Dictionnaire(int ISBN, String titre, int stock, int annepub,
                        String motCle, int nbdepage, String langue) {
        super(ISBN, titre, stock, annepub, motCle, nbdepage);
        this.langue = langue;
    }

    public Dictionnaire() { super(); }

    public String getLangue() { return langue; }
    public void   setLangue(String langue) { this.langue = langue; }
}