import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Plateau implements Serializable {
    private static final long serialVersionUID = 1L; // identifiant qui permet de recharger la partie apres avoir sauvgarder la partie 
    public static final int NOMBRE_BORNES = 9;

    private final List<Borne> bornes; // on definit nos 9 bornes comme etant une seule liste 

    public Plateau() {
        this.bornes = new ArrayList<>(NOMBRE_BORNES);
        for (int i = 1; i <= NOMBRE_BORNES; i++) {
            this.bornes.add(new Borne(i));
        }
    }

     
    public Borne getBorne(int numero) {   // Recupere une borne par son numero officiel (1 a 9).
        if (numero < 1 || numero > NOMBRE_BORNES) {
            throw new IllegalArgumentException("Numéro de borne invalide (attendu 1 a 9) : " + numero);
        }
        return bornes.get(numero - 1);
    }


    public List<Borne> getBornes() {
        return Collections.unmodifiableList(bornes);
    }


    // Verifie si le joueur a gagne selon les regles de Schotten Totten : 3 bornes adjacentes OU 5 bornes dispersees./

    public boolean aGagne(Joueur joueur) { 
        if (joueur == null) return false;
        return aTroisBornesAdjacentes(joueur) || aCinqBornesDispersees(joueur); // 1 des 2 conditions est remplies
    }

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

    public boolean aCinqBornesDispersees(Joueur joueur) {
        int total = 0;
        for (Borne borne : bornes) {
            if (joueur.equals(borne.getProprietaire())) {
                total++;
            }
        }
        return total >= 5;
    }

    // Determine le vainqueur global du plateau, ou null si la partie continue.
     
    public Joueur determinerVainqueur(Joueur joueur1, Joueur joueur2) {
        if (aGagne(joueur1)) return joueur1;
        if (aGagne(joueur2)) return joueur2;
        return null;
    }

    // Retourne toutes les cartes actuellement visibles sur les 9 bornes  (utile pour l'algorithme de preuve irrefutable)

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
