package modele.cartes;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représente les cartes que le joueur a en main
 */
public class Main implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Carte> cartes;

    /**
     * Crée une main vide
     */
    public Main() {
        this.cartes = new ArrayList<>();
    }

    /**
     * Ajoute une carte dans la main
     * @param carte carte à ajouter
     */
    public void ajouterCarte(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException("Impossible d'ajouter une carte null dans la main.");
        }
        cartes.add(carte);
    }

    /**
     * Retire une carte précise de la main
     * @param carte carte à retirer
     * @return true si la carte était présente
     */
    public boolean retirerCarte(Carte carte) {
        if (carte == null) {
            throw new IllegalArgumentException("La carte a retirer ne peut pas etre null.");
        }
        return cartes.remove(carte);
    }

    /**
     * Retire la carte située à un indice donné
     * @param index position de la carte
     * @return carte retirée
     */
    public Carte retirerCarte(int index) {
        if (index < 0 || index >= cartes.size()) {
            throw new IndexOutOfBoundsException("Index de carte invalide : " + index);
        }
        return cartes.remove(index);
    }

    /**
     * Retourne la liste des cartes en lecture seule
     * @return liste des cartes
     */
    public List<Carte> getCartes() {
        return Collections.unmodifiableList(cartes);
    }

    /**
     * Retourne une carte selon son indice
     * @param index position de la carte
     * @return carte correspondante
     */
    public Carte getCarte(int index) {
        if (index < 0 || index >= cartes.size()) {
            throw new IndexOutOfBoundsException("Index de carte invalide : " + index);
        }
        return cartes.get(index);
    }

    /**
     * Retourne le nombre de cartes en main
     * @return taille de la main
     */
    public int getTaille() {
        return cartes.size();
    }

    /**
     * Vérifie si la main est vide
     * @return true si aucune carte
     */
    public boolean estVide() {
        return cartes.isEmpty();
    }

    /**
     * Vérifie si une carte est présente dans la main
     * @param carte carte recherchée
     * @return true si présente
     */
    public boolean contient(Carte carte) {
        return cartes.contains(carte);
    }

    /**
     * Vérifie s'il reste au moins une carte Clan en main
     * @return true s'il y a une carte Clan
     */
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
