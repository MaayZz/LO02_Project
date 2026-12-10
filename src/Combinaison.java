import java.io.Serializable;
import java.util.Objects;

public class Combinaison implements Comparable<Combinaison>, Serializable {
    private static final long serialVersionUID = 1L;

    public enum TypeCombinaison {
        SOMME,
        SUITE,
        COULEUR,
        BRELAN,
        SUITE_COULEUR
    }

    private final TypeCombinaison type;
    private final int somme;

    public Combinaison(TypeCombinaison type, int somme) {
        if (type == null){
            throw new IllegalArgumentException("Le type de combinaison ne peut pas être null.");
        }
        if (somme < 0) {
            throw new IllegalArgumentException("La somme de la combinaison ne peut pas être négative.");
        }
        this.type = type;
        this.somme = somme;
    }

    public TypeCombinaison getType() {
        return type;
    }

    public int getSomme() {
        return somme;
    }

    @Override
    public int compareTo(Combinaison autre) {
        if (autre == null) {
            throw new IllegalArgumentException("La combinaison à comparer ne peut pas être null."); 
        }
        int comparaisonType = this.type.compareTo(autre.type);
        if (comparaisonType != 0){
            return comparaisonType;
        }
        return Integer.compare(this.somme, autre.somme);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Combinaison)) return false;
        Combinaison autre = (Combinaison) obj;
        return somme == autre.somme && type == autre.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, somme);
    }

    @Override
    public String toString() {
        return type + " (somme=" + somme + ")";
    }
}
