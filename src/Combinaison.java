import java.io.Serializable;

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
        // TODO: Valider que type n'est pas null et initialiser type et somme.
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
        // TODO: Comparer d'abord selon l'ordre du TypeCombinaison (SOMME < SUITE < COULEUR < BRELAN < SUITE_COULEUR), puis selon la somme des valeurs en cas d'egalite.
        return 0;
    }

    @Override
    public String toString() {
        // TODO: Retourner une representation lisible du type de combinaison et de sa somme.
        return type + " (somme=" + somme + ")";
    }
}
