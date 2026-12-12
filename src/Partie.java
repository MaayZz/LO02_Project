import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Partie implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String FICHIER_SAUVEGARDE_DEFAUT = "sauvegarde_schotten.ser";

    private int nbreMancheGagnante;
    private int scoreJoueur1;
    private int scoreJoueur2;
    private Joueur joueur1;
    private Joueur joueur2;
    private final List<Manche> manches;
    private Manche mancheCourante;
    private final Parametre parametre;
    private transient VueConsole vue;

    public Partie() {
        this(1, new VueConsole());
    }

    public Partie(int nbreMancheGagnante, VueConsole vue) {
        if (nbreMancheGagnante <= 0) {
            throw new IllegalArgumentException("Le nombre de manches gagnantes doit être strictement positif.");
        }
        this.nbreMancheGagnante = nbreMancheGagnante;
        this.scoreJoueur1 = 0;
        this.scoreJoueur2 = 0;
        this.manches = new ArrayList<>();
        this.parametre = Parametre.getParametre();
        this.vue = (vue != null) ? vue : new VueConsole();
    }

    private VueConsole getVue() {
        if (this.vue == null) {
            this.vue = new VueConsole();
        }
        return this.vue;
    }

    public void configurerPartie() {
        VueConsole v = getVue();

        v.afficherMessage("=== Configuration de la partie ===");
        v.afficherMessage("Nombre de manches gagnantes :");
        this.nbreMancheGagnante = v.demanderValeur(1, 5);

        boolean activerExtension = v.demanderConfirmation("Activer l'extension (cartes Tactiques)");
        boolean activerVariante = v.demanderConfirmation("Activer la variante (Colin-Maillard dès le début)");
        this.parametre.setModeExtension(activerExtension);
        this.parametre.setActiverVariante(activerVariante);

        this.joueur1 = creerJoueur(1, v);
        this.joueur2 = creerJoueur(2, v);
    }

    private Joueur creerJoueur(int index, VueConsole v) {
        v.afficherMessage("--- Joueur " + index + " ---");
        boolean estVirtuel = v.demanderConfirmation("Le joueur " + index + " est-il un joueur virtuel (IA)");

        if (!estVirtuel) {
            return new Physique("Joueur " + index, v);
        }

        boolean strategieSimple = v.demanderConfirmation("Utiliser la stratégie Simple (sinon Aléatoire)");
        Strategie strategie = strategieSimple ? new Simple() : new Aleatoire();
        return new Virtuel("Bot " + index + " (" + (strategieSimple ? "Simple" : "Aléatoire") + ")", strategie);
    }

    public void demarrerPartie() {
        VueConsole v = getVue();
        if (joueur1 == null || joueur2 == null) {
            configurerPartie();
        }

        int numeroManche = manches.size() + 1;

        while (scoreJoueur1 < nbreMancheGagnante && scoreJoueur2 < nbreMancheGagnante) {
            v.afficherMessage("\n=== Manche " + numeroManche
                    + " (Objectif : " + nbreMancheGagnante + " manche(s) gagnante(s)) ===");

            Plateau plateauManche = new Plateau();
            Pioche piocheClan = Pioche.creerPiocheClan();
            Pioche piocheTactique = parametre.estExtensionActive()
                    ? Pioche.creerPiocheTactique()
                    : new Pioche();
            VisiteurBorne evaluateurInitial = parametre.estVarianteActive()
                    ? new EvaluateurColinMaillard()
                    : new EvaluateurClassique();

            int premierJoueur = ((numeroManche - 1) % 2 == 0) ? 1 : 2;
            this.mancheCourante = new Manche(
                    joueur1, joueur2, plateauManche, piocheClan, piocheTactique, evaluateurInitial, premierJoueur);
            this.manches.add(this.mancheCourante);

            int nbCartesInitiales = parametre.estExtensionActive() ? 7 : 6;
            this.mancheCourante.initialiserMains(nbCartesInitiales);

            while (!this.mancheCourante.estTerminee()) {
                v.afficherPlateau(plateauManche);
                v.afficherMessage("Au tour de " + this.mancheCourante.getJoueurCourant().getNom());
                this.mancheCourante.jouerTour();

                if (!this.mancheCourante.estTerminee()
                        && v.demanderConfirmation("Souhaitez-vous sauvegarder la partie en cours")) {
                    sauvegarderPartie(FICHIER_SAUVEGARDE_DEFAUT);
                }
            }

            Joueur gagnantManche = this.mancheCourante.getVainqueur();
            if (joueur1.equals(gagnantManche)) {
                scoreJoueur1++;
                joueur1.setScore(scoreJoueur1);
            } else if (joueur2.equals(gagnantManche)) {
                scoreJoueur2++;
                joueur2.setScore(scoreJoueur2);
            }

            v.afficherMessage("Gagnant de la manche " + numeroManche + " : "
                    + (gagnantManche != null ? gagnantManche.getNom() : "Aucun"));
            v.afficherMessage("Scores -> " + joueur1.getNom() + " : " + scoreJoueur1
                    + " | " + joueur2.getNom() + " : " + scoreJoueur2);

            numeroManche++;
        }

        Joueur vainqueurFinal = (scoreJoueur1 >= nbreMancheGagnante) ? joueur1 : joueur2;
        v.afficherVainqueur(vainqueurFinal);
    }

    public void sauvegarderPartie(String cheminFichier) {
        VueConsole v = getVue();
        try {
            GestionnaireSauvegarde.sauvegarder(this, cheminFichier);
            v.afficherMessage("Partie sauvegardée dans '" + cheminFichier + "'.");
        } catch (IOException e) {
            v.afficherErreur("Impossible de sauvegarder la partie : " + e.getMessage());
        }
    }

    public static Partie chargerPartie(String cheminFichier) {
        VueConsole vueLocale = new VueConsole();
        try {
            Partie partieChargee = GestionnaireSauvegarde.charger(cheminFichier);
            if (partieChargee != null) {
                partieChargee.vue = vueLocale;
                if (partieChargee.joueur1 instanceof Physique p1) {
                    p1.setVue(vueLocale);
                }
                if (partieChargee.joueur2 instanceof Physique p2) {
                    p2.setVue(vueLocale);
                }
            }
            vueLocale.afficherMessage("Partie chargée depuis '" + cheminFichier + "'.");
            return partieChargee;
        } catch (IOException | ClassNotFoundException e) {
            vueLocale.afficherErreur("Impossible de charger la partie : " + e.getMessage());
            return null;
        }
    }

    public int getNbreMancheGagnante() {
        return nbreMancheGagnante;
    }

    public int getScoreJoueur1() {
        return scoreJoueur1;
    }

    public int getScoreJoueur2() {
        return scoreJoueur2;
    }

    public Joueur getJoueur1() {
        return joueur1;
    }

    public Joueur getJoueur2() {
        return joueur2;
    }

    public Manche getMancheCourante() {
        return mancheCourante;
    }

    public List<Manche> getManches() {
        return Collections.unmodifiableList(manches);
    }

    public static void main(String[] args) {
        VueConsole vue = new VueConsole();
        Partie partie = null;

        if (vue.demanderConfirmation("Voulez-vous charger une partie sauvegardée")) {
            System.out.print("Chemin du fichier (Entrée pour '" + FICHIER_SAUVEGARDE_DEFAUT + "') : ");
            @SuppressWarnings("resource")
            String saisie = new Scanner(System.in).nextLine().trim();
            String chemin = saisie.isEmpty() ? FICHIER_SAUVEGARDE_DEFAUT : saisie;
            partie = chargerPartie(chemin);
        }

        if (partie == null) {
            partie = new Partie(1, vue);
            partie.configurerPartie();
        }

        partie.demarrerPartie();
    }
}