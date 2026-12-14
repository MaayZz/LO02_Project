import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gère le déroulement d'une manche (tours, cartes jouées, revendications et victoire)
 */
public class Manche implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Joueur joueur1;
    private final Joueur joueur2;
    private final Plateau plateau;
    private final Pioche piocheClan;
    private final Pioche piocheTactique;

    private VisiteurBorne evaluateurActif;
    private int indexJoueurCourant;
    private Joueur vainqueur;
    private List<String> evenementsDernierTour;
    private transient boolean sortieDemandee;

    /**
     * Initialise une nouvelle manche avec les deux joueurs, le plateau et les pioches
     * @param joueur1 premier joueur
     * @param joueur2 deuxième joueur
     * @param plateau plateau de 9 bornes
     * @param piocheClan pioche des cartes Clan
     * @param piocheTactique pioche des cartes Tactiques
     * @param evaluateurInitial évaluateur de départ
     * @param premierJoueur numéro du joueur qui commence (1 ou 2)
     */
    public Manche(Joueur joueur1, Joueur joueur2, Plateau plateau,
                  Pioche piocheClan, Pioche piocheTactique,
                  VisiteurBorne evaluateurInitial, int premierJoueur) {
        if (joueur1 == null || joueur2 == null || plateau == null
                || piocheClan == null || piocheTactique == null || evaluateurInitial == null) {
            throw new IllegalArgumentException("Aucun paramètre de la manche ne peut être null.");
        }
        if (premierJoueur != 1 && premierJoueur != 2) {
            throw new IllegalArgumentException("Le premier joueur doit être 1 ou 2.");
        }
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
        this.plateau = plateau;
        this.piocheClan = piocheClan;
        this.piocheTactique = piocheTactique;
        this.evaluateurActif = evaluateurInitial;
        this.indexJoueurCourant = premierJoueur;
        this.vainqueur = null;
        this.evenementsDernierTour = new ArrayList<>();
        this.sortieDemandee = false;
    }

    /**
     * Distribue les cartes de départ dans les mains des deux joueurs
     * @param nbCartesInitiales nombre de cartes par joueur (6 ou 7)
     */
    public void initialiserMains(int nbCartesInitiales) {
        for (int i = 0; i < nbCartesInitiales; i++) {
            if (!piocheClan.estVide()) {
                joueur1.ajouterCarte(piocheClan.piocher());
            }
            if (!piocheClan.estVide()) {
                joueur2.ajouterCarte(piocheClan.piocher());
            }
        }
    }

    /**
     * Joue un tour complet pour le joueur courant
     * @return true si la manche est terminée à la fin du tour
     */
    public boolean jouerTour() {
        if (estTerminee()) {
            return true;
        }

        getEvenementsModifiables().clear();
        this.sortieDemandee = false;

        Joueur joueurActif = getJoueurCourant();
        Joueur adversaire = getAdversaire();

        if (!aUneBorneDisponible(indexJoueurCourant) && !joueurActif.getMain().contientCarteClan()) {
            getEvenementsModifiables().add(joueurActif.getNom() + " passe son tour.");
            indexJoueurCourant = (indexJoueurCourant == 1) ? 2 : 1;
            return false;
        }

        // Choix et vérification de la carte
        Carte carteChoisie = choisirCarteValide(joueurActif, adversaire);
        if (sortieDemandee) {
            return false;
        }

        // Retrait de la main et pose sur le plateau
        if (carteChoisie != null) {
            if (!joueurActif.retirerCarte(carteChoisie)) {
                throw new IllegalStateException(
                        "La carte choisie n'est pas présente dans la main de " + joueurActif.getNom());
            }

            if (!carteChoisie.estTactique()) {
                poserCarteClan(joueurActif, carteChoisie);
            } else {
                jouerCarteTactique(joueurActif, adversaire, (Tactique) carteChoisie);
            }
        } else {
            getEvenementsModifiables().add(joueurActif.getNom() + " passe son tour.");
        }

        // Vérification des bornes et de la victoire
        verifierRevendications();

        this.vainqueur = plateau.determinerVainqueur(joueur1, joueur2);
        if (this.vainqueur != null) {
            return true;
        }

        // Pioche en fin de tour puis changement de joueur
        piocherCarteFinDeTour(joueurActif);

        indexJoueurCourant = (indexJoueurCourant == 1) ? 2 : 1;
        return false;
    }

    private Carte choisirCarteValide(Joueur joueurActif, Joueur adversaire) {
        while (true) {
            Carte carteChoisie = joueurActif.choisirCarte(plateau, indexJoueurCourant);
            if (carteChoisie == null) {
                if (joueurActif instanceof Physique) {
                    this.sortieDemandee = true;
                    return null;
                }
                throw new IllegalStateException("Le joueur " + joueurActif.getNom() + " n'a retourné aucune carte.");
            }

            String erreur = verifierCarteJouable(joueurActif, adversaire, carteChoisie);
            if (erreur == null) {
                return carteChoisie;
            }

            if (joueurActif instanceof Physique p) {
                p.getVue().afficherErreur(erreur);
            } else {
                Carte repli = trouverCarteRepli(joueurActif, adversaire);
                return repli;
            }
        }
    }

    private String verifierCarteJouable(Joueur joueurActif, Joueur adversaire, Carte carte) {
        if (!carte.estTactique()) {
            if (!aUneBorneDisponible(indexJoueurCourant)) {
                return "Toutes vos bornes libres sont deja pleines.";
            }
            return null;
        }
        if (!joueurActif.peutJouerTactique(adversaire)) {
            return "Vous ne pouvez pas jouer plus d'une carte Tactique d'avance sur votre adversaire.";
        }
        Tactique t = (Tactique) carte;
        if (t.getCapacite() == CapaciteTactique.JOKER && joueurActif.aPoseJoker()) {
            return "Vous avez deja pose un Joker sur votre cote de la frontiere.";
        }
        if ((t.estTroupeElite() || t.getCapacite() == CapaciteTactique.COMBAT_DE_BOUE)
                && !aUneBorneDisponible(indexJoueurCourant)) {
            return "Aucune borne disponible pour jouer cette carte Tactique.";
        }
        return null;
    }

    private Carte trouverCarteRepli(Joueur joueurActif, Joueur adversaire) {
        for (Carte c : joueurActif.getMain().getCartes()) {
            if (verifierCarteJouable(joueurActif, adversaire, c) == null) {
                return c;
            }
        }
        return null;
    }

    private boolean aUneBorneDisponible(int indexJoueur) {
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee() && !borne.estCompletPour(indexJoueur)) {
                return true;
            }
        }
        return false;
    }

    private void poserCarteClan(Joueur joueurActif, Carte carte) {
        int numeroBorne = joueurActif.choisirBorne(plateau, carte, indexJoueurCourant);
        Borne borne = plateau.getBorne(numeroBorne);

        borne.ajouterCarte(indexJoueurCourant, carte);
        if (borne.estCompletPour(indexJoueurCourant)) {
            borne.enregistrerPremierComplet(joueurActif);
        }
        getEvenementsModifiables().add(
                joueurActif.getNom() + " pose " + carte + " sur la borne " + numeroBorne + ".");
    }

    // Pose une troupe d'élite ou applique l'effet d'une carte Tactique
    private void jouerCarteTactique(Joueur joueurActif, Joueur adversaire, Tactique carteTactique) {
        joueurActif.incrementerNbTactiquesJouees();
        CapaciteTactique capacite = carteTactique.getCapacite();

        if (carteTactique.estTroupeElite()) {
            int numeroBorne = joueurActif.choisirBorne(plateau, carteTactique, indexJoueurCourant);
            Borne borne = plateau.getBorne(numeroBorne);
            borne.ajouterCarte(indexJoueurCourant, carteTactique);

            if (capacite == CapaciteTactique.JOKER) {
                joueurActif.setAPoseJoker(true);
            }
            if (borne.estCompletPour(indexJoueurCourant)) {
                borne.enregistrerPremierComplet(joueurActif);
            }
            getEvenementsModifiables().add(
                    joueurActif.getNom() + " pose " + carteTactique + " sur la borne " + numeroBorne + ".");
            return;
        }

        switch (capacite) {
            case COLIN_MAILLARD:
                this.evaluateurActif = new EvaluateurColinMaillard();
                getEvenementsModifiables().add(
                        joueurActif.getNom() + " active Colin-Maillard (somme des valeurs uniquement).");
                break;

            case COMBAT_DE_BOUE: {
                int numeroBorne = joueurActif.choisirBorne(plateau, carteTactique, indexJoueurCourant);
                plateau.getBorne(numeroBorne).activerCombatDeBoue();
                getEvenementsModifiables().add(
                        joueurActif.getNom() + " pose Combat de Boue sur la borne " + numeroBorne + ".");
                break;
            }

            case CHASSEUR_DE_TETE:
                appliquerChasseurDeTete(joueurActif);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Chasseur de Tete.");
                break;

            case STRATEGE:
                appliquerStratege(joueurActif);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Stratege.");
                break;

            case BANSHEE:
                appliquerBanshee(adversaire);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Banshee.");
                break;

            case TRAITRE:
                appliquerTraitre(joueurActif, adversaire);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Traitre.");
                break;

            default:
                throw new IllegalStateException("Capacité tactique non gérée : " + capacite);
        }
    }

    private void appliquerChasseurDeTete(Joueur joueurActif) {
        List<Carte> piochees = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Carte c = !piocheClan.estVide() ? piocheClan.piocher() : piocheTactique.piocher();
            if (c != null) {
                joueurActif.ajouterCarte(c);
                piochees.add(c);
            }
        }
        int aRemettre = Math.min(2, piochees.size());
        for (int i = 0; i < aRemettre; i++) {
            Carte carteARemettre = piochees.get(piochees.size() - 1 - i);
            if (joueurActif.retirerCarte(carteARemettre)) {
                if (carteARemettre.estTactique()) {
                    piocheTactique.remettreDessous(carteARemettre);
                } else {
                    piocheClan.remettreDessous(carteARemettre);
                }
            }
        }
    }

    private void appliquerStratege(Joueur joueurActif) {
        for (Borne source : plateau.getBornes()) {
            if (!source.estRevendiquee()) {
                List<Carte> campSource = getListeModifiableCamp(source, indexJoueurCourant);
                if (!campSource.isEmpty()) {
                    Carte carteADeplacer = campSource.remove(campSource.size() - 1);
                    for (Borne cible : plateau.getBornes()) {
                        if (cible != source && !cible.estRevendiquee()) {
                            List<Carte> campCible = getListeModifiableCamp(cible, indexJoueurCourant);
                            if (campCible.size() < cible.getCapaciteMax()) {
                                campCible.add(carteADeplacer);
                                if (cible.estCompletPour(indexJoueurCourant)) {
                                    cible.enregistrerPremierComplet(joueurActif);
                                }
                                return;
                            }
                        }
                    }
                    // Si aucune borne cible n'est libre la carte est défaussée
                    return;
                }
            }
        }
    }

    private void appliquerBanshee(Joueur adversaire) {
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()) {
                List<Carte> campAdverse = getListeModifiableCamp(borne, indexAdversaire);
                if (!campAdverse.isEmpty()) {
                    campAdverse.remove(campAdverse.size() - 1);
                    return;
                }
            }
        }
    }

    private void appliquerTraitre(Joueur joueurActif, Joueur adversaire) {
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        for (Borne source : plateau.getBornes()) {
            if (!source.estRevendiquee()) {
                List<Carte> campAdverse = getListeModifiableCamp(source, indexAdversaire);
                for (int i = campAdverse.size() - 1; i >= 0; i--) {
                    Carte carte = campAdverse.get(i);
                    if (!carte.estTactique()) {
                        for (Borne cible : plateau.getBornes()) {
                            if (!cible.estRevendiquee()) {
                                List<Carte> campActif = getListeModifiableCamp(cible, indexJoueurCourant);
                                if (campActif.size() < cible.getCapaciteMax()) {
                                    campAdverse.remove(i);
                                    campActif.add(carte);
                                    if (cible.estCompletPour(indexJoueurCourant)) {
                                        cible.enregistrerPremierComplet(joueurActif);
                                    }
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Accède à la liste des cartes d'un camp pour pouvoir déplacer ou retirer une carte
    @SuppressWarnings("unchecked")
    private List<Carte> getListeModifiableCamp(Borne borne, int indexJoueur) {
        try {
            String nomChamp = (indexJoueur == 1) ? "cartesJoueur1" : "cartesJoueur2";
            Field champ = Borne.class.getDeclaredField(nomChamp);
            champ.setAccessible(true);
            return (List<Carte>) champ.get(borne);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Impossible d'accéder aux cartes de la borne.", e);
        }
    }

    private void verifierRevendications() {
        List<Carte> cartesVisibles = plateau.getToutesLesCartesVisibles();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()) {
                Joueur gagnantBorne = evaluateurActif.determinerGagnant(
                        borne, joueur1, joueur2, cartesVisibles);
                if (gagnantBorne != null) {
                    borne.revendiquer(gagnantBorne);
                    getEvenementsModifiables().add(
                            "Borne " + borne.getNumero() + " revendiquee par " + gagnantBorne.getNom() + " !");
                }
            }
        }
    }

    private void piocherCarteFinDeTour(Joueur joueurActif) {
        Carte piochee = !piocheClan.estVide() ? piocheClan.piocher() : piocheTactique.piocher();
        if (piochee != null) {
            joueurActif.ajouterCarte(piochee);
        }
    }

    /**
     * Retourne le joueur dont c'est le tour
     * @return joueur actif
     */
    public Joueur getJoueurCourant() {
        return (indexJoueurCourant == 1) ? joueur1 : joueur2;
    }

    /**
     * Retourne l'adversaire du joueur actif
     * @return joueur adverse
     */
    public Joueur getAdversaire() {
        return (indexJoueurCourant == 1) ? joueur2 : joueur1;
    }

    /**
     * Retourne l'indice du joueur courant
     * @return 1 ou 2
     */
    public int getIndexJoueurCourant() {
        return indexJoueurCourant;
    }

    /**
     * Retourne l'évaluateur de bornes utilisé actuellement
     * @return évaluateur actif
     */
    public VisiteurBorne getEvaluateurActif() {
        return evaluateurActif;
    }

    /**
     * Indique si un joueur a gagné la manche
     * @return true si la manche est terminée
     */
    public boolean estTerminee() {
        return vainqueur != null;
    }

    /**
     * Retourne le vainqueur de la manche
     * @return gagnant ou null si la manche continue
     */
    public Joueur getVainqueur() {
        return vainqueur;
    }

    /**
     * Retourne le plateau de la manche
     * @return plateau de 9 bornes
     */
    public Plateau getPlateau() {
        return plateau;
    }

    /**
     * Retourne la pioche des cartes Clan
     * @return pioche Clan
     */
    public Pioche getPiocheClan() {
        return piocheClan;
    }

    /**
     * Retourne la pioche des cartes Tactiques
     * @return pioche Tactique
     */
    public Pioche getPiocheTactique() {
        return piocheTactique;
    }

    /**
     * Indique si le joueur humain a demandé à quitter pendant ce tour
     * @return true si sortie demandée
     */
    public boolean estSortieDemandee() {
        return sortieDemandee;
    }

    /**
     * Remet à zéro l'indicateur de sortie après traitement
     */
    public void reinitialiserSortieDemandee() {
        this.sortieDemandee = false;
    }

    /**
     * Retourne la liste des actions marquantes du dernier tour
     * @return liste des messages du tour
     */
    public List<String> getEvenementsDernierTour() {
        return Collections.unmodifiableList(getEvenementsModifiables());
    }

    private List<String> getEvenementsModifiables() {
        if (this.evenementsDernierTour == null) {
            this.evenementsDernierTour = new ArrayList<>();
        }
        return this.evenementsDernierTour;
    }
}