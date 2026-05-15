package projet;


public abstract class Document {
    protected int ISBN;
    protected String titre;
    protected int stock;
    protected int annepub;
    protected String motCle;
    protected int nbdepage;

    public Document(int ISBN, String titre, int stock, int annepub, String motCle, int nbdepage) {
        this.ISBN = ISBN;
        this.titre = titre;
        this.stock = stock;
        this.annepub = annepub;
        this.motCle = motCle;
        this.nbdepage = nbdepage;
    }

    public Document() {}

    public int getISBN() { return ISBN; }
    public void setISBN(int ISBN) { this.ISBN = ISBN; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getAnnepub() { return annepub; }
    public void setAnnepub(int annepub) { this.annepub = annepub; }

    public String getMotCle() { return motCle; }
    public void setMotCle(String motCle) { this.motCle = motCle; }

    public int getNbdepage() { return nbdepage; }
    public void setNbdepage(int nbdepage) { this.nbdepage = nbdepage; }
}