import java.io.Serializable;
import java.util.Objects;

public abstract class Joueur implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nom;
    private int score;
    private final Main main;
    private int nbTactiquesJouees;
    private boolean aPoseJoker;

    protected Joueur(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du joueur ne peut pas etre vide.");
        }
        this.nom = nom.trim();
        this.score = 0;
        this.main = new Main();
        this.nbTactiquesJouees = 0;
        this.aPoseJoker = false;
    }

    public String getNom() {
        return nom;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int nouveauScore) {
        if (nouveauScore < 0) {
            throw new IllegalArgumentException("Le score ne peut pas etre negatif.");
        }
        this.score = nouveauScore;
    }

    public Main getMain() {
        return main;
    }

    public void ajouterCarte(Carte carte) {
        main.ajouterCarte(carte);
    }

    public boolean retirerCarte(Carte carte) {
        return main.retirerCarte(carte);
    }

    public int getNbTactiquesJouees() {
        return nbTactiquesJouees;
    }

    public void incrementerNbTactiquesJouees() {
        this.nbTactiquesJouees++;
    }

    // Regle officielle : un joueur ne peut jouer au maximum qu'une carte Tactique de plus que son adversaire.
    public boolean peutJouerTactique(Joueur adversaire) {
        if (adversaire == null) {
            return true;
        }
        return this.nbTactiquesJouees <= adversaire.getNbTactiquesJouees();
    }

    public boolean aPoseJoker() {
        return aPoseJoker;
    }

    public void setAPoseJoker(boolean aPoseJoker) {
        this.aPoseJoker = aPoseJoker;
    }

    public abstract Carte choisirCarte(Plateau plateau, int indexJoueur);

    public abstract int choisirBorne(Plateau plateau, Carte carte, int indexJoueur);

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Joueur)) return false;
        Joueur autre = (Joueur) obj;
        return Objects.equals(nom, autre.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom);
    }

    @Override
    public String toString() {
        return nom + " (Score: " + score + ")";
    }
}
