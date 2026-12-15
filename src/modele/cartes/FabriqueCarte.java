package modele.cartes;

import java.util.ArrayList;
import java.util.List;

/**
 * Fabrique chargée de construire les différents ensembles de cartes du jeu (patron Fabrique)
 */
public class FabriqueCarte {

    /**
     * Constructeur par défaut de la fabrique de cartes
     */
    public FabriqueCarte() {
    }

    /**
     * Crée les 54 cartes Clan officielles (6 couleurs de 1 à 9)
     * @return liste des cartes Clan
     */
    public static List<Carte> creerCartesClan() {
        List<Carte> liste = new ArrayList<>(54);
        for (Couleur couleur : Couleur.values()) {
            for (int valeur = 1; valeur <= 9; valeur++) {
                liste.add(new Clan(couleur, valeur));
            }
        }
        return liste;
    }

    /**
     * Crée les 10 cartes Tactiques officielles de la variante tactique (dont 2 Jokers)
     * @return liste des cartes Tactiques de base
     */
    public static List<Carte> creerCartesTactiques() {
        List<Carte> liste = new ArrayList<>(10);
        liste.add(new Tactique(CapaciteTactique.JOKER));
        for (CapaciteTactique capacite : CapaciteTactique.values()) {
            if (!capacite.estExtension()) {
                liste.add(new Tactique(capacite));
            }
        }
        return liste;
    }

    /**
     * Crée les cartes d'extension conçues pour le projet
     * @return liste des cartes d'extension
     */
    public static List<Carte> creerCartesExtension() {
        List<Carte> liste = new ArrayList<>();
        for (CapaciteTactique capacite : CapaciteTactique.values()) {
            if (capacite.estExtension()) {
                liste.add(new Tactique(capacite));
            }
        }
        return liste;
    }

    /**
     * Construit et mélange la pioche spéciale selon la variante et les extensions activées
     * @param varianteTactique true pour inclure les 10 cartes Tactiques officielles
     * @param extension true pour inclure les cartes d'extension
     * @return pioche spéciale mélangée
     */
    public static Pioche creerPiocheSpeciale(boolean varianteTactique, boolean extension) {
        List<Carte> liste = new ArrayList<>();
        if (varianteTactique) {
            liste.addAll(creerCartesTactiques());
        }
        if (extension) {
            liste.addAll(creerCartesExtension());
        }
        Pioche pioche = new Pioche(liste);
        pioche.melanger();
        return pioche;
    }
}
