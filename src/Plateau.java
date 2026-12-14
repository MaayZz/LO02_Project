import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente le plateau complet avec les 9 bornes de la frontière
 */
public class Plateau implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int NOMBRE_BORNES = 9;

    private final List<Borne> bornes;

    /**
     * Crée un plateau initialisé avec 9 bornes vides
     */
    public Plateau() {
        this.bornes = new ArrayList<>(NOMBRE_BORNES);
        for (int i = 1; i <= NOMBRE_BORNES; i++) {
            this.bornes.add(new Borne(i));
        }
    }

    /**
     * Récupère une borne par son numéro officiel entre 1 et 9
     * @param numero numéro de la borne
     * @return borne correspondante
     */
    public Borne getBorne(int numero) {
        if (numero < 1 || numero > NOMBRE_BORNES) {
            throw new IllegalArgumentException("Numéro de borne invalide (attendu 1 a 9) : " + numero);
        }
        return bornes.get(numero - 1);
    }

    /**
     * Retourne la liste des 9 bornes
     * @return liste non modifiable
     */
    public List<Borne> getBornes() {
        return Collections.unmodifiableList(bornes);
    }

    /**
     * Vérifie si un joueur remporte la manche (3 bornes adjacentes ou 5 bornes dispersées)
     * @param joueur joueur à tester
     * @return true si une condition de victoire est remplie
     */
    public boolean aGagne(Joueur joueur) {
        if (joueur == null) return false;
        return aTroisBornesAdjacentes(joueur) || aCinqBornesDispersees(joueur);
    }

    /**
     * Vérifie si le joueur possède 3 bornes qui se suivent
     * @param joueur joueur à tester
     * @return true si 3 bornes consécutives appartiennent au joueur
     */
    public boolean aTroisBornesAdjacentes(Joueur joueur) {
        int consecutives = 0;
        for (Borne borne : bornes) {
            if (joueur.equals(borne.getProprietaire())) {
                consecutives++;
                if (consecutives >= 3) {
                    return true;
                }
            } else {
                consecutives = 0;
            }
        }
        return false;
    }

    /**
     * Vérifie si le joueur possède au moins 5 bornes sur le plateau
     * @param joueur joueur à tester
     * @return true si le total est d'au moins 5 bornes
     */
    public boolean aCinqBornesDispersees(Joueur joueur) {
        int total = 0;
        for (Borne borne : bornes) {
            if (joueur.equals(borne.getProprietaire())) {
                total++;
            }
        }
        return total >= 5;
    }

    /**
     * Détermine le vainqueur de la manche sur le plateau
     * @param joueur1 premier joueur
     * @param joueur2 deuxième joueur
     * @return joueur gagnant ou null si personne n'a gagné
     */
    public Joueur determinerVainqueur(Joueur joueur1, Joueur joueur2) {
        if (aGagne(joueur1)) return joueur1;
        if (aGagne(joueur2)) return joueur2;
        return null;
    }

    /**
     * Retourne toutes les cartes visibles sur les 9 bornes (sert à la preuve irréfutable)
     * @return liste des cartes posées sur le plateau
     */
    public List<Carte> getToutesLesCartesVisibles() {
        List<Carte> visibles = new ArrayList<>();
        for (Borne borne : bornes) {
            visibles.addAll(borne.getCartesJoueur1());
            visibles.addAll(borne.getCartesJoueur2());
        }
        return visibles;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("=== PLATEAU ===\n");
        for (Borne borne : bornes) {
            sb.append(borne).append("\n");
        }
        return sb.toString();
    }
}
