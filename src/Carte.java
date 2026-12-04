import java.io.Serializable;
import java.util.Objects;

public abstract class Carte implements Serializable {
    private static final long serialVersionUID = 1L;

    protected Couleur couleur;
    protected int valeur;

    protected Carte(Couleur couleur, int valeur) {
        this.couleur = couleur;
        this.valeur = valeur;
    }

    public Couleur getCouleur() {
        return couleur;
    }

    public int getValeur() {
        return valeur;
    }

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
