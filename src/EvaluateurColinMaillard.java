import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EvaluateurColinMaillard implements VisiteurBorne, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public Combinaison evaluer(Borne borne, int indexJoueur) {
        if (borne == null) {
            throw new IllegalArgumentException("La borne ne peut pas etre null.");
        }
        List<Carte> cartesCamp = getCartesCamp(borne, indexJoueur);
        int somme = 0;
        for (Carte carte : cartesCamp) {
            if (carte != null) {
                somme += carte.getValeur();
            }
        }
        return new Combinaison(Combinaison.TypeCombinaison.SOMME, somme);
    }



    @Override
    public Joueur determinerGagnant(Borne borne, Joueur joueur1, Joueur joueur2, List<Carte> cartesVisibles) {
        if (borne == null || joueur1 == null || joueur2 == null) {
            throw new IllegalArgumentException("La borne et les joueurs ne peuvent pas etre null.");
        }
        if (borne.estRevendiquee()) {
            return borne.getProprietaire();
        }

        boolean complet1 = borne.estCompletPour(1);
        boolean complet2 = borne.estCompletPour(2);

        if (complet1 && complet2) {
            Combinaison comb1 = evaluer(borne, 1);
            Combinaison comb2 = evaluer(borne, 2);
            int cmp = comb1.compareTo(comb2);
            if (cmp > 0) { // joueur1 a une combinaison plus forte
                return joueur1;
            }
            if (cmp < 0) { // joueur2 a une combinaison plus forte
                return joueur2;
            }
            return borne.getPremierComplet(); // egalite de combinaison, on retourne le joueur qui a complete en premier
        }////

        if (complet1 && !complet2) {
            Combinaison comb1 = evaluer(borne, 1);
            int sommeMaxAdversaire = calculerSommeMaximalePossible(borne, 2, cartesVisibles);
            if (comb1.getSomme() > sommeMaxAdversaire) {
                return joueur1;
            }
            if (comb1.getSomme() == sommeMaxAdversaire && joueur1.equals(borne.getPremierComplet())) {
                return joueur1;
            }
        } else if (complet2 && !complet1) {
            Combinaison comb2 = evaluer(borne, 2);
            int sommeMaxAdversaire = calculerSommeMaximalePossible(borne, 1, cartesVisibles);
            if (comb2.getSomme() > sommeMaxAdversaire) {
                return joueur2;
            }
            if (comb2.getSomme() == sommeMaxAdversaire && joueur2.equals(borne.getPremierComplet())) {
                return joueur2;
            }
        }

        return null;
    }



    private List<Carte> getCartesCamp(Borne borne, int indexJoueur) {
        if (indexJoueur == 1) {
            return borne.getCartesJoueur1();
        }
        if (indexJoueur == 2) {
            return borne.getCartesJoueur2();
        }
        throw new IllegalArgumentException("Index joueur invalide (attendu 1 ou 2) : " + indexJoueur);
    }



    private int calculerSommeMaximalePossible(Borne borne, int indexJoueurCible, List<Carte> cartesVisibles) {
        int sommeActuelle = evaluer(borne, indexJoueurCible).getSomme();
        int placesRestantes = borne.getCapaciteMax() - getCartesCamp(borne, indexJoueurCible).size();
        if (placesRestantes <= 0) {
            return sommeActuelle;
        }

        List<Integer> valeursDisponibles = getValeursClanDisponibles(cartesVisibles);
        valeursDisponibles.sort(Comparator.reverseOrder());

        int ajoutMax = 0;
        int nbPris = Math.min(placesRestantes, valeursDisponibles.size()); // on prend le minimum entre les places restantes et le nombre de valeurs disponibles
        for (int i = 0; i < nbPris; i++) {
            ajoutMax += valeursDisponibles.get(i);
        }
        // Dans le cas ou le nombre de valeurs disponibles est inférieur au nombre de places restantes, on ajoute la valeur maximale possible (9) pour chaque place restante pour etre sur de ne pas sous-estimer la somme maximale possible.
        if (nbPris < placesRestantes) {
            ajoutMax += (placesRestantes - nbPris) * 9;
        }
        return sommeActuelle + ajoutMax;
    }



    private List<Integer> getValeursClanDisponibles(List<Carte> cartesVisibles) {
        List<Integer> toutesValeurs = new ArrayList<>();
        for (int i= 0; i < Couleur.values().length; i++) { // on parcourt toutes les couleurs pour ajouter les valeurs de 1 à 9 pour chaque couleur
            for (int v = 1; v <= 9; v++) {
                toutesValeurs.add(v); // on ajoute la valeur v pour chaque couleur
            }
        }
        if (cartesVisibles != null) { // on ne prend que les cartes visibles
            for (Carte visible : cartesVisibles) { // on parcourt toutes les cartes visibles
                if (visible != null && !visible.estTactique()) { 
                    toutesValeurs.remove(Integer.valueOf(visible.getValeur())); // on retire les cartes visibles de la liste des valeurs disponibles
                }
            }
        }
        return toutesValeurs;
    }
}