package modele.plateau;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modele.cartes.CapaciteTactique;
import modele.cartes.Carte;
import modele.cartes.Couleur;
import modele.cartes.Tactique;
import modele.joueurs.Joueur;
import modele.partie.Parametre;

/**
 * Évalue une borne selon les règles classiques de Schotten Totten
 */
public class EvaluateurClassique implements VisiteurBorne, Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Calcule la meilleure combinaison d'un joueur sur une borne
     * @param borne borne à évaluer
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return combinaison obtenue
     */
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

    /**
     * Détermine si une borne peut être gagnée et retourne son vainqueur
     * @param borne borne à vérifier
     * @param joueur1 premier joueur
     * @param joueur2 deuxième joueur
     * @param cartesVisibles cartes déjà visibles sur le plateau
     * @return joueur gagnant ou null si personne ne peut encore revendiquer
     */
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

        // Aucun côté n'est plein
        if (!j1Complet && !j2Complet) {
            return null;
        }

        // Les deux côtés sont pleins on compare les deux mains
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
            // En cas d'égalité celui qui a fini en premier gagne
            Joueur premierComplet = borne.getPremierComplet();
            return (premierComplet != null) ? premierComplet : joueur1;
        }

        // Un seul côté est plein on teste la preuve irréfutable
        int indexComplet = j1Complet ? 1 : 2;
        int indexIncomplet = j1Complet ? 2 : 1;
        Joueur joueurComplet = j1Complet ? joueur1 : joueur2;

        Combinaison combComplet = evaluer(borne, indexComplet);
        boolean completEstPremier = joueurComplet.equals(borne.getPremierComplet());

        if (!adversairePeutBattre(borne, indexIncomplet, cartesVisibles, combComplet, completEstPremier)) {
            return joueurComplet;
        }
        return null;
    }

    // Cherche la meilleure combinaison possible avec les troupes d'élite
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

    // Donne toutes les valeurs et couleurs possibles pour une carte
    private List<CarteConcrete> getInterpretationsPossibles(Carte carte) {
        List<CarteConcrete> liste = new ArrayList<>();

        if (!carte.estTactique()) {
            liste.add(new CarteConcrete(carte.getValeur(), carte.getCouleur()));
            return liste;
        }

        if (carte.getValeur() > 0 && carte.getCouleur() != null) {
            liste.add(new CarteConcrete(carte.getValeur(), carte.getCouleur()));
            return liste;
        }

        if (carte instanceof Tactique t) {
            switch (t.getCapacite()) {
                case JOKER:
                    for (Couleur c : Couleur.values()) {
                        for (int v = 1; v <= 9; v++) {
                            liste.add(new CarteConcrete(v, c));
                        }
                    }
                    return liste;
                case ESPION:
                    for (Couleur c : Couleur.values()) {
                        liste.add(new CarteConcrete(7, c));
                    }
                    return liste;
                case PORTE_BOUCLIER:
                    for (Couleur c : Couleur.values()) {
                        for (int v = 1; v <= 3; v++) {
                            liste.add(new CarteConcrete(v, c));
                        }
                    }
                    return liste;
                case CHAMPION:
                    for (Couleur c : Couleur.values()) {
                        for (int v = 8; v <= 9; v++) {
                            liste.add(new CarteConcrete(v, c));
                        }
                    }
                    return liste;
                default:
                    int v = Math.max(0, carte.getValeur());
                    liste.add(new CarteConcrete(v, carte.getCouleur()));
                    return liste;
            }
        }

        int v = Math.max(0, carte.getValeur());
        liste.add(new CarteConcrete(v, carte.getCouleur()));
        return liste;
    }

    private Combinaison evaluerCartesConcretes(List<CarteConcrete> cartes) {
        int n = cartes.size();
        int somme = 0;
        List<Integer> valeurs = new ArrayList<>();

        for (CarteConcrete c : cartes) {
            somme += c.valeur;
            valeurs.add(c.valeur);
        }

        // Il faut au moins 3 cartes pour faire une figure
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
        Collections.sort(copie);
        for (int i = 1; i < copie.size(); i++) {
            if (copie.get(i) != copie.get(i - 1) + 1) {
                return false;
            }
        }
        return true;
    }

    // Vérifie avec arrêt anticipé si l'adversaire peut encore battre la combinaison cible
    private boolean adversairePeutBattre(Borne borne, int indexJoueurIncomplet, List<Carte> cartesVisibles,
                                         Combinaison cible, boolean completEstPremier) {
        int capacite = borne.getCapaciteMax();
        int sommeMaxSuite = capacite * 9 - (capacite * (capacite - 1)) / 2;
        if (cible.getType() == Combinaison.TypeCombinaison.SUITE_COULEUR
                && cible.getSomme() == sommeMaxSuite
                && completEstPremier) {
            return false;
        }

        List<Carte> dejaPosees = new ArrayList<>(getCartesCamp(borne, indexJoueurIncomplet));
        int placesRestantes = capacite - dejaPosees.size();
        if (placesRestantes <= 0) {
            Combinaison actuelle = evaluerListeCartes(dejaPosees);
            return estMeilleureOuEgaliteGagnante(actuelle, cible, completEstPremier);
        }

        List<Carte> poolDisponible = new ArrayList<>();
        for (CarteConcrete cc : getCartesClanDisponibles(cartesVisibles)) {
            poolDisponible.add(new CarteClanSimulee(cc.couleur, cc.valeur));
        }

        Parametre param = Parametre.getParametre();
        int indexInsertionTactique = 0;
        if (param.estVarianteActive()) {
            if (!contientJoker(dejaPosees) && compterTactiqueVisible(cartesVisibles, CapaciteTactique.JOKER) < 2) {
                poolDisponible.add(indexInsertionTactique++, new Tactique(CapaciteTactique.JOKER));
            }
            if (compterTactiqueVisible(cartesVisibles, CapaciteTactique.ESPION) == 0) {
                poolDisponible.add(new Tactique(CapaciteTactique.ESPION));
            }
            if (compterTactiqueVisible(cartesVisibles, CapaciteTactique.PORTE_BOUCLIER) == 0) {
                poolDisponible.add(new Tactique(CapaciteTactique.PORTE_BOUCLIER));
            }
        }
        if (param.estExtensionActive()) {
            if (compterTactiqueVisible(cartesVisibles, CapaciteTactique.CHAMPION) == 0) {
                poolDisponible.add(indexInsertionTactique, new Tactique(CapaciteTactique.CHAMPION));
            }
        }

        return chercherComplementGagnant(dejaPosees, poolDisponible, 0, placesRestantes, capacite, cible, completEstPremier);
    }

    private boolean chercherComplementGagnant(List<Carte> base, List<Carte> pool, int indexDepart,
                                            int restantAChoisir, int capacite, Combinaison cible, boolean completEstPremier) {
        if (!peutEncoreAtteindreType(base, capacite, cible)) {
            return false;
        }
        if (restantAChoisir == 0) {
            Combinaison candidate = evaluerListeCartes(base);
            return estMeilleureOuEgaliteGagnante(candidate, cible, completEstPremier);
        }

        for (int i = indexDepart; i <= pool.size() - restantAChoisir; i++) {
            Carte candidate = pool.get(i);
            if (i > indexDepart && candidate.equals(pool.get(i - 1))) {
                continue;
            }
            base.add(candidate);
            boolean gagne = chercherComplementGagnant(base, pool, i + 1, restantAChoisir - 1, capacite, cible, completEstPremier);
            base.remove(base.size() - 1);
            if (gagne) {
                return true;
            }
        }
        return false;
    }

    private boolean peutEncoreAtteindreType(List<Carte> base, int capacite, Combinaison cible) {
        boolean memeCouleurPossible = true;
        boolean memeValeurPossible = true;
        boolean sansDoublon = true;
        Couleur refCouleur = null;
        int refValeur = -1;
        int minVal = Integer.MAX_VALUE;
        int maxVal = Integer.MIN_VALUE;

        for (int i = 0; i < base.size(); i++) {
            Carte c = base.get(i);
            if (c == null || c.estTactique()) {
                continue;
            }
            Couleur coul = c.getCouleur();
            int val = c.getValeur();
            if (refCouleur == null) {
                refCouleur = coul;
            } else if (coul != refCouleur) {
                memeCouleurPossible = false;
            }
            if (refValeur == -1) {
                refValeur = val;
            } else if (val != refValeur) {
                memeValeurPossible = false;
            }
            if (val > 0) {
                if (val < minVal) minVal = val;
                if (val > maxVal) maxVal = val;
                for (int j = i + 1; j < base.size(); j++) {
                    Carte c2 = base.get(j);
                    if (c2 != null && !c2.estTactique() && c2.getValeur() == val) {
                        sansDoublon = false;
                        break;
                    }
                }
            }
        }

        boolean suiteCouleurPossible = memeCouleurPossible && sansDoublon
                && (minVal == Integer.MAX_VALUE || (maxVal - minVal) < capacite);
        boolean brelanPossible = memeValeurPossible;
        boolean couleurPossible = memeCouleurPossible;
        boolean suitePossible = sansDoublon
                && (minVal == Integer.MAX_VALUE || (maxVal - minVal) < capacite);

        switch (cible.getType()) {
            case SUITE_COULEUR:
                return suiteCouleurPossible;
            case BRELAN:
                return suiteCouleurPossible || brelanPossible;
            case COULEUR:
                return suiteCouleurPossible || brelanPossible || couleurPossible;
            case SUITE:
                return suiteCouleurPossible || brelanPossible || couleurPossible || suitePossible;
            default:
                return true;
        }
    }

    private boolean estMeilleureOuEgaliteGagnante(Combinaison candidate, Combinaison cible, boolean completEstPremier) {
        int cmp = candidate.compareTo(cible);
        return cmp > 0 || (cmp == 0 && !completEstPremier);
    }

    private boolean contientJoker(List<Carte> cartes) {
        for (Carte c : cartes) {
            if (c instanceof Tactique t && t.getCapacite() == CapaciteTactique.JOKER) {
                return true;
            }
        }
        return false;
    }

    private int compterTactiqueVisible(List<Carte> cartesVisibles, CapaciteTactique capacite) {
        int nb = 0;
        if (cartesVisibles != null) {
            for (Carte c : cartesVisibles) {
                if (c instanceof Tactique t && t.getCapacite() == capacite) {
                    nb++;
                }
            }
        }
        return nb;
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
        // Tri décroissant pour tester les cartes fortes en premier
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

    private static final class CarteConcrete {
        final int valeur;
        final Couleur couleur;

        CarteConcrete(int valeur, Couleur couleur) {
            this.valeur = valeur;
            this.couleur = couleur;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CarteConcrete)) return false;
            CarteConcrete that = (CarteConcrete) o;
            return valeur == that.valeur && couleur == that.couleur;
        }

        @Override
        public int hashCode() {
            return 31 * valeur + (couleur != null ? couleur.hashCode() : 0);
        }
    }

    private static final class CarteClanSimulee extends Carte {
        private static final long serialVersionUID = 1L;

        CarteClanSimulee(Couleur couleur, int valeur) {
            super(couleur, valeur);
        }

        @Override
        public boolean estTactique() {
            return false;
        }
    }
}