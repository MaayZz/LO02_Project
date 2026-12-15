package modele.cartes;

import java.util.Objects;

/**
 * Représente une carte Tactique et sa capacité spéciale
 */
public class Tactique extends Carte {
    private static final long serialVersionUID = 1L;

    private final CapaciteTactique capacite;

    /**
     * Crée une carte Tactique à partir de sa capacité
     * @param capacite capacité de la carte
     */
    public Tactique(CapaciteTactique capacite) {
        super(null, capacite == CapaciteTactique.ESPION ? 7 : 0);
        if (capacite == null) {
            throw new IllegalArgumentException("La capacite d'une carte Tactique ne peut pas etre null.");
        }
        this.capacite = capacite;
    }

    /**
     * Retourne la capacité de la carte
     * @return capacité Tactique
     */
    public CapaciteTactique getCapacite() {
        return capacite;
    }

    @Override
    public boolean estTactique() {
        return true;
    }

    /**
     * Indique si la carte appartient aux troupes d'élite
     * @return true si troupe d'élite
     */
    public boolean estTroupeElite() {
        return capacite.getCategorie() == CapaciteTactique.CategorieTactique.TROUPE_ELITE;
    }

    /**
     * Indique si la carte modifie les règles d'une borne
     * @return true si mode de combat
     */
    public boolean estModeCombat() {
        return capacite.getCategorie() == CapaciteTactique.CategorieTactique.MODE_COMBAT;
    }

    /**
     * Indique si la carte est une carte Ruse
     * @return true si Ruse
     */
    public boolean estRuse() {
        return capacite.getCategorie() == CapaciteTactique.CategorieTactique.RUSE;
    }

    /**
     * Indique si la carte appartient à l'extension du projet
     * @return true si carte d'extension
     */
    public boolean estExtension() {
        return capacite.estExtension();
    }

    /**
     * Fixe la couleur et la valeur d'une troupe d'élite lors de l'évaluation
     * @param couleur couleur choisie
     * @param valeur valeur choisie selon les règles de la carte
     */
    public void definirCaracteristiques(Couleur couleur, int valeur) {
        if (!estTroupeElite()) {
            throw new IllegalStateException("Seule une troupe d'elite peut recevoir une couleur et une valeur.");
        }
        if (couleur == null) {
            throw new IllegalArgumentException("La couleur choisie ne peut pas etre null.");
        }
        if (capacite == CapaciteTactique.JOKER && (valeur < 1 || valeur > 9)) {
            throw new IllegalArgumentException("Un Joker doit avoir une valeur entre 1 et 9.");
        }
        if (capacite == CapaciteTactique.ESPION && valeur != 7) {
            throw new IllegalArgumentException("Un Espion a obligatoirement une valeur de 7.");
        }
        if (capacite == CapaciteTactique.PORTE_BOUCLIER && (valeur < 1 || valeur > 3)) {
            throw new IllegalArgumentException("Un Porte-Bouclier doit avoir une valeur entre 1 et 3.");
        }
        if (capacite == CapaciteTactique.CHAMPION && (valeur < 8 || valeur > 9)) {
            throw new IllegalArgumentException("Un Champion doit avoir une valeur de 8 ou 9.");
        }
        this.couleur = couleur;
        this.valeur = valeur;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Tactique)) return false;
        Tactique autre = (Tactique) obj;
        return capacite == autre.capacite && valeur == autre.valeur && couleur == autre.couleur;
    }

    @Override
    public int hashCode() {
        return Objects.hash(capacite, couleur, valeur);
    }

    @Override
    public String toString() {
        if (couleur != null && valeur > 0) {
            return "[Tactique] " + capacite.getNom() + " (" + valeur + " " + couleur.getNom() + ")";
        }
        return "[Tactique] " + capacite.getNom();
    }
}
