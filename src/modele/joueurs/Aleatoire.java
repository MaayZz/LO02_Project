package modele.joueurs;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import modele.cartes.CapaciteTactique;
import modele.cartes.Carte;
import modele.cartes.Tactique;
import modele.plateau.Borne;
import modele.plateau.Plateau;

/**
 * Stratégie qui choisit une carte et une borne disponibles au hasard
 */
public class Aleatoire implements Strategie {
    private static final long serialVersionUID = 1L;

    private final Random random;

    /**
     * Crée une stratégie aléatoire
     */
    public Aleatoire() {
        this.random = new Random();
    }

    @Override
    public Carte choisirCarte(Joueur joueur, Plateau plateau, int indexJoueur) {
        if (joueur == null || joueur.getMain().estVide()) {
            throw new IllegalStateException("La main du joueur est vide.");
        }
        List<Carte> candidates = new ArrayList<>();
        for (Carte carte : joueur.getMain().getCartes()) {
            if (!estSecondJokerBloque(joueur, carte)) {
                candidates.add(carte);
            }
        }
        if (candidates.isEmpty()) {
            candidates.addAll(joueur.getMain().getCartes());
        }
        return candidates.get(random.nextInt(candidates.size()));
    }

    @Override
    public int choisirBorne(Joueur joueur, Plateau plateau, Carte carte, int indexJoueur) {
        if (plateau == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas etre null.");
        }
        List<Integer> bornesDisponibles = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee() && !borne.estCompletPour(indexJoueur)) {
                bornesDisponibles.add(borne.getNumero());
            }
        }
        if (bornesDisponibles.isEmpty()) {
            throw new IllegalStateException("Aucune borne disponible pour poser une carte.");
        }
        return bornesDisponibles.get(random.nextInt(bornesDisponibles.size()));
    }

    private boolean estSecondJokerBloque(Joueur joueur, Carte carte) {
        return carte.estTactique()
                && ((Tactique) carte).getCapacite() == CapaciteTactique.JOKER
                && joueur.aPoseJoker();
    }
}
