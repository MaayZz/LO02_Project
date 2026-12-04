import java.io.Serializable;
import java.util.List;

public class EvaluateurClassique implements VisiteurBorne, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public Combinaison evaluer(Borne borne, int indexJoueur) {
        // TODO: Recuperer les cartes du joueur sur la borne (getCartesJoueur1 ou getCartesJoueur2).
        // TODO: Si des Troupes d'elite (Joker, Espion, Porte-Bouclier) sont presentes, choisir la meilleure configuration possible ou utiliser les caracteristiques definies.
        // TODO: Detecter la combinaison obtenue (Suite couleur > Brelan > Couleur > Suite > Somme) et calculer la somme des valeurs.
        return null;
    }

    @Override
    public Joueur determinerGagnant(Borne borne, Joueur joueur1, Joueur joueur2, List<Carte> cartesVisibles) {
        // TODO: Si les deux cotes sont complets (borne.estCompletPour(1) && borne.estCompletPour(2)), comparer evaluer(borne, 1) et evaluer(borne, 2).
        // TODO: En cas d'egalite parfaite (compareTo == 0), departager avec borne.getPremierComplet().
        // TODO: Si un seul cote est complet, verifier la preuve irrefutable a l'aide de cartesVisibles pour savoir si l'adversaire ne peut plus battre la combinaison.
        return null;
    }
}
