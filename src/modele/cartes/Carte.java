package modele.cartes;

import java.io.Serializable;
import java.util.Objects;

/**
 * Classe abstraite qui représente une carte du jeu (Clan ou Tactique)
 */
public abstract class Carte implements Serializable {
    private static final long serialVersionUID = 1L;

    protected Couleur couleur;
    protected int valeur;

    /**
     * Crée une carte avec une couleur et une valeur
     * @param couleur couleur de la carte
     * @param valeur valeur de la carte
     */
    protected Carte(Couleur couleur, int valeur) {
        this.couleur = couleur;
        this.valeur = valeur;
    }

    /**
     * Retourne la couleur de la carte
     * @return couleur ou null si non définie
     */
    public Couleur getCouleur() {
        return couleur;
    }

    /**
     * Retourne la valeur de la carte
     * @return valeur de la carte
     */
    public int getValeur() {
        return valeur;
    }

    /**
     * Indique si la carte est une carte Tactique
     * @return true si Tactique, false si Clan
     */
    public abstract boolean estTactique();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Carte autre = (Carte) obj;
        return valeur == autre.valeur && couleur == autre.couleur;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), couleur, valeur);
    }

    @Override
    public String toString() {
        if (couleur == null) {
            return String.valueOf(valeur);
        }
        return valeur + " " + couleur.getNom();
    }
}
