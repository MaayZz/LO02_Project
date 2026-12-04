import java.io.Serializable;

public interface Strategie extends Serializable {
    Carte choisirCarte(Joueur joueur, Plateau plateau, int indexJoueur);
    int choisirBorne(Joueur joueur, Plateau plateau, Carte carte, int indexJoueur);
}
