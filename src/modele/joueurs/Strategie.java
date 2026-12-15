package modele.joueurs;

import java.io.Serializable;
import modele.cartes.Carte;
import modele.plateau.Plateau;

/**
 * Interface des stratégies de jeu pour un joueur virtuel
 */
public interface Strategie extends Serializable {
    /**
     * Choisit la carte à jouer parmi la main du joueur
     * @param joueur joueur virtuel
     * @param plateau plateau actuel
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return carte choisie
     */
    Carte choisirCarte(Joueur joueur, Plateau plateau, int indexJoueur);

    /**
     * Choisit la borne où poser la carte
     * @param joueur joueur virtuel
     * @param plateau plateau actuel
     * @param carte carte à poser
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return numéro de la borne entre 1 et 9
     */
    int choisirBorne(Joueur joueur, Plateau plateau, Carte carte, int indexJoueur);
}
