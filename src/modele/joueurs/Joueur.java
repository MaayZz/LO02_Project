package modele.joueurs;

import java.io.Serializable;
import java.util.Objects;
import modele.cartes.Carte;
import modele.cartes.Main;
import modele.plateau.Plateau;

/**
 * Classe abstraite commune aux joueurs humains et virtuels
 */
public abstract class Joueur implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nom;
    private int score;
    private final Main main;
    private int nbTactiquesJouees;
    private boolean aPoseJoker;

    /**
     * Crée un joueur avec son nom et une main vide
     * @param nom nom du joueur
     */
    protected Joueur(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du joueur ne peut pas etre vide.");
        }
        this.nom = nom.trim();
        this.score = 0;
        this.main = new Main();
        this.nbTactiquesJouees = 0;
        this.aPoseJoker = false;
    }

    /**
     * Retourne le nom du joueur
     * @return nom du joueur
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne le score actuel du joueur
     * @return nombre de manches gagnées
     */
    public int getScore() {
        return score;
    }

    /**
     * Met à jour le score du joueur
     * @param nouveauScore nouveau score positif ou nul
     */
    public void setScore(int nouveauScore) {
        if (nouveauScore < 0) {
            throw new IllegalArgumentException("Le score ne peut pas etre negatif.");
        }
        this.score = nouveauScore;
    }

    /**
     * Retourne la main du joueur
     * @return main du joueur
     */
    public Main getMain() {
        return main;
    }

    /**
     * Ajoute une carte dans la main du joueur
     * @param carte carte à ajouter
     */
    public void ajouterCarte(Carte carte) {
        main.ajouterCarte(carte);
    }

    /**
     * Retire une carte de la main du joueur
     * @param carte carte à retirer
     * @return true si la carte a été retirée
     */
    public boolean retirerCarte(Carte carte) {
        return main.retirerCarte(carte);
    }

    /**
     * Retourne le nombre de cartes Tactiques déjà jouées par ce joueur
     * @return compteur de cartes Tactiques
     */
    public int getNbTactiquesJouees() {
        return nbTactiquesJouees;
    }

    /**
     * Incrémente le compteur de cartes Tactiques jouées
     */
    public void incrementerNbTactiquesJouees() {
        this.nbTactiquesJouees++;
    }

    /**
     * Remet à zéro le compteur de cartes Tactiques jouées pour une nouvelle manche
     */
    public void reinitialiserNbTactiquesJouees() {
        this.nbTactiquesJouees = 0;
    }

    /**
     * Vérifie la règle officielle limitant l'avance à une carte Tactique sur l'adversaire
     * @param adversaire joueur adverse
     * @return true si le joueur peut jouer une carte Tactique
     */
    public boolean peutJouerTactique(Joueur adversaire) {
        if (adversaire == null) {
            return true;
        }
        return this.nbTactiquesJouees <= adversaire.getNbTactiquesJouees();
    }

    /**
     * Indique si le joueur a déjà posé un Joker sur cette manche
     * @return true si un Joker a déjà été posé
     */
    public boolean aPoseJoker() {
        return aPoseJoker;
    }

    /**
     * Enregistre si le joueur a posé un Joker
     * @param aPoseJoker nouvel état
     */
    public void setAPoseJoker(boolean aPoseJoker) {
        this.aPoseJoker = aPoseJoker;
    }

    /**
     * Demande au joueur de choisir une carte à jouer
     * @param plateau plateau actuel
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return carte choisie ou null si demande de sortie
     */
    public abstract Carte choisirCarte(Plateau plateau, int indexJoueur);

    /**
     * Demande au joueur de choisir une borne pour poser sa carte
     * @param plateau plateau actuel
     * @param carte carte jouée
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return numéro de borne entre 1 et 9
     */
    public abstract int choisirBorne(Plateau plateau, Carte carte, int indexJoueur);

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Joueur)) return false;
        Joueur autre = (Joueur) obj;
        return Objects.equals(nom, autre.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom);
    }

    @Override
    public String toString() {
        return nom + " (Score: " + score + ")";
    }
}
