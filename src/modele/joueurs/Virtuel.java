package modele.joueurs;

import modele.cartes.Carte;
import modele.plateau.Plateau;

/**
 * Joueur virtuel piloté par une stratégie de jeu
 */
public class Virtuel extends Joueur {
    private static final long serialVersionUID = 1L;

    private Strategie strategie;

    /**
     * Crée un joueur virtuel avec une stratégie donnée
     * @param nom nom du bot
     * @param strategie stratégie utilisée pour jouer
     */
    public Virtuel(String nom, Strategie strategie) {
        super(nom);
        if (strategie == null) {
            throw new IllegalArgumentException("La strategie d'un joueur virtuel ne peut pas etre null.");
        }
        this.strategie = strategie;
    }

    /**
     * Retourne la stratégie actuelle du bot
     * @return stratégie utilisée
     */
    public Strategie getStrategie() {
        return strategie;
    }

    /**
     * Change la stratégie du bot
     * @param strategie nouvelle stratégie
     */
    public void setStrategie(Strategie strategie) {
        if (strategie == null) {
            throw new IllegalArgumentException("La strategie ne peut pas etre null.");
        }
        this.strategie = strategie;
    }

    @Override
    public Carte choisirCarte(Plateau plateau, int indexJoueur) {
        return strategie.choisirCarte(this, plateau, indexJoueur);
    }

    @Override
    public int choisirBorne(Plateau plateau, Carte carte, int indexJoueur) {
        return strategie.choisirBorne(this, plateau, carte, indexJoueur);
    }
}
