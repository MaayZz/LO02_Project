package modele.partie;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modele.cartes.CapaciteTactique;
import modele.cartes.Carte;
import modele.cartes.Pioche;
import modele.cartes.Tactique;
import modele.joueurs.Joueur;
import modele.joueurs.Physique;
import modele.plateau.Borne;
import modele.plateau.EvaluateurClassique;
import modele.plateau.EvaluateurColinMaillard;
import modele.plateau.Plateau;
import modele.plateau.VisiteurBorne;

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
    private int passesConsecutives;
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
        this.passesConsecutives = 0;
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

        boolean aucuneCarteJouable = joueurActif.getMain().estVide()
                || trouverCarteRepli(joueurActif, adversaire) == null;
        boolean nePeutJouerClan = !aUneBorneDisponible(indexJoueurCourant)
                || !joueurActif.getMain().contientCarteClan();

        if (aucuneCarteJouable) {
            return gererPassageTour(joueurActif);
        }

        if (nePeutJouerClan && joueurActif instanceof Physique p) {
            if (p.getVue().demanderConfirmation(
                    "Vous ne pouvez plus poser de carte Clan, voulez-vous passer votre tour")) {
                return gererPassageTour(joueurActif);
            }
        }

        // Choix et vérification de la carte
        Carte carteChoisie = choisirCarteValide(joueurActif, adversaire);
        if (sortieDemandee) {
            return false;
        }

        // Retrait de la main et pose sur le plateau
        boolean aJoueChasseurDeTete = false;
        if (carteChoisie != null) {
            this.passesConsecutives = 0;
            aJoueChasseurDeTete = carteChoisie.estTactique()
                    && ((Tactique) carteChoisie).getCapacite() == CapaciteTactique.CHASSEUR_DE_TETE;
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
            return gererPassageTour(joueurActif);
        }

        // Vérification des bornes et de la victoire (priorité au joueur actif)
        verifierRevendications();

        if (plateau.aGagne(joueurActif)) {
            this.vainqueur = joueurActif;
        } else if (plateau.aGagne(adversaire)) {
            this.vainqueur = adversaire;
        } else {
            this.vainqueur = null;
        }
        if (this.vainqueur != null) {
            return true;
        }

        // Pioche en fin de tour puis changement de joueur (Chasseur de Tête gère déjà sa pioche)
        if (!aJoueChasseurDeTete) {
            piocherCarteFinDeTour(joueurActif);
        }

        indexJoueurCourant = (indexJoueurCourant == 1) ? 2 : 1;
        return false;
    }

    private boolean gererPassageTour(Joueur joueurActif) {
        this.passesConsecutives++;
        getEvenementsModifiables().add(joueurActif.getNom() + " passe son tour.");
        if (this.passesConsecutives >= 2) {
            this.vainqueur = determinerVainqueurMajorite();
            if (this.vainqueur != null) {
                getEvenementsModifiables().add(
                        "Blocage mutuel : " + this.vainqueur.getNom() + " remporte la manche aux bornes controlees.");
            }
            return true;
        }
        indexJoueurCourant = (indexJoueurCourant == 1) ? 2 : 1;
        return false;
    }

    private Joueur determinerVainqueurMajorite() {
        int nbJ1 = 0;
        int nbJ2 = 0;
        for (Borne borne : plateau.getBornes()) {
            if (joueur1.equals(borne.getProprietaire())) {
                nbJ1++;
            } else if (joueur2.equals(borne.getProprietaire())) {
                nbJ2++;
            }
        }
        return (nbJ2 > nbJ1) ? joueur2 : joueur1;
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
        if (t.estTroupeElite() && !aUneBorneDisponible(indexJoueurCourant)) {
            return "Aucune borne disponible pour jouer cette carte Tactique.";
        }
        if (t.getCapacite() == CapaciteTactique.BROUILLARD && getBornesAvecColinMaillard().isEmpty()) {
            return "Aucune borne libre n'est sous l'effet de Colin-Maillard.";
        }
        if (t.estModeCombat() && !aUneBorneNonRevendiquee()) {
            return "Aucune borne libre pour jouer ce mode de combat.";
        }
        if (t.getCapacite() == CapaciteTactique.STRATEGE && getBornesAvecCartes(indexJoueurCourant).isEmpty()) {
            return "Aucune de vos cartes n'est presente sur une borne libre pour jouer Stratege.";
        }
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        if (t.getCapacite() == CapaciteTactique.BANSHEE && getBornesAvecCartes(indexAdversaire).isEmpty()) {
            return "Aucune carte adverse n'est presente sur une borne libre pour jouer Banshee.";
        }
        if (t.getCapacite() == CapaciteTactique.TRAITRE
                && (getBornesAvecCartesClan(indexAdversaire).isEmpty() || !aUneBorneDisponible(indexJoueurCourant))) {
            return "Impossible de jouer Traitre sans carte Clan adverse sur borne libre ou place disponible.";
        }
        if (t.getCapacite() == CapaciteTactique.ECHANGEUR && getBornesPourEchangeur().isEmpty()) {
            return "Aucune borne libre ne possede une carte Clan dans chaque camp pour jouer Echangeur.";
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

    private boolean aUneBorneNonRevendiquee() {
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()) {
                return true;
            }
        }
        return false;
    }

    private int choisirBornePourModeCombat(Joueur joueurActif, Tactique carteTactique) {
        if (joueurActif instanceof Physique p) {
            return p.getVue().demanderChoixBorneNonRevendiquee(plateau);
        }
        if (aUneBorneDisponible(indexJoueurCourant)) {
            return joueurActif.choisirBorne(plateau, carteTactique, indexJoueurCourant);
        }
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()) {
                return borne.getNumero();
            }
        }
        throw new IllegalStateException("Aucune borne libre pour appliquer le mode de combat.");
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
            case COLIN_MAILLARD: {
                int numeroBorne = choisirBornePourModeCombat(joueurActif, carteTactique);
                plateau.getBorne(numeroBorne).activerColinMaillard();
                getEvenementsModifiables().add(
                        joueurActif.getNom() + " pose Colin-Maillard sur la borne " + numeroBorne + ".");
                break;
            }

            case COMBAT_DE_BOUE: {
                int numeroBorne = choisirBornePourModeCombat(joueurActif, carteTactique);
                plateau.getBorne(numeroBorne).activerCombatDeBoue();
                getEvenementsModifiables().add(
                        joueurActif.getNom() + " pose Combat de Boue sur la borne " + numeroBorne + ".");
                break;
            }

            case CHASSEUR_DE_TETE:
                appliquerChasseurDeTete(joueurActif);
                plateau.ajouterDefausse(carteTactique);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Chasseur de Tete.");
                break;

            case STRATEGE:
                appliquerStratege(joueurActif);
                plateau.ajouterDefausse(carteTactique);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Stratege.");
                break;

            case BANSHEE:
                appliquerBanshee(joueurActif, adversaire);
                plateau.ajouterDefausse(carteTactique);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Banshee.");
                break;

            case TRAITRE:
                appliquerTraitre(joueurActif, adversaire);
                plateau.ajouterDefausse(carteTactique);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Traitre.");
                break;

            case BROUILLARD: {
                Borne borneCible = choisirBorneBrouillard(joueurActif);
                borneCible.desactiverColinMaillard();
                getEvenementsModifiables().add(
                        joueurActif.getNom() + " pose Brouillard sur la borne " + borneCible.getNumero() + ".");
                break;
            }

            case ECHANGEUR:
                appliquerEchangeur(joueurActif);
                plateau.ajouterDefausse(carteTactique);
                getEvenementsModifiables().add(joueurActif.getNom() + " joue Echangeur.");
                break;

            default:
                throw new IllegalStateException("Capacité tactique non gérée : " + capacite);
        }
    }

    private void appliquerChasseurDeTete(Joueur joueurActif) {
        List<Carte> piochees = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Carte c = piocherSelonChoix(joueurActif);
            if (c != null) {
                joueurActif.ajouterCarte(c);
                piochees.add(c);
                if (joueurActif instanceof Physique p) {
                    p.getVue().afficherMessage("Carte piochee : " + c);
                }
            }
        }
        int aRemettre = Math.min(2, piochees.size());
        if (joueurActif instanceof Physique p) {
            for (int i = 0; i < aRemettre; i++) {
                Carte choisie = p.getVue().demanderChoixCarteEnMain(
                        joueurActif, "Choisissez une carte a remettre sous sa pioche (" + (i + 1) + "/" + aRemettre + ")");
                remettreSousPiocheCorrespondante(joueurActif, choisie);
            }
            return;
        }
        for (int i = 0; i < aRemettre; i++) {
            Carte carteARemettre = trouverCarteFaiblePourDefausse(joueurActif);
            remettreSousPiocheCorrespondante(joueurActif, carteARemettre);
        }
    }

    private void remettreSousPiocheCorrespondante(Joueur joueurActif, Carte carte) {
        if (carte != null && joueurActif.retirerCarte(carte)) {
            if (carte.estTactique()) {
                piocheTactique.remettreDessous(carte);
            } else {
                piocheClan.remettreDessous(carte);
            }
        }
    }

    private Carte trouverCarteFaiblePourDefausse(Joueur joueurActif) {
        Carte plusFaible = null;
        for (Carte c : joueurActif.getMain().getCartes()) {
            if (!c.estTactique()) {
                if (plusFaible == null || c.getValeur() < plusFaible.getValeur()) {
                    plusFaible = c;
                }
            }
        }
        if (plusFaible != null) {
            return plusFaible;
        }
        return joueurActif.getMain().getCarte(joueurActif.getMain().getTaille() - 1);
    }

    private void appliquerStratege(Joueur joueurActif) {
        List<Borne> sources = getBornesAvecCartes(indexJoueurCourant);
        if (sources.isEmpty()) {
            return;
        }

        if (joueurActif instanceof Physique p) {
            Borne source = p.getVue().demanderChoixBorneParmi(
                    sources, "Choisissez la borne d'ou retirer une de vos cartes :");
            Carte carte = p.getVue().demanderChoixCarteSurBorne(
                    source, getCartesCamp(source, indexJoueurCourant), "Choisissez la carte a deplacer ou defausser");
            source.retirerCarte(indexJoueurCourant, carte);
            source.actualiserPremierComplet(joueur1, joueur2);

            List<Borne> cibles = getBornesCiblesPourDeplacement(source, indexJoueurCourant);
            if (!cibles.isEmpty() && p.getVue().demanderConfirmation(
                    "Voulez-vous deplacer cette carte sur une autre borne (non = defausser)")) {
                Borne cible = p.getVue().demanderChoixBorneParmi(cibles, "Choisissez la borne de destination :");
                cible.ajouterCarte(indexJoueurCourant, carte);
                if (cible.estCompletPour(indexJoueurCourant)) {
                    cible.enregistrerPremierComplet(joueurActif);
                }
            } else {
                plateau.ajouterDefausse(carte);
                mettreAJourEtatJoker(joueurActif, indexJoueurCourant);
            }
            return;
        }

        Borne source = sources.get(0);
        List<Carte> campSource = getCartesCamp(source, indexJoueurCourant);
        Carte carteADeplacer = source.retirerCarte(indexJoueurCourant, campSource.size() - 1);
        source.actualiserPremierComplet(joueur1, joueur2);
        List<Borne> cibles = getBornesCiblesPourDeplacement(source, indexJoueurCourant);
        if (!cibles.isEmpty()) {
            Borne cible = cibles.get(0);
            cible.ajouterCarte(indexJoueurCourant, carteADeplacer);
            if (cible.estCompletPour(indexJoueurCourant)) {
                cible.enregistrerPremierComplet(joueurActif);
            }
            return;
        }
        plateau.ajouterDefausse(carteADeplacer);
        mettreAJourEtatJoker(joueurActif, indexJoueurCourant);
    }

    private void appliquerBanshee(Joueur joueurActif, Joueur adversaire) {
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        List<Borne> cibles = getBornesAvecCartes(indexAdversaire);
        if (cibles.isEmpty()) {
            return;
        }

        Borne cible;
        Carte carteRetiree;
        if (joueurActif instanceof Physique p) {
            cible = p.getVue().demanderChoixBorneParmi(cibles, "Choisissez la borne adverse a cibler :");
            carteRetiree = p.getVue().demanderChoixCarteSurBorne(
                    cible, getCartesCamp(cible, indexAdversaire), "Choisissez la carte adverse a defausser");
            cible.retirerCarte(indexAdversaire, carteRetiree);
        } else {
            cible = cibles.get(0);
            List<Carte> campAdverse = getCartesCamp(cible, indexAdversaire);
            carteRetiree = cible.retirerCarte(indexAdversaire, campAdverse.size() - 1);
        }
        cible.actualiserPremierComplet(joueur1, joueur2);
        plateau.ajouterDefausse(carteRetiree);
        mettreAJourEtatJoker(adversaire, indexAdversaire);
    }

    private void appliquerTraitre(Joueur joueurActif, Joueur adversaire) {
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        List<Borne> sources = getBornesAvecCartesClan(indexAdversaire);
        List<Borne> cibles = getBornesCiblesPourDeplacement(null, indexJoueurCourant);
        if (sources.isEmpty() || cibles.isEmpty()) {
            return;
        }

        if (joueurActif instanceof Physique p) {
            Borne source = p.getVue().demanderChoixBorneParmi(
                    sources, "Choisissez la borne contenant la carte Clan adverse a prendre :");
            List<Carte> clanAdverses = getCartesClanSurBorne(source, indexAdversaire);
            Carte volee = p.getVue().demanderChoixCarteSurBorne(
                    source, clanAdverses, "Choisissez la carte Clan adverse a placer de votre cote");
            Borne cible = p.getVue().demanderChoixBorneParmi(cibles, "Choisissez votre borne de destination :");
            source.retirerCarte(indexAdversaire, volee);
            source.actualiserPremierComplet(joueur1, joueur2);
            cible.ajouterCarte(indexJoueurCourant, volee);
            if (cible.estCompletPour(indexJoueurCourant)) {
                cible.enregistrerPremierComplet(joueurActif);
            }
            return;
        }

        Borne source = sources.get(0);
        List<Carte> clanAdverses = getCartesClanSurBorne(source, indexAdversaire);
        Carte volee = clanAdverses.get(clanAdverses.size() - 1);
        Borne cible = cibles.get(0);
        source.retirerCarte(indexAdversaire, volee);
        source.actualiserPremierComplet(joueur1, joueur2);
        cible.ajouterCarte(indexJoueurCourant, volee);
        if (cible.estCompletPour(indexJoueurCourant)) {
            cible.enregistrerPremierComplet(joueurActif);
        }
    }

    private Borne choisirBorneBrouillard(Joueur joueurActif) {
        List<Borne> bornesCM = getBornesAvecColinMaillard();
        if (bornesCM.isEmpty()) {
            throw new IllegalStateException("Aucune borne sous Colin-Maillard.");
        }
        if (joueurActif instanceof Physique p) {
            return p.getVue().demanderChoixBorneParmi(bornesCM, "Choisissez la borne ou annuler Colin-Maillard :");
        }
        return bornesCM.get(0);
    }

    private void appliquerEchangeur(Joueur joueurActif) {
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        List<Borne> bornesEligibles = getBornesPourEchangeur();
        if (bornesEligibles.isEmpty()) {
            return;
        }

        Borne cible;
        Carte maCarte;
        Carte carteAdverse;
        if (joueurActif instanceof Physique p) {
            cible = p.getVue().demanderChoixBorneParmi(
                    bornesEligibles, "Choisissez la borne ou echanger une carte Clan :");
            maCarte = p.getVue().demanderChoixCarteSurBorne(
                    cible, getCartesClanSurBorne(cible, indexJoueurCourant), "Choisissez votre carte Clan a ceder");
            carteAdverse = p.getVue().demanderChoixCarteSurBorne(
                    cible, getCartesClanSurBorne(cible, indexAdversaire), "Choisissez la carte Clan adverse a prendre");
        } else {
            cible = bornesEligibles.get(0);
            maCarte = trouverCarteClanMin(getCartesClanSurBorne(cible, indexJoueurCourant));
            carteAdverse = trouverCarteClanMax(getCartesClanSurBorne(cible, indexAdversaire));
        }

        cible.retirerCarte(indexJoueurCourant, maCarte);
        cible.retirerCarte(indexAdversaire, carteAdverse);
        cible.ajouterCarte(indexJoueurCourant, carteAdverse);
        cible.ajouterCarte(indexAdversaire, maCarte);
    }

    private Carte trouverCarteClanMin(List<Carte> cartes) {
        Carte min = cartes.get(0);
        for (Carte c : cartes) {
            if (c.getValeur() < min.getValeur()) {
                min = c;
            }
        }
        return min;
    }

    private Carte trouverCarteClanMax(List<Carte> cartes) {
        Carte max = cartes.get(0);
        for (Carte c : cartes) {
            if (c.getValeur() > max.getValeur()) {
                max = c;
            }
        }
        return max;
    }

    private List<Borne> getBornesAvecColinMaillard() {
        List<Borne> resultat = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee() && borne.estColinMaillard()) {
                resultat.add(borne);
            }
        }
        return resultat;
    }

    private List<Borne> getBornesPourEchangeur() {
        int indexAdversaire = (indexJoueurCourant == 1) ? 2 : 1;
        List<Borne> resultat = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()
                    && !getCartesClanSurBorne(borne, indexJoueurCourant).isEmpty()
                    && !getCartesClanSurBorne(borne, indexAdversaire).isEmpty()) {
                resultat.add(borne);
            }
        }
        return resultat;
    }

    private List<Borne> getBornesAvecCartes(int indexJoueur) {
        List<Borne> resultat = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee() && !getCartesCamp(borne, indexJoueur).isEmpty()) {
                resultat.add(borne);
            }
        }
        return resultat;
    }

    private List<Borne> getBornesAvecCartesClan(int indexJoueur) {
        List<Borne> resultat = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee() && !getCartesClanSurBorne(borne, indexJoueur).isEmpty()) {
                resultat.add(borne);
            }
        }
        return resultat;
    }

    private List<Carte> getCartesClanSurBorne(Borne borne, int indexJoueur) {
        List<Carte> clan = new ArrayList<>();
        for (Carte c : getCartesCamp(borne, indexJoueur)) {
            if (!c.estTactique()) {
                clan.add(c);
            }
        }
        return clan;
    }

    private List<Borne> getBornesCiblesPourDeplacement(Borne exclue, int indexJoueur) {
        List<Borne> resultat = new ArrayList<>();
        for (Borne borne : plateau.getBornes()) {
            if (borne != exclue && !borne.estRevendiquee() && !borne.estCompletPour(indexJoueur)) {
                resultat.add(borne);
            }
        }
        return resultat;
    }

    private Carte piocherSelonChoix(Joueur joueurActif) {
        boolean clanDispo = !piocheClan.estVide();
        boolean tactiqueDispo = !piocheTactique.estVide();
        if (!clanDispo && !tactiqueDispo) {
            return null;
        }
        if (clanDispo && !tactiqueDispo) {
            return piocheClan.piocher();
        }
        if (!clanDispo) {
            return piocheTactique.piocher();
        }
        if (joueurActif instanceof Physique p) {
            int choix = p.getVue().demanderChoixPioche(true, true);
            return (choix == 2) ? piocheTactique.piocher() : piocheClan.piocher();
        }
        int nbTactiquesEnMain = 0;
        for (Carte c : joueurActif.getMain().getCartes()) {
            if (c.estTactique()) {
                nbTactiquesEnMain++;
            }
        }
        if (nbTactiquesEnMain < 2 && Math.random() < 0.35) {
            return piocheTactique.piocher();
        }
        return piocheClan.piocher();
    }

    private List<Carte> getCartesCamp(Borne borne, int indexJoueur) {
        return (indexJoueur == 1) ? borne.getCartesJoueur1() : borne.getCartesJoueur2();
    }

    private void mettreAJourEtatJoker(Joueur joueur, int indexJoueur) {
        boolean jokerPresent = false;
        for (Borne borne : plateau.getBornes()) {
            for (Carte carte : getCartesCamp(borne, indexJoueur)) {
                if (carte instanceof Tactique t && t.getCapacite() == CapaciteTactique.JOKER) {
                    jokerPresent = true;
                    break;
                }
            }
            if (jokerPresent) {
                break;
            }
        }
        joueur.setAPoseJoker(jokerPresent);
    }

    private void verifierRevendications() {
        List<Carte> cartesVisibles = plateau.getToutesLesCartesVisibles();
        for (Borne borne : plateau.getBornes()) {
            if (!borne.estRevendiquee()) {
                VisiteurBorne evaluateurBorne = borne.estColinMaillard()
                        ? new EvaluateurColinMaillard()
                        : evaluateurActif;
                Joueur gagnantBorne = borne.accepter(evaluateurBorne, joueur1, joueur2, cartesVisibles);
                if (gagnantBorne != null) {
                    borne.revendiquer(gagnantBorne);
                    getEvenementsModifiables().add(
                            "Borne " + borne.getNumero() + " revendiquee par " + gagnantBorne.getNom() + " !");
                }
            }
        }
    }

    private void piocherCarteFinDeTour(Joueur joueurActif) {
        Carte piochee = piocherSelonChoix(joueurActif);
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