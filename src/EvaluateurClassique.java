import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Visiteur évaluant une borne selon les règles classiques de Schotten Totten
 * (avec prise en charge des troupes d'élite et de la preuve irréfutable).
 */
public class EvaluateurClassique implements VisiteurBorne, Serializable {
    private static final long serialVersionUID = 1L;

    @Override
    public Combinaison evaluer(Borne borne, int indexJoueur) {
        if (borne == null) {
            throw new IllegalArgumentException("La borne ne peut pas etre null.");
        }
        List<Carte> cartesCamp = getCartesCamp(borne, indexJoueur);
        if (cartesCamp.isEmpty()) {
            return new Combinaison(Combinaison.TypeCombinaison.SOMME, 0);
        }
        return evaluerListeCartes(cartesCamp);
    }

    @Override
    public Joueur determinerGagnant(Borne borne, Joueur joueur1, Joueur joueur2, List<Carte> cartesVisibles) {
        if (borne == null) {
            throw new IllegalArgumentException("La borne ne peut pas etre null.");
        }
        if (borne.estRevendiquee()) {
            return borne.getProprietaire();
        }

        int capacite = borne.getCapaciteMax();
        List<Carte> cartesJ1 = borne.getCartesJoueur1();
        List<Carte> cartesJ2 = borne.getCartesJoueur2();

        boolean j1Complet = cartesJ1.size() >= capacite;
        boolean j2Complet = cartesJ2.size() >= capacite;

        // Cas 1 : aucun camp n'est complet -> impossible de revendiquer
        if (!j1Complet && !j2Complet) {
            return null;
        }

        // Cas 2 : les deux camps sont complets -> comparaison directe
        if (j1Complet && j2Complet) {
            Combinaison combJ1 = evaluerListeCartes(cartesJ1);
            Combinaison combJ2 = evaluerListeCartes(cartesJ2);
            int cmp = combJ1.compareTo(combJ2);
            if (cmp > 0) {
                return joueur1;
            }
            if (cmp < 0) {
                return joueur2;
            }
            // Égalité parfaite : le premier joueur à avoir complété son côté l'emporte
            Joueur premierComplet = borne.getPremierComplet();
            return (premierComplet != null) ? premierComplet : joueur1;
        }

        // Cas 3 : un seul camp est complet -> test de la preuve irréfutable
        int indexComplet = j1Complet ? 1 : 2;
        int indexIncomplet = j1Complet ? 2 : 1;
        Joueur joueurComplet = j1Complet ? joueur1 : joueur2;

        Combinaison combComplet = evaluer(borne, indexComplet);
        Combinaison meilleurePossibleAdversaire = calculerMeilleureCombinaisonPossible(
                borne, indexIncomplet, cartesVisibles);

        // Le joueur complet gagne uniquement s'il bat strictement
        // le meilleur scénario possible de l'adversaire
        if (combComplet.compareTo(meilleurePossibleAdversaire) > 0) {
            return joueurComplet;
        }
        return null;
    }

    /**
     * Évalue une liste de cartes (Clan + éventuelles troupes d'élite)
     * et retourne la meilleure Combinaison possible.
     */
    private Combinaison evaluerListeCartes(List<Carte> cartes) {
        List<Carte> valides = new ArrayList<>();
        for (Carte c : cartes) {
            if (c != null) {
                valides.add(c);
            }
        }
        if (valides.isEmpty()) {
            return new Combinaison(Combinaison.TypeCombinaison.SOMME, 0);
        }

        // Exploration récursive pour affecter au mieux les troupes d'élite (Joker, Espion, Porte-Bouclier)
        return evaluerRecursif(valides, 0, new ArrayList<>());
    }

    private Combinaison evaluerRecursif(List<Carte> cartes, int index, List<CarteConcrete> accumulateur) {
        if (index == cartes.size()) {
            return evaluerCartesConcretes(accumulateur);
        }

        Carte courante = cartes.get(index);
        List<CarteConcrete> interpretations = getInterpretationsPossibles(courante);

        Combinaison meilleure = null;
        for (CarteConcrete choix : interpretations) {
            accumulateur.add(choix);
            Combinaison candidate = evaluerRecursif(cartes, index + 1, accumulateur);
            accumulateur.remove(accumulateur.size() - 1);

            if (meilleure == null || candidate.compareTo(meilleure) > 0) {
                meilleure = candidate;
            }
        }
        return meilleure;
    }

    /**
     * Renvoie les couples (valeur, couleur) qu'une carte peut incarner :
     * - Carte Clan : 1 seul couple fixe.
     * - Troupe d'élite déjà configurée (valeur > 0 et couleur != null) : 1 seul couple fixe.
     * - Troupe d'élite non configurée : toutes les valeurs/couleurs autorisées par sa règle.
     */
    private List<CarteConcrete> getInterpretationsPossibles(Carte carte) {
        List<CarteConcrete> liste = new ArrayList<>();

        if (!carte.estTactique()) {
            liste.add(new CarteConcrete(carte.getValeur(), carte.getCouleur()));
            return liste;
        }

        // Si la carte tactique a déjà une valeur et une couleur affectées explicitement
        if (carte.getValeur() > 0 && carte.getCouleur() != null) {
            liste.add(new CarteConcrete(carte.getValeur(), carte.getCouleur()));
            return liste;
        }

        String nom = carte.getClass().getSimpleName().toLowerCase();
        if (nom.contains("joker")) {
            for (Couleur c : Couleur.values()) {
                for (int v = 1; v <= 9; v++) {
                    liste.add(new CarteConcrete(v, c));
                }
            }
        } else if (nom.contains("espion")) {
            for (Couleur c : Couleur.values()) {
                liste.add(new CarteConcrete(7, c));
            }
        } else if (nom.contains("bouclier")) {
            for (Couleur c : Couleur.values()) {
                for (int v = 1; v <= 3; v++) {
                    liste.add(new CarteConcrete(v, c));
                }
            }
        } else {
            // Sécurité pour toute autre carte tactique
            int v = Math.max(0, carte.getValeur());
            liste.add(new CarteConcrete(v, carte.getCouleur()));
        }
        return liste;
    }

    /**
     * Évalue une liste de cartes dont toutes les valeurs et couleurs sont fixées.
     */
    private Combinaison evaluerCartesConcretes(List<CarteConcrete> cartes) {
        int n = cartes.size();
        int somme = 0;
        List<Integer> valeurs = new ArrayList<>();

        for (CarteConcrete c : cartes) {
            somme += c.valeur;
            valeurs.add(c.valeur);
        }

        // Une figure (Suite Couleur, Brelan, Couleur, Suite, Somme) exige au moins 3 cartes
        if (n < 3) {
            return new Combinaison(Combinaison.TypeCombinaison.SOMME, somme);
        }

        boolean memeCouleur = verifierMemeCouleur(cartes);
        boolean brelan = verifierBrelan(valeurs);
        boolean suite = verifierSuite(valeurs);

        if (suite && memeCouleur) {
            return new Combinaison(Combinaison.TypeCombinaison.SUITE_COULEUR, somme);
        }
        if (brelan) {
            return new Combinaison(Combinaison.TypeCombinaison.BRELAN, somme);
        }
        if (memeCouleur) {
            return new Combinaison(Combinaison.TypeCombinaison.COULEUR, somme);
        }
        if (suite) {
            return new Combinaison(Combinaison.TypeCombinaison.SUITE, somme);
        }
        return new Combinaison(Combinaison.TypeCombinaison.SOMME, somme);
    }

    private boolean verifierMemeCouleur(List<CarteConcrete> cartes) {
        Couleur ref = cartes.get(0).couleur;
        if (ref == null) {
            return false;
        }
        for (int i = 1; i < cartes.size(); i++) {
            if (cartes.get(i).couleur != ref) {
                return false;
            }
        }
        return true;
    }

    private boolean verifierBrelan(List<Integer> valeurs) {
        int ref = valeurs.get(0);
        for (int i = 1; i < valeurs.size(); i++) {
            if (valeurs.get(i) != ref) {
                return false;
            }
        }
        return true;
    }

    private boolean verifierSuite(List<Integer> valeurs) {
        List<Integer> copie = new ArrayList<>(valeurs);
        Collections.sort(copie); // on trie pour s'assurer que les valeurs des cartes sont en ordre croissant
        for (int i = 1; i < copie.size(); i++) { //on parcourt la liste de valeurs à partir du second element pour le comparer au premier et de meme pour le 3eme
            if (copie.get(i) != copie.get(i - 1) + 1) { // si la valeur actuelle n'est pas égale à la valeur précédente + 1, ce n'est pas une suite
                return false;
            }
        }
        return true;
    }

    /**
     * Calcule la meilleure combinaison théorique que le joueur incomplet
     * peut encore former avec les cartes Clan non visibles (et 2 Jokers).
     */
    private Combinaison calculerMeilleureCombinaisonPossible(Borne borne, int indexJoueurIncomplet, List<Carte> cartesVisibles) {

        List<Carte> dejaPosees = new ArrayList<>(getCartesCamp(borne, indexJoueurIncomplet)); // on initialise les carte deja posées avec les cartes du joueur incomplet
        int placesRestantes = borne.getCapaciteMax() - dejaPosees.size(); // on calcule le nombre de places restantes pour le joueur incomplet
        if (placesRestantes <= 0) { // le nombre de places restantes est inférieur ou égal à 0, on retourne la combinaison évaluée des cartes déjà posées
            return evaluerListeCartes(dejaPosees);
        }

        List<CarteConcrete> poolDisponible = getCartesClanDisponibles(cartesVisibles); // Dans le cas ou il reste des places, on récupère les cartes clan disponibles pour le joueur incomplet
        int nbJokersMax = Math.min(placesRestantes, 2); // on recupere le nombre de jokers maximum vis a vis du nombre de places restantes (on definit un maximum de 2 jokers pour s'assurer que le joueur adverse est capable de battre le joueur incomplet)
        for (int j = 0; j < nbJokersMax; j++) {
            for (Couleur c : Couleur.values()) {
                for (int v = 1; v <= 9; v++) {
                    poolDisponible.add(new CarteConcrete(v, c)); // on ajoute toutes les combinaisons possibles de valeur et couleur pour les 2 jokers
                }
            }
        }

        return chercherMeilleurComplement(dejaPosees, poolDisponible, 0, placesRestantes);
    }

    private Combinaison chercherMeilleurComplement(List<Carte> base, List<CarteConcrete> pool, int indexDepart, int restantAChoisir) {

        if (restantAChoisir == 0) { // Aucune place restante a remplir
            return evaluerListeCartes(base); // on évalue la combinaison des cartes déjà posées
        }

        Combinaison meilleure = new Combinaison(Combinaison.TypeCombinaison.SOMME, 0); // on intialise la meilleure combinaison au depart comme etant une combinaison de somme avec une valeur de 0 pour avoir un point de comparaison
        for (int i = indexDepart; i <= pool.size() - restantAChoisir; i++) { // on parcourt les cartes disponibles dans le pool en en comptant pas la carte i choisie pour ne pas depasser le nombre de cartes restantes à choisir
            CarteConcrete candidate = pool.get(i); // on récupère la carte candidate à l'index i
            // Évite de tester deux fois exactement le même couple (valeur, couleur) au même niveau
            if (i > indexDepart && candidate.equals(pool.get(i - 1))) { // la carte candidate est identique a la precedente
                continue; // on passe a l'iteration suivante
            }
            base.add(new carteClanSimulee(candidate.couleur, candidate.valeur));
            Combinaison res = chercherMeilleurComplement(base, pool, i + 1, restantAChoisir - 1);
            base.remove(base.size() - 1);

            if (res.compareTo(meilleure) > 0) {
                meilleure = res;
            }
        }
        return meilleure;
    }

    private List<CarteConcrete> getCartesClanDisponibles(List<Carte> cartesVisibles) {
        List<CarteConcrete> toutes = new ArrayList<>();
        for (Couleur c : Couleur.values()) {
            for (int v = 1; v <= 9; v++) {
                toutes.add(new CarteConcrete(v, c));
            }
        }
        if (cartesVisibles != null) {
            for (Carte visible : cartesVisibles) {
                if (visible != null && !visible.estTactique()) {
                    toutes.remove(new CarteConcrete(visible.getValeur(), visible.getCouleur()));
                }
            }
        }
        // Tri décroissant par valeur pour trouver rapidement les plus fortes combinaisons
        toutes.sort((a, b) -> Integer.compare(b.valeur, a.valeur));
        return toutes;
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

    /*
     On creer une classe interne CarteConcrete pour représenter une carte avec une valeur et une couleur fixes, ce qui est utile pour l'évaluation des combinaisons.
     */
    private static final class CarteConcrete {
        final int valeur;
        final Couleur couleur;

        CarteConcrete(int valeur, Couleur couleur) { // on definit le constructeur de la classe CarteConcrete qui prend en parametre une valeur et une couleur
            this.valeur = valeur;
            this.couleur = couleur;
        }

        @Override
        public boolean equals(Object o) { // on redéfinit la méthode equals pour comparer deux objets CarteConcrete
            if (this == o) return true; //la carte est égale à elle-même
            if (!(o instanceof CarteConcrete)) return false; //la carte n'est pas une instance de CarteConcrete
            CarteConcrete that = (CarteConcrete) o; // on cast l'objet o en CarteConcrete
            return valeur == that.valeur && couleur == that.couleur; // on compare la valeur et la couleur des deux cartes
        }

        @Override
        public int hashCode() { // on redéfinit la méthode hashCode pour générer un code de hachage unique pour chaque carte
            return 31 * valeur + (couleur != null ? couleur.hashCode() : 0); // on calcule le code de hachage en multipliant la valeur par 31 et en ajoutant le code de hachage de la couleur (ou 0 si la couleur est nulle)
        }
    }

    /**
     * Carte factice utilisée uniquement en mémoire pendant la simulation
     * de preuve irréfutable.
     */
    private static final class carteClanSimulee extends Carte {
        private static final long serialVersionUID = 1L;

        carteClanSimulee(Couleur couleur, int valeur) {
            super(couleur, valeur);
        }

        @Override
        public boolean estTactique() {
            return false;
        }
    }
}