import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Borne implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numero; // 1 a 9 qui identifie la borne
    private int capaciteMax; // 3 carte par defaut, 4 avec Combat de Boue
    private final List<Carte> cartesJoueur1; // main associee au joueur1
    private final List<Carte> cartesJoueur2; // main associee au joueur2
    private Joueur proprietaire; // null tant que non revendiquee
    private Joueur premierComplet; // Departage en cas d'egalite de combinaison

    public Borne(int numero) {
        if (numero < 1 || numero > 9) {
            throw new IllegalArgumentException("Le numéro d'une borne doit être compris entre 1 et 9.");
        }
        this.numero = numero;
        this.capaciteMax = 3;
        this.cartesJoueur1 = new ArrayList<>();
        this.cartesJoueur2 = new ArrayList<>();
        this.proprietaire = null; // initialiser a null au depart car aucun joueur ne possede la borne 
        this.premierComplet = null; // de meme ici, aucun departage n'est fait au depart sur la borne
    }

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

    public void enregistrerPremierComplet(Joueur joueur) {
        if (this.premierComplet == null) {
            this.premierComplet = joueur;
        }
    }

    public void activerCombatDeBoue() {
        if (estRevendiquee()) {
            throw new IllegalStateException("Impossible d'activer Combat de Boue sur une borne deja revendiquee.");
        }
        this.capaciteMax = 4; // on initialise le nombre de carte sur la borne a 4 au maximum
    }

    public void revendiquer(Joueur gagnant) {
        if (estRevendiquee()) {
            throw new IllegalStateException("La borne " + numero + " est deja revendiquee.");
        }
        if (gagnant == null) {
            throw new IllegalArgumentException("Le gagnant de la revendication ne peut pas etre null.");
        }
        this.proprietaire = gagnant;
    }

    public boolean estCompletPour(int indexJoueur) {
        return getCamp(indexJoueur).size() == capaciteMax;
    }

    public boolean estRevendiquee() {
        return proprietaire != null;
    }

    private List<Carte> getCamp(int indexJoueur) {
        if (indexJoueur == 1) return cartesJoueur1;
        if (indexJoueur == 2) return cartesJoueur2;
        throw new IllegalArgumentException("Index joueur invalide (attendu 1 ou 2) : " + indexJoueur);
    }

    public int getNumero() { return numero; }
    public int getCapaciteMax() { return capaciteMax; }
    public List<Carte> getCartesJoueur1() { return Collections.unmodifiableList(cartesJoueur1); }
    public List<Carte> getCartesJoueur2() { return Collections.unmodifiableList(cartesJoueur2); }
    public Joueur getProprietaire() { return proprietaire; }
    public Joueur getPremierComplet() { return premierComplet; }

    @Override
    public String toString() {
        String etat = estRevendiquee() ? "Revendiquée par " + proprietaire.getNom() : "Libre (cap. " + capaciteMax + ")";
        return "Borne " + numero + " [" + etat + "] | J1: " + cartesJoueur1 + " | J2: " + cartesJoueur2;
    }
}
