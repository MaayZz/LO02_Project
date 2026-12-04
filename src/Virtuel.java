public class Virtuel extends Joueur {
    private static final long serialVersionUID = 1L;

    private Strategie strategie;

    public Virtuel(String nom, Strategie strategie) {
        super(nom);
        if (strategie == null) {
            throw new IllegalArgumentException("La strategie d'un joueur virtuel ne peut pas etre null.");
        }
        this.strategie = strategie;
    }

    public Strategie getStrategie() {
        return strategie;
    }

    public void setStrategie(Strategie strategie) {
        if (strategie == null) {
            throw new IllegalArgumentException("La strategie ne peut pas etre null.");
        }
        this.strategie = strategie;
    }

    @Override
    public Carte choisirCarte(Plateau plateau, int indexJoueur) {
        return strategie.choisirCarte(this, plateau, indexJoueur);
    }

    @Override
    public int choisirBorne(Plateau plateau, Carte carte, int indexJoueur) {
        return strategie.choisirBorne(this, plateau, carte, indexJoueur);
    }
}
