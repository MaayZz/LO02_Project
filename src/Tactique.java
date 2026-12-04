import java.util.Objects;

public class Tactique extends Carte {
    private static final long serialVersionUID = 1L;

    private final CapaciteTactique capacite;

    public Tactique(CapaciteTactique capacite) {
        super(null, capacite == CapaciteTactique.ESPION ? 7 : 0);
        if (capacite == null) {
            throw new IllegalArgumentException("La capacite d'une carte Tactique ne peut pas etre null.");
        }
        this.capacite = capacite;
    }

    public CapaciteTactique getCapacite() {
        return capacite;
    }

    @Override
    public boolean estTactique() {
        return true;
    }

    public boolean estTroupeElite() {
        return capacite.getCategorie() == CapaciteTactique.CategorieTactique.TROUPE_ELITE;
    }

    public boolean estModeCombat() {
        return capacite.getCategorie() == CapaciteTactique.CategorieTactique.MODE_COMBAT;
    }

    public boolean estRuse() {
        return capacite.getCategorie() == CapaciteTactique.CategorieTactique.RUSE;
    }

    // Definit la couleur et la valeur d'une Troupe d'elite au moment de la revendication.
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
