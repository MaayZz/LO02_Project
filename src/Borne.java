import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente une des 9 bornes de la frontière entre les deux joueurs
 */
public class Borne implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero;
    private int capaciteMax; // 3 cartes par défaut, 4 avec Combat de Boue
    private final List<Carte> cartesJoueur1;
    private final List<Carte> cartesJoueur2;
    private Joueur proprietaire;
    private Joueur premierComplet; // Sert à départager en cas d'égalité

    /**
     * Crée une borne vide avec son numéro entre 1 et 9
     * @param numero numéro de la borne
     */
    public Borne(int numero) {
        if (numero < 1 || numero > 9) {
            throw new IllegalArgumentException("Le numéro d'une borne doit être compris entre 1 et 9.");
        }
        this.numero = numero;
        this.capaciteMax = 3;
        this.cartesJoueur1 = new ArrayList<>();
        this.cartesJoueur2 = new ArrayList<>();
        this.proprietaire = null;
        this.premierComplet = null;
    }

    /**
     * Ajoute une carte du côté d'un des deux joueurs
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @param carte carte à poser
     */
    public void ajouterCarte(int indexJoueur, Carte carte) {
        if (estRevendiquee()) {
            throw new IllegalStateException("Impossible de poser une carte : la borne " + numero + " est deja revendiquee.");
        }
        if (carte == null) {
            throw new IllegalArgumentException("La carte posee ne peut pas etre null.");
        }
        List<Carte> camp = getCamp(indexJoueur);
        if (camp.size() >= capaciteMax) {
            throw new IllegalStateException("Ce cote de la borne " + numero + " est deja plein (" + capaciteMax + " cartes).");
        }
        camp.add(carte);
    }

    /**
     * Enregistre le premier joueur à avoir rempli son côté de la borne
     * @param joueur joueur concerné
     */
    public void enregistrerPremierComplet(Joueur joueur) {
        if (this.premierComplet == null) {
            this.premierComplet = joueur;
        }
    }

    /**
     * Passe la capacité de la borne à 4 cartes par côté
     */
    public void activerCombatDeBoue() {
        if (estRevendiquee()) {
            throw new IllegalStateException("Impossible d'activer Combat de Boue sur une borne deja revendiquee.");
        }
        this.capaciteMax = 4;
    }

    /**
     * Attribue définitivement la borne au joueur gagnant
     * @param gagnant joueur qui remporte la borne
     */
    public void revendiquer(Joueur gagnant) {
        if (estRevendiquee()) {
            throw new IllegalStateException("La borne " + numero + " est deja revendiquee.");
        }
        if (gagnant == null) {
            throw new IllegalArgumentException("Le gagnant de la revendication ne peut pas etre null.");
        }
        this.proprietaire = gagnant;
    }

    /**
     * Vérifie si un côté de la borne est plein
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return true si le côté contient le maximum de cartes
     */
    public boolean estCompletPour(int indexJoueur) {
        return getCamp(indexJoueur).size() == capaciteMax;
    }

    /**
     * Indique si la borne a déjà été gagnée
     * @return true si revendiquée
     */
    public boolean estRevendiquee() {
        return proprietaire != null;
    }

    private List<Carte> getCamp(int indexJoueur) {
        if (indexJoueur == 1) return cartesJoueur1;
        if (indexJoueur == 2) return cartesJoueur2;
        throw new IllegalArgumentException("Index joueur invalide (attendu 1 ou 2) : " + indexJoueur);
    }

    /**
     * Retourne le numéro de la borne
     * @return numéro entre 1 et 9
     */
    public int getNumero() { return numero; }

    /**
     * Retourne le nombre maximal de cartes par côté
     * @return 3 ou 4
     */
    public int getCapaciteMax() { return capaciteMax; }

    /**
     * Retourne les cartes posées par le joueur 1
     * @return liste non modifiable
     */
    public List<Carte> getCartesJoueur1() { return Collections.unmodifiableList(cartesJoueur1); }

    /**
     * Retourne les cartes posées par le joueur 2
     * @return liste non modifiable
     */
    public List<Carte> getCartesJoueur2() { return Collections.unmodifiableList(cartesJoueur2); }

    /**
     * Retourne le joueur qui a gagné cette borne
     * @return propriétaire ou null si libre
     */
    public Joueur getProprietaire() { return proprietaire; }

    /**
     * Retourne le joueur ayant complété son côté en premier
     * @return joueur ou null
     */
    public Joueur getPremierComplet() { return premierComplet; }

    @Override
    public String toString() {
        String etat = estRevendiquee() ? "Revendiquée par " + proprietaire.getNom() : "Libre (cap. " + capaciteMax + ")";
        return "Borne " + numero + " [" + etat + "] | J1: " + cartesJoueur1 + " | J2: " + cartesJoueur2;
    }
}
