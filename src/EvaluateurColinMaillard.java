import java.io.Serializable;
import java.util.List;

public class EvaluateurColinMaillard implements VisiteurBorne, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public Combinaison evaluer(Borne borne, int indexJoueur) {
        // TODO: Additionner uniquement les valeurs des cartes posees par le joueur sur la borne (mode Colin-Maillard, type SOMME).
        return null;
    }

    @Override
    public Joueur determinerGagnant(Borne borne, Joueur joueur1, Joueur joueur2, List<Carte> cartesVisibles) {
        // TODO: Comparer les sommes obtenues des deux cotes (avec departage via borne.getPremierComplet() en cas d'egalite, et preuve irrefutable si un cote est incomplet).
        return null;
    }
}
