import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente une pioche de cartes (Clan ou Tactique)
 */
public class Pioche implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Carte> cartes;

    /**
     * Crée une pioche vide
     */
    public Pioche() {
        this.cartes = new ArrayList<>();
    }

    /**
     * Crée une pioche à partir d'une liste existante
     * @param cartes liste initiale des cartes
     */
    public Pioche(List<Carte> cartes) {
        if (cartes == null) {
            throw new IllegalArgumentException("La liste de cartes de la pioche ne peut pas etre null.");
        }
        this.cartes = new ArrayList<>(cartes);
    }

    /**
     * Construit et mélange la pioche standard de 54 cartes Clan
     * @return pioche Clan prête pour une manche
     */
    public static Pioche creerPiocheClan() {
        List<Carte> liste = new ArrayList<>(54);
        for (Couleur couleur : Couleur.values()) {
            for (int valeur = 1; valeur <= 9; valeur++) {
                liste.add(new Clan(couleur, valeur));
            }
        }
        Pioche pioche = new Pioche(liste);
        pioche.melanger();
        return pioche;
    }

    /**
     * Construit et mélange la pioche des 10 cartes Tactiques
     * @return pioche Tactique prête pour une manche
     */
    public static Pioche creerPiocheTactique() {
        List<Carte> liste = new ArrayList<>(10);
        liste.add(new Tactique(CapaciteTactique.JOKER));
        for (CapaciteTactique capacite : CapaciteTactique.values()) {
            if (capacite != (CapaciteTactique.JOKER)){
               liste.add(new Tactique(capacite)); 
            }
            
        }
        Pioche pioche = new Pioche(liste);
        pioche.melanger();
        return pioche;
    }

    /**
     * Tire et retire la carte du dessus de la pioche
     * @return carte piochée ou null si la pioche est vide
     */
    public Carte piocher() {
        if (cartes.isEmpty()) {
            return null;
        }
        return cartes.remove(0);
    }

    /**
     * Mélange les cartes restantes dans la pioche
     */
    public void melanger() {
        Collections.shuffle(cartes);
    }

    /**
     * Replace une carte sous la pioche (utilisé par Chasseur de Tête)
     * @param carte carte à remettre dessous
     */
    public void remettreDessous(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException("Impossible de remettre une carte null sous la pioche.");
        }
        cartes.add(carte);
    }

    /**
     * Indique si la pioche ne contient plus de carte
     * @return true si vide
     */
    public boolean estVide() {
        return cartes.isEmpty();
    }

    /**
     * Retourne le nombre de cartes restantes
     * @return taille de la pioche
     */
    public int getTaille() {
        return cartes.size();
    }

    @Override
    public String toString() {
        return "Pioche (" + cartes.size() + " cartes)";
    }
}
