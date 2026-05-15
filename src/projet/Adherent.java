package projet;

import java.util.List;
import java.util.ArrayList;

public class Adherent extends Personne {
    private int age;
    private String statut;
    private List<Emprunt> emprunts;

    public Adherent(int id, String username, String motDePasse, int age, String statut) {
        super(id, username, motDePasse);
        this.age = age;
        this.statut = statut;
        this.emprunts = new ArrayList<>();
    }

    public Adherent() {
        super();
        this.emprunts = new ArrayList<>();
    }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public List<Emprunt> getEmprunts() { return emprunts; }
    public void setEmprunts(List<Emprunt> emprunts) { this.emprunts = emprunts; }

    public void emprunterDoc(Document doc) {
        Emprunt e = new Emprunt();
        e.setDocument(doc);
        e.setAdherent(this);
        emprunts.add(e);
    }

    public void gererPanier(List<Document> panier) {
        System.out.println("Gestion du panier pour: " + username);
    }

    public List<Document> rechercherDoc(String motCle) {

        System.out.println("Recherche de documents avec: " + motCle);
        return new ArrayList<>();
    }
}