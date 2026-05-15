package projet;

public class LivreDocumentaire extends Document {
    private String domaine;

    public LivreDocumentaire(int ISBN, String titre, int stock, int annepub,
                              String motCle, int nbdepage, String domaine) {
        super(ISBN, titre, stock, annepub, motCle, nbdepage);
        this.domaine = domaine;
    }

    public LivreDocumentaire() { super(); }

    public String getDomaine() { return domaine; }
    public void   setDomaine(String domaine) { this.domaine = domaine; }
}