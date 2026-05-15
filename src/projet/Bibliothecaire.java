package projet;

import java.util.List;

public class Bibliothecaire extends Personne {
    private String poste;

    public Bibliothecaire(int id, String username, String motDePasse, String poste) {
        super(id, username, motDePasse);
        this.poste = poste;
    }

    public Bibliothecaire() {
        super();
    }

    public String getPoste() { return poste; }
    public void setPoste(String poste) { this.poste = poste; }

    public void gererDocuments(List<Document> documents) {
        System.out.println(username + " gère les documents.");
    }

    public void gererPrets(List<Emprunt> emprunts) {
        System.out.println(username + " gère les prêts.");
    }

    public void gererAdherents(List<Adherent> adherents) {
        System.out.println(username + " gère les adhérents.");
    }

    public void gererRetours(List<Emprunt> emprunts) {
        System.out.println(username + " gère les retours.");
    }

    public void validerRetours(Emprunt emprunt) {
        emprunt.validerRetours();
        System.out.println("Retour validé par: " + username);
    }

    public void imposerPenalite(Adherent adherent) {
        System.out.println("Pénalité imposée à: " + adherent.getUsername() + " par " + username);
    }
}