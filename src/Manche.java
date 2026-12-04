import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Manche implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int numeroManche;
    private final Joueur joueur1;
    private final Joueur joueur2;
    private Joueur joueurCourant;
    private final Plateau plateau;
    private final Pioche piocheClan;
    private final Pioche piocheTactique;
    private final List<Carte> defausse;
    private final VisiteurBorne evaluateurClassique;
    private final VisiteurBorne evaluateurColinMaillard;
    private transient VueConsole vue;

    public Manche(int numeroManche, Joueur joueur1, Joueur joueur2, VueConsole vue) {
        // TODO: Valider les arguments, initialiser plateau, piocheClan (Pioche.creerPiocheClan()), piocheTactique (si variante active), defausse, evaluateurs et joueurCourant.
        this.numeroManche = numeroManche;
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
        this.joueurCourant = joueur1;
        this.plateau = new Plateau();
        this.piocheClan = Pioche.creerPiocheClan();
        this.piocheTactique = new Pioche();
        this.defausse = new ArrayList<>();
        this.evaluateurClassique = new EvaluateurClassique();
        this.evaluateurColinMaillard = new EvaluateurColinMaillard();
        this.vue = vue;
    }

    public void distribuerCarte() {
        // TODO: Distribuer 6 cartes Clan a chaque joueur en mode classique, ou 7 cartes Clan si la variante tactique est active (Parametre.getParametre().estVarianteActive()).
    }

    public void jouerTour() {
        // TODO: Suivre le diagramme de sequence :
        // 1. Afficher le plateau et demander au joueurCourant la carte a jouer (choisirCarte(plateau, indexJoueur)).
        // 2. Retirer la carte de sa main (joueurCourant.retirerCarte(carte)).
        // 3. Si c'est une carte Tactique (verifier joueurCourant.peutJouerTactique(adversaire) et le cas du second Joker), traiter son effet ou la poser sur la borne choisie (choisirBorne puis borne.ajouterCarte).
        // 4. Mettre a jour borne.enregistrerPremierComplet(joueurCourant) si le cote du joueur devient complet.
        // 5. Evaluer les bornes et revendiquer si possible (evaluerEtRevendiquerBorne), puis verifierFinManche() et mettre a jour les scores (getScore / setScore).
        // 6. Faire piocher une carte au joueurCourant dans piocheClan ou piocheTactique (piocher()) et l'ajouter a sa main (ajouterCarte).
        // 7. Passer au joueur suivant.
    }

    public boolean evaluerEtRevendiquerBorne(int numeroBorne) {
        // TODO: Choisir le bon VisiteurBorne (EvaluateurColinMaillard ou EvaluateurClassique selon la borne).
        // TODO: Si des Troupes d'elite sont sur la borne pour un Physique, demander couleur/valeur via vue.demanderCouleur() et vue.demanderValeur(...) puis appeler tactique.definirCaracteristiques(...).
        // TODO: Appeler determinerGagnant(...) et, s'il y a un gagnant, appeler borne.revendiquer(gagnant).
        return false;
    }

    public void appliquerEffetTactique(Tactique carte, int numeroBorne) {
        // TODO: Gerer les capacites speciales des cartes Tactique :
        // - COMBAT_DE_BOUE : appeler borne.activerCombatDeBoue()
        // - COLIN_MAILLARD : activer le mode somme seule sur la borne
        // - CHASSEUR_DE_TETE : piocher 3 cartes puis remettre 2 cartes sous les pioches avec remettreDessous(...)
        // - STRATEGE / BANSHEE / TRAITRE : deplacer ou defausser une carte sur une borne non revendiquee
        // - Placer les Ruses jouees dans la defausse et incrementer joueurCourant.incrementerNbTactiquesJouees().
    }

    public Joueur verifierFinManche() {
        // TODO: Appeler plateau.determinerVainqueur(joueur1, joueur2).
        // TODO: Si un gagnant existe, mettre a jour son score via getScore() et setScore(nouveauScore) selon le decompte officiel.
        return null;
    }

    public int getNumeroManche() {
        return numeroManche;
    }

    public Joueur getJoueurCourant() {
        return joueurCourant;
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

    public List<Carte> getDefausse() {
        return Collections.unmodifiableList(defausse);
    }
}
