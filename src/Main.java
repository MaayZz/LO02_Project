import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Carte> cartes; // la liste de cartes que le joueur a en main

    public Main() {
        this.cartes = new ArrayList<>();
    }

    public void ajouterCarte(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException("Impossible d'ajouter une carte null dans la main.");
        }
        cartes.add(carte);
    }

    public boolean retirerCarte(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException("La carte a retirer ne peut pas etre null.");
        }
        return cartes.remove(carte);
    }

    public Carte retirerCarte(int index) {
        if (index < 0 || index >= cartes.size()) {
            throw new IndexOutOfBoundsException("Index de carte invalide : " + index);
        }
        return cartes.remove(index);
    }

    public List<Carte> getCartes() {
        return Collections.unmodifiableList(cartes);
    }

    public Carte getCarte(int index) {
        if (index < 0 || index >= cartes.size()) {
            throw new IndexOutOfBoundsException("Index de carte invalide : " + index);
        }
        return cartes.get(index);
    }

    public int getTaille() {
        return cartes.size();
    }

    public boolean estVide() {
        return cartes.isEmpty();
    }

    public boolean contient(Carte carte) {
        return cartes.contains(carte);
    }

    public boolean contientCarteClan() {
        for (Carte carte : cartes) {
            if (!carte.estTactique()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cartes.size(); i++) {
            sb.append("[").append(i + 1).append("] ").append(cartes.get(i));
            if (i < cartes.size() - 1) {
                sb.append(" | ");
            }
        }
        return sb.toString();
    }
}
