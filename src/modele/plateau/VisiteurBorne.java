package modele.plateau;

import java.util.List;
import modele.cartes.Carte;
import modele.joueurs.Joueur;

/**
 * Interface des évaluateurs de bornes (patron Visiteur)
 */
public interface VisiteurBorne {
    /**
     * Évalue la combinaison posée par un joueur sur une borne
     * @param borne borne à analyser
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return combinaison calculée
     */
    Combinaison evaluer(Borne borne, int indexJoueur);

    /**
     * Détermine le gagnant d'une borne ou null si elle reste libre
     * @param borne borne concernée
     * @param joueur1 premier joueur
     * @param joueur2 deuxième joueur
     * @param cartesVisibles cartes déjà visibles sur le plateau
     * @return joueur gagnant ou null
     */
    Joueur determinerGagnant(Borne borne, Joueur joueur1, Joueur joueur2, List<Carte> cartesVisibles);
}
