import java.util.List;

public interface VisiteurBorne {
    // Evalue la combinaison de cartes posee par le joueur (index 1 ou 2) sur la borne.
    Combinaison evaluer(Borne borne, int indexJoueur);

    // Determine le joueur gagnant de la borne (ou null si la borne ne peut pas encore etre revendiquee).
    Joueur determinerGagnant(Borne borne, Joueur joueur1, Joueur joueur2, List<Carte> cartesVisibles);
}
