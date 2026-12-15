package modele.cartes;

/**
 * Représente une carte Clan avec une couleur et une valeur de 1 à 9
 */
public class Clan extends Carte {
    private static final long serialVersionUID = 1L;

    private final String force;

    /**
     * Crée une carte Clan valide
     * @param couleur couleur de la carte
     * @param valeur force entre 1 et 9
     */
    public Clan(Couleur couleur, int valeur) {
        super(couleur, valeur);
        if (couleur == null) {
            throw new IllegalArgumentException("La couleur d'une carte Clan ne peut pas etre null.");
        }
        if (valeur < 1 || valeur > 9) {
            throw new IllegalArgumentException("La valeur d'une carte Clan doit etre comprise entre 1 et 9.");
        }
        this.force = String.valueOf(valeur);
    }

    /**
     * Retourne la force sous forme de texte
     * @return texte de la force
     */
    public String getForce() {
        return force;
    }

    @Override
    public boolean estTactique() {
        return false;
    }

    @Override
    public String toString() {
        return force + " " + couleur.getNom();
    }
}
