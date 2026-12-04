public class Physique extends Joueur {
    private static final long serialVersionUID = 1L;

    private transient VueConsole vue;

    public Physique(String nom) {
        this(nom, new VueConsole());
    }

    public Physique(String nom, VueConsole vue) {
        super(nom);
        this.vue = vue;
    }

    public VueConsole getVue() {
        if (vue == null) {
            vue = new VueConsole();
        }
        return vue;
    }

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
