package modele.joueurs;

import java.util.ArrayList;
import java.util.List;
import modele.cartes.CapaciteTactique;
import modele.cartes.Carte;
import modele.cartes.Tactique;
import modele.plateau.Borne;
import modele.plateau.Plateau;

/**
 * Stratégie simple qui évalue chaque coup selon les combinaisons possibles et la défense des bornes
 */
public class Simple implements Strategie {
    private static final long serialVersionUID = 1L;

    private int derniereBorneChoisie = -1;
    private Carte derniereCarteChoisie = null;

    @Override
    public Carte choisirCarte(Joueur joueur, Plateau plateau, int indexJoueur) {
        if (joueur == null || plateau == null) {
            throw new IllegalArgumentException("Le joueur et le plateau ne peuvent pas etre null.");
        }
        if (joueur.getMain().estVide()) {
            throw new IllegalStateException("La main du joueur est vide.");
        }

        List<Borne> bornesLibres = getBornesDisponibles(plateau, indexJoueur);
        if (bornesLibres.isEmpty()) {
            derniereBorneChoisie = -1;
            derniereCarteChoisie = joueur.getMain().getCarte(0);
            return derniereCarteChoisie;
        }

        Carte meilleureCarte = null;
        int meilleureBorne = -1;
        int meilleurScore = Integer.MIN_VALUE;

        for (Carte carte : joueur.getMain().getCartes()) {
            if (estSecondJokerBloque(joueur, carte)) {
                continue;
            }
            for (Borne borne : bornesLibres) {
                int score = evaluerCoup(carte, borne, indexJoueur);
                if (score > meilleurScore) {
                    meilleurScore = score;
                    meilleureCarte = carte;
                    meilleureBorne = borne.getNumero();
                }
            }
        }

        if (meilleureCarte == null) {
            meilleureCarte = joueur.getMain().getCarte(0);
            meilleureBorne = bornesLibres.get(0).getNumero();
        }

        derniereCarteChoisie = meilleureCarte;
        derniereBorneChoisie = meilleureBorne;
        return meilleureCarte;
    }

    @Override
    public int choisirBorne(Joueur joueur, Plateau plateau, Carte carte, int indexJoueur) {
        if (plateau == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas etre null.");
        }
        if (carte != null && carte.equals(derniereCarteChoisie) && derniereBorneChoisie != -1) {
            Borne mem = plateau.getBorne(derniereBorneChoisie);
            if (!mem.estRevendiquee() && !mem.estCompletPour(indexJoueur)) {
                return derniereBorneChoisie;
            }
        }

        List<Borne> bornesLibres = getBornesDisponibles(plateau, indexJoueur);
        if (bornesLibres.isEmpty()) {
            throw new IllegalStateException("Aucune borne disponible pour poser une carte.");
        }

        int meilleureBorne = bornesLibres.get(0).getNumero();
        int meilleurScore = Integer.MIN_VALUE;
        for (Borne borne : bornesLibres) {
            int score = evaluerCoup(carte, borne, indexJoueur);
            if (score > meilleurScore) {
                meilleurScore = score;
                meilleureBorne = borne.getNumero();
            }
        }
        return meilleureBorne;
    }

    private List<Borne> getBornesDisponibles(Plateau plateau, int indexJoueur) {
        List<Borne> disponibles = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee() && !borne.estCompletPour(indexJoueur)) {
                disponibles.add(borne);
            }
        }
        return disponibles;
    }

    private boolean estSecondJokerBloque(Joueur joueur, Carte carte) {
        return carte.estTactique()
                && ((Tactique) carte).getCapacite() == CapaciteTactique.JOKER
                && joueur.aPoseJoker();
    }

    private int evaluerCoup(Carte carte, Borne borne, int indexJoueur) {
        List<Carte> mesCartes = new ArrayList<>(getCartesCamp(borne, indexJoueur));
        List<Carte> cartesAdverses = getCartesCamp(borne, indexJoueur == 1 ? 2 : 1);

        int score = 0;
        // On privilégie la défense si l'adversaire est proche de finir la borne
        if (cartesAdverses.size() >= borne.getCapaciteMax() - 1) {
            score += 20;
        }

        if (carte != null && carte.estTactique()) {
            Tactique tactique = (Tactique) carte;
            if (tactique.estModeCombat()) {
                return score + 15 + cartesAdverses.size() * 10;
            }
            if (tactique.estRuse()) {
                return score + 25;
            }
            return score + 30 + mesCartes.size() * 15;
        }

        if (carte != null) {
            mesCartes.add(carte);
            score += evaluerPotentielCombinaison(mesCartes);
            score += carte.getValeur() * 2;
        }

        score += mesCartes.size() * 8;
        return score;
    }

    private List<Carte> getCartesCamp(Borne borne, int indexJoueur) {
        return indexJoueur == 1 ? borne.getCartesJoueur1() : borne.getCartesJoueur2();
    }

    private int evaluerPotentielCombinaison(List<Carte> cartes) {
        if (cartes.size() < 2) {
            return 0;
        }
        boolean memeCouleur = true;
        boolean memeValeur = true;
        boolean valeursDistinctes = true;
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        Carte premiere = cartes.get(0);
        for (int i = 0; i < cartes.size(); i++) {
            Carte c = cartes.get(i);
            if (c.getCouleur() == null || premiere.getCouleur() == null || c.getCouleur() != premiere.getCouleur()) {
                memeCouleur = false;
            }
            if (c.getValeur() != premiere.getValeur()) {
                memeValeur = false;
            }
            if (c.getValeur() > 0) {
                if (c.getValeur() < min) min = c.getValeur();
                if (c.getValeur() > max) max = c.getValeur();
                for (int j = i + 1; j < cartes.size(); j++) {
                    if (cartes.get(j).getValeur() == c.getValeur()) {
                        valeursDistinctes = false;
                        break;
                    }
                }
            }
        }

        boolean suitePossible = min != Integer.MAX_VALUE && (max - min) <= 2 && valeursDistinctes && !memeValeur;

        // Barème selon la force de la combinaison visée
        int bonus = 0;
        if (memeCouleur && suitePossible) {
            bonus += 100;
        } else if (memeValeur) {
            bonus += 80;
        } else if (memeCouleur) {
            bonus += 55;
        } else if (suitePossible) {
            bonus += 40;
        }
        return bonus;
    }
}
