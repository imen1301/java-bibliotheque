package projet;

public abstract class Personne {
    protected int id;
    protected String username;
    protected String motDePasse;

    public Personne(int id, String username, String motDePasse) {
        this.id = id;
        this.username = username;
        this.motDePasse = motDePasse;
    }

    public Personne() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}