package modele.joueurs;

import modele.cartes.Carte;
import modele.plateau.Plateau;
import vue.VueConsole;

/**
 * Joueur humain qui saisit ses choix depuis la console
 */
public class Physique extends Joueur {
    private static final long serialVersionUID = 1L;

    private transient VueConsole vue;

    /**
     * Crée un joueur humain avec une vue console par défaut
     * @param nom nom du joueur
     */
    public Physique(String nom) {
        this(nom, new VueConsole());
    }

    /**
     * Crée un joueur humain avec la vue console fournie
     * @param nom nom du joueur
     * @param vue vue console utilisée pour les saisies
     */
    public Physique(String nom, VueConsole vue) {
        super(nom);
        this.vue = vue;
    }

    /**
     * Retourne la vue console du joueur (ou en crée une après chargement)
     * @return vue console associée
     */
    public VueConsole getVue() {
        if (vue == null) {
            vue = new VueConsole();
        }
        return vue;
    }

    /**
     * Associe une vue console à ce joueur
     * @param vue nouvelle vue console
     */
    public void setVue(VueConsole vue) {
        if (vue == null) {
            throw new IllegalArgumentException("La vue console ne peut pas etre null.");
        }
        this.vue = vue;
    }

    @Override
    public Carte choisirCarte(Plateau plateau, int indexJoueur) {
        return getVue().demanderChoixCarte(this);
    }

    @Override
    public int choisirBorne(Plateau plateau, Carte carte, int indexJoueur) {
        return getVue().demanderChoixBorne(plateau, indexJoueur);
    }
}
