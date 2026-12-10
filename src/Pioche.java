import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pioche implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Carte> cartes;

    public Pioche() {
        this.cartes = new ArrayList<>();
    }

    public Pioche(List<Carte> cartes) {
        if (cartes == null) {
            throw new IllegalArgumentException("La liste de cartes de la pioche ne peut pas etre null.");
        }
        this.cartes = new ArrayList<>(cartes);
    }

    // Construit la pioche standard de 54 cartes Clan (6 couleurs x valeurs 1 a 9).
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

    // Construit la pioche de 10 cartes Tactique (2 Jokers et 1 exemplaire de chaque autre carte).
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

    public Carte piocher() {
        if (cartes.isEmpty()) {
            return null;
        }
        return cartes.remove(0);
    }

    public void melanger() {
        Collections.shuffle(cartes);
    }

    // Utilise notamment par la carte Chasseur de Tete pour replacer des cartes sous la pioche.
    public void remettreDessous(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException("Impossible de remettre une carte null sous la pioche.");
        }
        cartes.add(carte);
    }

    public boolean estVide() {
        return cartes.isEmpty();
    }

    public int getTaille() {
        return cartes.size();
    }

    @Override
    public String toString() {
        return "Pioche (" + cartes.size() + " cartes)";
    }
}
