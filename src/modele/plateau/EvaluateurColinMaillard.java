package modele.plateau;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modele.cartes.CapaciteTactique;
import modele.cartes.Carte;
import modele.cartes.Couleur;
import modele.cartes.Tactique;
import modele.joueurs.Joueur;
import modele.partie.Parametre;

/**
 * Évalue une borne en mode Colin-Maillard (uniquement la somme des cartes)
 */
public class EvaluateurColinMaillard implements VisiteurBorne, Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * Additionne les valeurs des cartes d'un joueur sur la borne
     * @param borne borne à évaluer
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return combinaison de type SOMME
     */
    @Override
    public Combinaison evaluer(Borne borne, int indexJoueur) {
        if (borne == null) {
            throw new IllegalArgumentException("La borne ne peut pas etre null.");
        }
        List<Carte> cartesCamp = getCartesCamp(borne, indexJoueur);
        int somme = 0;
        for (Carte carte : cartesCamp) {
            if (carte != null) {
                somme += getValeurEffective(carte);
            }
        }
        return new Combinaison(Combinaison.TypeCombinaison.SOMME, somme);
    }

    /**
     * Retourne la valeur maximale utilisable d'une carte en mode Colin-Maillard
     * @param carte carte à évaluer
     * @return valeur effective de la carte
     */
    private int getValeurEffective(Carte carte) {
        if (!carte.estTactique()) {
            return carte.getValeur();
        }
        if (carte.getValeur() > 0) {
            return carte.getValeur();
        }
        if (carte instanceof Tactique t) {
            switch (t.getCapacite()) {
                case JOKER:
                case CHAMPION:
                    return 9;
                case ESPION:
                    return 7;
                case PORTE_BOUCLIER:
                    return 3;
                default:
                    return 0;
            }
        }
        return 0;
    }

    /**
     * Détermine le gagnant en comparant les sommes (avec preuve irréfutable si un côté est incomplet)
     * @param borne borne concernée
     * @param joueur1 premier joueur
     * @param joueur2 deuxième joueur
     * @param cartesVisibles cartes déjà posées sur le plateau
     * @return joueur gagnant ou null
     */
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

        // Si les deux côtés sont pleins on compare les sommes directement
        if (complet1 && complet2) {
            Combinaison comb1 = evaluer(borne, 1);
            Combinaison comb2 = evaluer(borne, 2);
            int cmp = comb1.compareTo(comb2);
            if (cmp > 0) {
                return joueur1;
            }
            if (cmp < 0) {
                return joueur2;
            }
            return (borne.getPremierComplet() != null) ? borne.getPremierComplet() : joueur1;
        }

        // Si un seul côté est plein on vérifie si l'adversaire peut encore dépasser la somme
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
        List<Carte> campCible = getCartesCamp(borne, indexJoueurCible);
        int placesRestantes = borne.getCapaciteMax() - campCible.size();
        if (placesRestantes <= 0) {
            return sommeActuelle;
        }

        List<Integer> valeursDisponibles = getValeursClanDisponibles(cartesVisibles);
        Parametre param = Parametre.getParametre();
        if (param.estVarianteActive()) {
            boolean dejaJoker = false;
            for (Carte c : campCible) {
                if (c instanceof Tactique t && t.getCapacite() == CapaciteTactique.JOKER) {
                    dejaJoker = true;
                    break;
                }
            }
            if (!dejaJoker && compterTactiqueVisible(cartesVisibles, CapaciteTactique.JOKER) < 2) {
                valeursDisponibles.add(9);
            }
            if (compterTactiqueVisible(cartesVisibles, CapaciteTactique.ESPION) == 0) {
                valeursDisponibles.add(7);
            }
            if (compterTactiqueVisible(cartesVisibles, CapaciteTactique.PORTE_BOUCLIER) == 0) {
                valeursDisponibles.add(3);
            }
        }
        if (param.estExtensionActive()) {
            if (compterTactiqueVisible(cartesVisibles, CapaciteTactique.CHAMPION) == 0) {
                valeursDisponibles.add(9);
            }
        }
        valeursDisponibles.sort(Comparator.reverseOrder());

        int ajoutMax = 0;
        int nbPris = Math.min(placesRestantes, valeursDisponibles.size());
        for (int i = 0; i < nbPris; i++) {
            ajoutMax += valeursDisponibles.get(i);
        }
        // Si il manque des valeurs on complète avec 9 pour ne jamais sous-estimer
        if (nbPris < placesRestantes) {
            ajoutMax += (placesRestantes - nbPris) * 9;
        }
        return sommeActuelle + ajoutMax;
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

    private List<Integer> getValeursClanDisponibles(List<Carte> cartesVisibles) {
        List<Integer> toutesValeurs = new ArrayList<>();
        for (int i= 0; i < Couleur.values().length; i++) {
            for (int v = 1; v <= 9; v++) {
                toutesValeurs.add(v);
            }
        }
        if (cartesVisibles != null) {
            for (Carte visible : cartesVisibles) {
                if (visible != null && !visible.estTactique()) { 
                    toutesValeurs.remove(Integer.valueOf(visible.getValeur()));
                }
            }
        }
        return toutesValeurs;
    }
}