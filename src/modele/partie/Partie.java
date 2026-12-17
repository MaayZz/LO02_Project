package modele.partie;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import modele.cartes.Pioche;
import modele.joueurs.Aleatoire;
import modele.joueurs.Joueur;
import modele.joueurs.Physique;
import modele.joueurs.Simple;
import modele.joueurs.Strategie;
import modele.joueurs.Virtuel;
import modele.plateau.EvaluateurClassique;
import modele.plateau.Plateau;
import modele.plateau.VisiteurBorne;
import vue.VueConsole;

/**
 * Classe principale qui lance et gère une partie complète de Schotten Totten
 */
public class Partie implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String FICHIER_SAUVEGARDE_DEFAUT = "sauvegarde_schotten.ser";

    private int nbreMancheGagnante;
    private int manchesGagneesJ1;
    private int manchesGagneesJ2;
    private int scoreJoueur1;
    private int scoreJoueur2;
    private Joueur joueur1;
    private Joueur joueur2;
    private final List<Manche> manches;
    private Manche mancheCourante;
    private final Parametre parametre;
    private String cheminSauvegarde;
    private transient VueConsole vue;
    private transient boolean partieInterrompue;

    /**
     * Crée une partie par défaut en 1 manche gagnante
     */
    public Partie() {
        this(1, new VueConsole());
    }

    /**
     * Crée une partie avec un nombre de manches gagnantes et une vue console
     * @param nbreMancheGagnante nombre de manches nécessaires pour gagner
     * @param vue vue console utilisée pour les affichages
     */
    public Partie(int nbreMancheGagnante, VueConsole vue) {
        if (nbreMancheGagnante <= 0) {
            throw new IllegalArgumentException("Le nombre de manches gagnantes doit être strictement positif.");
        }
        this.nbreMancheGagnante = nbreMancheGagnante;
        this.manchesGagneesJ1 = 0;
        this.manchesGagneesJ2 = 0;
        this.scoreJoueur1 = 0;
        this.scoreJoueur2 = 0;
        this.manches = new ArrayList<>();
        this.parametre = Parametre.getParametre();
        this.vue = (vue != null) ? vue : new VueConsole();
        this.partieInterrompue = false;
    }

    private VueConsole getVue() {
        if (this.vue == null) {
            this.vue = new VueConsole();
        }
        return this.vue;
    }

    /**
     * Demande les réglages de départ et crée les deux joueurs
     */
    public void configurerPartie() {
        VueConsole v = getVue();

        v.afficherMessage("=== Configuration de la partie ===");
        v.afficherMessage("Nombre de manches gagnantes :");
        this.nbreMancheGagnante = v.demanderValeur(1, 5);

        boolean activerVariante = v.demanderConfirmation(
                "Activer la variante Tactique (10 cartes Tactiques officielles et main de 7 cartes)");
        boolean activerExtension = v.demanderConfirmation(
                "Activer les cartes d'extension (Champion, Brouillard, Echangeur)");
        this.parametre.setActiverVariante(activerVariante);
        this.parametre.setModeExtension(activerExtension);

        this.joueur1 = creerJoueur(1, v);
        this.joueur2 = creerJoueur(2, v);
    }

    private Joueur creerJoueur(int index, VueConsole v) {
        v.afficherMessage("--- Joueur " + index + " ---");
        boolean estVirtuel = v.demanderConfirmation("Le joueur " + index + " est-il un joueur virtuel (IA)");

        if (!estVirtuel) {
            String nom = v.demanderTexte("Nom du joueur " + index + " (Entree pour 'Joueur " + index + "')", "Joueur " + index);
            while (index == 2 && joueur1 != null && nom.equalsIgnoreCase(joueur1.getNom())) {
                v.afficherErreur("Ce nom est deja utilise par le joueur 1.");
                nom = v.demanderTexte("Nom du joueur " + index + " (Entree pour 'Joueur " + index + "')", "Joueur " + index);
            }
            return new Physique(nom, v);
        }

        boolean strategieSimple = v.demanderConfirmation("Utiliser la stratégie Simple (sinon Aléatoire)");
        Strategie strategie = strategieSimple ? new Simple() : new Aleatoire();
        String nomBot = "Bot " + index + " (" + (strategieSimple ? "Simple" : "Aléatoire") + ")";
        if (index == 2 && joueur1 != null && nomBot.equalsIgnoreCase(joueur1.getNom())) {
            nomBot = nomBot + " #2";
        }
        return new Virtuel(nomBot, strategie);
    }

    /**
     * Lance la boucle des manches jusqu'à la victoire finale ou la sortie du joueur
     */
    public void demarrerPartie() {
        this.partieInterrompue = false;
        VueConsole v = getVue();
        if (joueur1 == null || joueur2 == null) {
            configurerPartie();
        }

        int numeroManche = manches.size() + 1;
        boolean cartesSpecialesActives = parametre.estVarianteActive() || parametre.estExtensionActive();

        while (manchesGagneesJ1 < nbreMancheGagnante && manchesGagneesJ2 < nbreMancheGagnante) {
            boolean repriseManche = (this.mancheCourante != null && !this.mancheCourante.estTerminee());

            if (repriseManche) {
                numeroManche = Math.max(1, manches.size());
                v.afficherEtape("\n=== Reprise de la manche " + numeroManche
                        + " (Objectif : " + nbreMancheGagnante + " manche(s) gagnante(s)) ===", 500);
            } else {
                v.afficherEtape("\n=== Manche " + numeroManche
                        + " (Objectif : " + nbreMancheGagnante + " manche(s) gagnante(s)) ===", 500);

                viderMainPourNouvelleManche(joueur1);
                viderMainPourNouvelleManche(joueur2);

                Plateau plateauManche = new Plateau();
                Pioche piocheClan = Pioche.creerPiocheClan();
                Pioche piocheTactique = cartesSpecialesActives
                        ? Pioche.creerPiocheSpeciale(parametre.estVarianteActive(), parametre.estExtensionActive())
                        : new Pioche();
                VisiteurBorne evaluateurInitial = new EvaluateurClassique();

                int premierJoueur = ((numeroManche - 1) % 2 == 0) ? 1 : 2;
                this.mancheCourante = new Manche(
                        joueur1, joueur2, plateauManche, piocheClan, piocheTactique, evaluateurInitial, premierJoueur);
                this.manches.add(this.mancheCourante);

                int nbCartesInitiales = cartesSpecialesActives ? 7 : 6;
                this.mancheCourante.initialiserMains(nbCartesInitiales);
            }

            boolean deuxIA = (joueur1 instanceof Virtuel && joueur2 instanceof Virtuel);
            int pauseTour = deuxIA ? 600 : 350;
            int pauseReflexion = deuxIA ? 1800 : 900;
            int pauseEvenement = deuxIA ? 1000 : 500;

            while (!this.mancheCourante.estTerminee()) {
                int tailleTactique = cartesSpecialesActives
                        ? this.mancheCourante.getPiocheTactique().getTaille()
                        : -1;
                v.afficherPlateau(
                        this.mancheCourante.getPlateau(),
                        joueur1,
                        joueur2,
                        this.mancheCourante.getPiocheClan().getTaille(),
                        tailleTactique);

                Joueur joueurActif = this.mancheCourante.getJoueurCourant();
                v.afficherEtape("Au tour de : " + joueurActif.getNom(), pauseTour);

                if (joueurActif instanceof Virtuel) {
                    v.afficherEtape(joueurActif.getNom() + " reflechit...", pauseReflexion);
                }

                this.mancheCourante.jouerTour();

                if (this.mancheCourante.estSortieDemandee()) {
                    this.mancheCourante.reinitialiserSortieDemandee();
                    if (v.demanderConfirmation("Voulez-vous sauvegarder la partie avant de quitter")) {
                        if (this.cheminSauvegarde == null || this.cheminSauvegarde.isEmpty()) {
                            String chemin = v.demanderTexte(
                                    "Nom du fichier de sauvegarde (Entree pour '" + FICHIER_SAUVEGARDE_DEFAUT + "')",
                                    FICHIER_SAUVEGARDE_DEFAUT);
                            if (!chemin.endsWith(".ser")) {
                                chemin = chemin + ".ser";
                            }
                            this.cheminSauvegarde = chemin;
                        }
                        sauvegarderPartie(this.cheminSauvegarde);
                    }
                    v.afficherMessage("Partie arretee. A bientot !");
                    this.partieInterrompue = true;
                    return;
                }

                for (String evenement : this.mancheCourante.getEvenementsDernierTour()) {
                    v.afficherEtape(evenement, pauseEvenement);
                }
                v.afficherSeparateur();
                if (deuxIA) {
                    v.pause(800);
                }
            }

            Joueur gagnantManche = this.mancheCourante.getVainqueur();
            Plateau plateauManche = this.mancheCourante.getPlateau();
            if (joueur1.equals(gagnantManche)) {
                manchesGagneesJ1++;
                scoreJoueur1 += 5;
                scoreJoueur2 += plateauManche.compterBornes(joueur2);
            } else if (joueur2.equals(gagnantManche)) {
                manchesGagneesJ2++;
                scoreJoueur2 += 5;
                scoreJoueur1 += plateauManche.compterBornes(joueur1);
            }
            joueur1.setScore(scoreJoueur1);
            joueur2.setScore(scoreJoueur2);

            v.afficherEtape("Gagnant de la manche " + numeroManche + " : "
                    + (gagnantManche != null ? gagnantManche.getNom() : "Aucun"), 500);
            v.afficherEtape("Manches -> " + joueur1.getNom() + " : " + manchesGagneesJ1
                    + " | " + joueur2.getNom() + " : " + manchesGagneesJ2, 400);
            v.afficherEtape("Points de victoire -> " + joueur1.getNom() + " : " + scoreJoueur1
                    + " | " + joueur2.getNom() + " : " + scoreJoueur2, 700);

            numeroManche++;
        }

        Joueur vainqueurFinal;
        if (scoreJoueur1 != scoreJoueur2) {
            vainqueurFinal = (scoreJoueur1 > scoreJoueur2) ? joueur1 : joueur2;
        } else {
            vainqueurFinal = (manchesGagneesJ1 >= nbreMancheGagnante) ? joueur1 : joueur2;
        }
        v.afficherVainqueur(vainqueurFinal);
    }

    private void viderMainPourNouvelleManche(Joueur joueur) {
        while (!joueur.getMain().estVide()) {
            joueur.getMain().retirerCarte(0);
        }
        joueur.setAPoseJoker(false);
        joueur.reinitialiserNbTactiquesJouees();
    }

    /**
     * Enregistre la partie dans le fichier indiqué
     * @param cheminFichier nom ou chemin du fichier de sauvegarde
     */
    public void sauvegarderPartie(String cheminFichier) {
        VueConsole v = getVue();
        try {
            GestionnaireSauvegarde.sauvegarder(this, cheminFichier);
            v.afficherMessage("Partie sauvegardée dans '" + cheminFichier + "'.");
        } catch (IOException e) {
            v.afficherErreur("Impossible de sauvegarder la partie : " + e.getMessage());
        }
    }

    /**
     * Charge une partie depuis un fichier avec une nouvelle vue console
     * @param cheminFichier chemin du fichier de sauvegarde
     * @return partie rechargée ou null en cas d'erreur
     */
    public static Partie chargerPartie(String cheminFichier) {
        return chargerPartie(cheminFichier, new VueConsole());
    }

    /**
     * Charge une partie depuis un fichier en réutilisant la vue console existante
     * @param cheminFichier chemin du fichier de sauvegarde
     * @param vueExistante vue console déjà ouverte
     * @return partie rechargée ou null en cas d'erreur
     */
    public static Partie chargerPartie(String cheminFichier, VueConsole vueExistante) {
        VueConsole vueLocale = (vueExistante != null) ? vueExistante : new VueConsole();
        try {
            Partie partieChargee = GestionnaireSauvegarde.charger(cheminFichier);
            if (partieChargee != null) {
                partieChargee.vue = vueLocale;
                File fichier = new File(cheminFichier);
                String parent = fichier.getParent();
                partieChargee.cheminSauvegarde = (parent == null || parent.equals("."))
                        ? fichier.getName()
                        : cheminFichier;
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

    /**
     * Indique si la partie a été interrompue en cours de route par le joueur
     * @return true si le joueur a demandé à quitter avant la fin
     */
    public boolean estInterrompue() {
        return partieInterrompue;
    }

    /**
     * Crée une nouvelle partie vierge reprenant les mêmes paramètres et joueurs
     * @param vueExistante vue console à réutiliser
     * @return nouvelle partie prête à démarrer
     */
    public Partie creerRevanche(VueConsole vueExistante) {
        VueConsole vueLocale = (vueExistante != null) ? vueExistante : getVue();
        Partie nouvelle = new Partie(this.nbreMancheGagnante, vueLocale);
        nouvelle.joueur1 = clonerJoueurPourRevanche(this.joueur1, vueLocale);
        nouvelle.joueur2 = clonerJoueurPourRevanche(this.joueur2, vueLocale);
        return nouvelle;
    }

    private static Joueur clonerJoueurPourRevanche(Joueur original, VueConsole vueLocale) {
        if (original instanceof Physique) {
            return new Physique(original.getNom(), vueLocale);
        }
        if (original instanceof Virtuel v) {
            Strategie s = v.getStrategie();
            Strategie nouvelleStrategie;
            if (s instanceof Simple) {
                nouvelleStrategie = new Simple();
            } else if (s instanceof Aleatoire) {
                nouvelleStrategie = new Aleatoire();
            } else {
                nouvelleStrategie = s;
            }
            return new Virtuel(v.getNom(), nouvelleStrategie);
        }
        throw new IllegalStateException("Type de joueur non pris en charge : " + original.getClass().getName());
    }

    /**
     * Retourne le nombre de manches nécessaires pour gagner la partie
     * @return objectif de manches
     */
    public int getNbreMancheGagnante() {
        return nbreMancheGagnante;
    }

    /**
     * Retourne le score du joueur 1
     * @return score du joueur 1
     */
    public int getScoreJoueur1() {
        return scoreJoueur1;
    }

    /**
     * Retourne le score du joueur 2
     * @return score du joueur 2
     */
    public int getScoreJoueur2() {
        return scoreJoueur2;
    }

    /**
     * Retourne le nombre de manches gagnées par le joueur 1
     * @return manches gagnées par le joueur 1
     */
    public int getManchesGagneesJ1() {
        return manchesGagneesJ1;
    }

    /**
     * Retourne le nombre de manches gagnées par le joueur 2
     * @return manches gagnées par le joueur 2
     */
    public int getManchesGagneesJ2() {
        return manchesGagneesJ2;
    }

    /**
     * Retourne le premier joueur
     * @return joueur 1
     */
    public Joueur getJoueur1() {
        return joueur1;
    }

    /**
     * Retourne le deuxième joueur
     * @return joueur 2
     */
    public Joueur getJoueur2() {
        return joueur2;
    }

    /**
     * Retourne la manche en cours
     * @return manche courante
     */
    public Manche getMancheCourante() {
        return mancheCourante;
    }

    /**
     * Retourne la liste des manches jouées
     * @return liste non modifiable
     */
    public List<Manche> getManches() {
        return Collections.unmodifiableList(manches);
    }

    // Récupère les fichiers de sauvegarde présents dans le dossier triés du plus récent au plus ancien
    private static List<File> listerSauvegardes() {
        List<File> resultat = new ArrayList<>();
        File dossier = new File(".");
        File[] fichiers = dossier.listFiles();
        if (fichiers != null) {
            for (File f : fichiers) {
                if (f.isFile() && f.getName().endsWith(".ser")) {
                    resultat.add(f);
                }
            }
        }
        resultat.sort(new Comparator<File>() {
            @Override
            public int compare(File f1, File f2) {
                return Long.compare(f2.lastModified(), f1.lastModified());
            }
        });
        return resultat;
    }

    /**
     * Point d'entrée du jeu en ligne de commande
     * @param args arguments de ligne de commande non utilisés
     */
    public static void main(String[] args) {
        VueConsole vue = new VueConsole();
        vue.afficherBanniere();
        Partie partie = null;

        if (vue.demanderConfirmation("Voulez-vous charger une partie sauvegardee")) {
            List<File> sauvegardes = listerSauvegardes();
            File fichierChoisi = vue.demanderChoixSauvegarde(sauvegardes);
            if (fichierChoisi != null) {
                partie = chargerPartie(fichierChoisi.getPath(), vue);
            }
        }

        if (partie == null) {
            partie = new Partie(1, vue);
            partie.configurerPartie();
        }

        boolean continuer = true;
        while (continuer) {
            partie.demarrerPartie();
            if (partie.estInterrompue()) {
                break;
            }

            boolean choixValide = false;
            while (!choixValide) {
                int choix = vue.demanderMenuFinPartie();
                switch (choix) {
                    case 1:
                        partie = partie.creerRevanche(vue);
                        choixValide = true;
                        break;
                    case 2:
                        partie = new Partie(1, vue);
                        partie.configurerPartie();
                        choixValide = true;
                        break;
                    case 3: {
                        List<File> sauvegardes = listerSauvegardes();
                        File fichierChoisi = vue.demanderChoixSauvegarde(sauvegardes);
                        if (fichierChoisi != null) {
                            Partie chargee = chargerPartie(fichierChoisi.getPath(), vue);
                            if (chargee != null) {
                                partie = chargee;
                                choixValide = true;
                            }
                        }
                        break;
                    }
                    case 4:
                        vue.afficherMessage("A bientot !");
                        continuer = false;
                        choixValide = true;
                        break;
                    default:
                        break;
                }
            }
        }
    }
}