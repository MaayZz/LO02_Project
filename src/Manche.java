import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gère le déroulement complet d'une manche de Schotten Totten :
 * tours de jeu, pose de cartes Clan et Tactiques, revendications de bornes et victoire.
 */
public class Manche implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Joueur joueur1;
    private final Joueur joueur2;
    private final Plateau plateau;
    private final Pioche piocheClan;
    private final Pioche piocheTactique;

    private VisiteurBorne evaluateurActif; // Évaluateur de bornes actuellement utilisé (peut changer avec certaines cartes Tactiques)
    private int indexJoueurCourant; // 1 pour joueur1, 2 pour joueur2
    private Joueur vainqueur; // null si la manche n'est pas encore terminée, sinon le joueur qui a gagné
    private List<String> evenementsDernierTour;
    private transient boolean sortieDemandee;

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
     * Initialise une nouvelle manche en distribuant les mains de départ
     * (6 cartes par joueur en mode classique, 7 si la pioche tactique est utilisée).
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
     * Exécute un tour complet pour le joueur courant.
     * Retourne true si la manche est terminée à l'issue du tour.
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

        // 1. Le joueur choisit une carte jouable dans sa main (ou demande a quitter)
        Carte carteChoisie = choisirCarteValide(joueurActif, adversaire);
        if (sortieDemandee) {
            return false;
        }

        // 2. Retrait de la carte de la main du joueur
        if (carteChoisie != null) {
            if (!joueurActif.retirerCarte(carteChoisie)) {
                throw new IllegalStateException(
                        "La carte choisie n'est pas présente dans la main de " + joueurActif.getNom());
            }

            // 3. Application de la carte selon sa nature
            if (!carteChoisie.estTactique()) {
                poserCarteClan(joueurActif, carteChoisie);
            } else {
                jouerCarteTactique(joueurActif, adversaire, (Tactique) carteChoisie);
            }
        } else {
            getEvenementsModifiables().add(joueurActif.getNom() + " passe son tour.");
        }

        // 4. Vérification des revendications sur les bornes non encore revendiquées
        verifierRevendications();

        // 5. Vérification de la victoire de la manche (3 bornes adjacentes ou 5 bornes au total)
        this.vainqueur = plateau.determinerVainqueur(joueur1, joueur2);
        if (this.vainqueur != null) {
            return true;
        }

        // 6. Pioche en fin de tour
        piocherCarteFinDeTour(joueurActif);

        // 7. Passage au joueur suivant
        indexJoueurCourant = (indexJoueurCourant == 1) ? 2 : 1;
        return false; // La manche n'est pas terminée, le tour est terminé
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

    /**
     * Pose une carte Clan sur une borne choisie par le joueur et enregistre
     * si le joueur complète son côté en premier.
     */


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

    /**
     * Gère la pose et l'effet d'une carte Tactique.
     */
    private void jouerCarteTactique(Joueur joueurActif, Joueur adversaire, Tactique carteTactique) {
        joueurActif.incrementerNbTactiquesJouees(); // Incrémente le compteur de cartes Tactiques jouées par le joueur actif
        CapaciteTactique capacite = carteTactique.getCapacite(); // on recupere la capacite de la carte tactique pour savoir quoi faire

        if (carteTactique.estTroupeElite()) { // Si c'est une carte Troupe d'élite, on la pose sur une borne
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

    /**
     * Chasseur de Tête : pioche jusqu'à 3 cartes puis remet 2 cartes sous les pioches.
     */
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

    /**
     * Stratège : déplace une carte du joueur actif d'une borne libre vers une autre borne libre
     * ayant de la place (ou la défausse si aucun déplacement n'est possible).
     */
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
                    // Aucune borne cible disponible : la carte est défaussée
                    return;
                }
            }
        }
    }

    /**
     * Banshee : défausse une carte du camp adverse située sur une borne non revendiquée.
     */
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

    /**
     * Traître : prend une carte Clan adverse sur une borne libre et la place du côté
     * du joueur actif (si une borne libre a de la place).
     */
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

    @SuppressWarnings("unchecked")
    private List<Carte> getListeModifiableCamp(Borne borne, int indexJoueur) {
        try {
            String nomChamp = (indexJoueur == 1) ? "cartesJoueur1" : "cartesJoueur2"; // Détermination du nom du champ privé selon le joueur
            Field champ = Borne.class.getDeclaredField(nomChamp); // Accès au champ privé correspondant au camp du joueur par l'ulilisation de la réflexion dans la classe Borne (grace a la reflection on peut acceder a un champ prive d'une autre classe)
            champ.setAccessible(true); // Rend le champ accessible meme si il est prive dans la classe Borne pour pouvoir le modifier
            return (List<Carte>) champ.get(borne); // Récupération de la liste modifiable des cartes du camp du joueur
        } catch (ReflectiveOperationException e) { // Gestion des exceptions liées à la réflexion
            throw new IllegalStateException("Impossible d'accéder aux cartes de la borne.", e);
        }
    }

    /*
      Évalue chaque borne non encore revendiquée et attribue la borne si un gagnant est confirmé.
     */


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

    /*
      Fait piocher une carte au joueur en fin de tour.
     */
    private void piocherCarteFinDeTour(Joueur joueurActif) {
        Carte piochee = !piocheClan.estVide() ? piocheClan.piocher() : piocheTactique.piocher();
        if (piochee != null) {
            joueurActif.ajouterCarte(piochee);
        }
    }

    public Joueur getJoueurCourant() {
        return (indexJoueurCourant == 1) ? joueur1 : joueur2;
    }

    public Joueur getAdversaire() {
        return (indexJoueurCourant == 1) ? joueur2 : joueur1;
    }

    public int getIndexJoueurCourant() {
        return indexJoueurCourant;
    }

    public VisiteurBorne getEvaluateurActif() {
        return evaluateurActif;
    }

    public boolean estTerminee() {
        return vainqueur != null;
    }

    public Joueur getVainqueur() {
        return vainqueur;
    }

    public Plateau getPlateau() {
        return plateau;
    }

    public Pioche getPiocheClan() {
        return piocheClan;
    }

    public Pioche getPiocheTactique() {
        return piocheTactique;
    }

    public boolean estSortieDemandee() {
        return sortieDemandee;
    }

    public void reinitialiserSortieDemandee() {
        this.sortieDemandee = false;
    }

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