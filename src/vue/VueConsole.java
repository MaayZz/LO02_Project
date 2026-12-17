package vue;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Scanner;
import modele.cartes.CapaciteTactique;
import modele.cartes.Carte;
import modele.cartes.Couleur;
import modele.cartes.Tactique;
import modele.joueurs.Joueur;
import modele.plateau.Borne;
import modele.plateau.Plateau;

/**
 * Interface en ligne de commande pour afficher le jeu en couleurs et lire les choix du joueur
 */
public class VueConsole {
    private static final int LARGEUR_COL_BORNE = 5;
    private static final int LARGEUR_COL_CAMP = 26;
    private static final int LARGEUR_COL_ETAT = 20;
    private static final int LARGEUR_CADRE = 88; // Correspond à la largeur totale du plateau (90 avec bordures)

    private static final String RESET = "\u001B[0m";
    private static final String GRAS = "\u001B[1m";
    private static final String DIM = "\u001B[2m";

    private static final String COULEUR_ROUGE = "\u001B[38;5;196m";
    private static final String COULEUR_BLEU = "\u001B[38;5;33m";
    private static final String COULEUR_VERT = "\u001B[38;5;34m";
    private static final String COULEUR_JAUNE = "\u001B[38;5;178m";
    private static final String COULEUR_VIOLET = "\u001B[38;5;135m";
    private static final String COULEUR_MARRON = "\u001B[38;5;130m";

    private static final String COULEUR_TACTIQUE = "\u001B[1;36m";
    private static final String COULEUR_SUCCES = "\u001B[1;32m";
    private static final String COULEUR_ERREUR = "\u001B[1;31m";
    private static final String COULEUR_ACCENT = "\u001B[38;5;208m";
    private static final String COULEUR_J1 = "\u001B[1;32m";
    private static final String COULEUR_J2 = "\u001B[1;35m";

    private final Scanner scanner;

    /**
     * Crée la vue console et initialise le lecteur clavier
     */
    public VueConsole() {
        this.scanner = new Scanner(System.in);
    }

    /**
     * Met le jeu en pause pendant un temps donné en millisecondes
     * @param millisecondes durée de la pause
     */
    public void pause(int millisecondes) {
        if (millisecondes <= 0) {
            return;
        }
        try {
            Thread.sleep(millisecondes);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Affiche un message puis marque une courte pause
     * @param message texte à afficher
     * @param pauseMs pause en millisecondes
     */
    public void afficherEtape(String message, int pauseMs) {
        if (message == null) {
            System.out.println();
        } else if (message.contains("revendiquee") || message.contains("Gagnant de la manche")) {
            System.out.println(COULEUR_SUCCES + "  ★ " + message + RESET);
        } else if (message.startsWith("Au tour de :")) {
            System.out.println(COULEUR_TACTIQUE + "▶ " + message + RESET);
        } else if (message.contains("Blocage mutuel")) {
            System.out.println(COULEUR_ACCENT + "  ! " + message + RESET);
        } else if (message.trim().startsWith("===")) {
            System.out.println(GRAS + message + RESET);
        } else {
            System.out.println("  " + message);
        }
        pause(pauseMs);
    }

    /**
     * Affiche le titre du jeu au démarrage
     */
    public void afficherBanniere() {
        String barre = repeter('─', LARGEUR_CADRE);
        System.out.println();
        System.out.println(COULEUR_TACTIQUE + "╭" + barre + "╮" + RESET);
        System.out.println(COULEUR_TACTIQUE + "│" + RESET
                + centrerTexteAnsi(GRAS + "SCHOTTEN TOTTEN" + RESET, LARGEUR_CADRE)
                + COULEUR_TACTIQUE + "│" + RESET);
        System.out.println(COULEUR_TACTIQUE + "╰" + barre + "╯" + RESET);
    }

    /**
     * Affiche une ligne de séparation entre deux tours
     */
    public void afficherSeparateur() {
        System.out.println(DIM + repeter('─', LARGEUR_CADRE + 2) + RESET);
    }

    /**
     * Affiche simplement les 9 bornes du plateau
     * @param plateau plateau à afficher
     */
    public void afficherPlateau(Plateau plateau) {
        afficherPlateau(plateau, null, null, -1, -1);
    }

    /**
     * Affiche le plateau complet en tableau Unicode avec couleurs, scores et pioches
     * @param plateau plateau de jeu
     * @param j1 premier joueur
     * @param j2 deuxième joueur
     * @param taillePiocheClan cartes restantes dans la pioche Clan
     * @param taillePiocheTactique cartes restantes dans la pioche Tactique (-1 si désactivée)
     */
    public void afficherPlateau(Plateau plateau, Joueur j1, Joueur j2,
                                int taillePiocheClan, int taillePiocheTactique) {
        if (plateau == null) {
            return;
        }
        String nomJ1 = (j1 != null) ? j1.getNom() : "Joueur 1";
        String nomJ2 = (j2 != null) ? j2.getNom() : "Joueur 2";

        System.out.println();
        if (j1 != null && j2 != null) {
            afficherBandeauEtat(j1, j2, taillePiocheClan, taillePiocheTactique);
        }

        String haut = DIM + "┌" + repeter('─', LARGEUR_COL_BORNE + 2)
                + "┬" + repeter('─', LARGEUR_COL_CAMP + 2)
                + "┬" + repeter('─', LARGEUR_COL_ETAT + 2)
                + "┬" + repeter('─', LARGEUR_COL_CAMP + 2) + "┐" + RESET;
        String milieu = DIM + "├" + repeter('─', LARGEUR_COL_BORNE + 2)
                + "┼" + repeter('─', LARGEUR_COL_CAMP + 2)
                + "┼" + repeter('─', LARGEUR_COL_ETAT + 2)
                + "┼" + repeter('─', LARGEUR_COL_CAMP + 2) + "┤" + RESET;
        String bas = DIM + "└" + repeter('─', LARGEUR_COL_BORNE + 2)
                + "┴" + repeter('─', LARGEUR_COL_CAMP + 2)
                + "┴" + repeter('─', LARGEUR_COL_ETAT + 2)
                + "┴" + repeter('─', LARGEUR_COL_CAMP + 2) + "┘" + RESET;
        String sep = DIM + "│" + RESET;

        System.out.println(haut);
        System.out.println(sep + " " + ajusterTexteAnsi(GRAS + "Borne" + RESET, LARGEUR_COL_BORNE)
                + " " + sep + " " + ajusterTexteAnsi(COULEUR_J1 + tronquerTexte(nomJ1, LARGEUR_COL_CAMP) + RESET, LARGEUR_COL_CAMP)
                + " " + sep + " " + ajusterTexteAnsi(GRAS + "Etat" + RESET, LARGEUR_COL_ETAT)
                + " " + sep + " " + ajusterTexteAnsi(COULEUR_J2 + tronquerTexte(nomJ2, LARGEUR_COL_CAMP) + RESET, LARGEUR_COL_CAMP)
                + " " + sep);
        System.out.println(milieu);

        for (Borne borne : plateau.getBornes()) {
            String colBorne = centrerTexteAnsi(GRAS + "B" + borne.getNumero() + RESET, LARGEUR_COL_BORNE);
            String colJ1 = formaterCartesCamp(borne.getCartesJoueur1(), borne.getCapaciteMax());
            String colJ2 = formaterCartesCamp(borne.getCartesJoueur2(), borne.getCapaciteMax());
            String colEtat = formaterEtatBorne(borne, j1, j2);

            System.out.println(sep + " " + ajusterTexteAnsi(colBorne, LARGEUR_COL_BORNE)
                    + " " + sep + " " + ajusterTexteAnsi(colJ1, LARGEUR_COL_CAMP)
                    + " " + sep + " " + ajusterTexteAnsi(colEtat, LARGEUR_COL_ETAT)
                    + " " + sep + " " + ajusterTexteAnsi(colJ2, LARGEUR_COL_CAMP)
                    + " " + sep);
        }
        System.out.println(bas);

        List<Carte> defausse = plateau.getDefausse();
        if (!defausse.isEmpty()) {
            System.out.println("  " + DIM + "Defausse (" + defausse.size() + ") : " + RESET
                    + formaterCartesCamp(defausse));
        }
        System.out.println();
    }

    private void afficherBandeauEtat(Joueur j1, Joueur j2, int taillePiocheClan, int taillePiocheTactique) {
        StringBuilder contenu = new StringBuilder();
        contenu.append(" ")
                .append(COULEUR_J1).append(tronquerTexte(j1.getNom(), 17)).append(RESET)
                .append(" : ").append(GRAS).append(j1.getScore()).append(" pts").append(RESET)
                .append(DIM).append("  -  ").append(RESET)
                .append(COULEUR_J2).append(tronquerTexte(j2.getNom(), 17)).append(RESET)
                .append(" : ").append(GRAS).append(j2.getScore()).append(" pts").append(RESET);

        if (taillePiocheClan >= 0) {
            contenu.append(DIM).append("  │  ").append(RESET)
                    .append("Pioche Clan : ").append(GRAS).append(taillePiocheClan).append(RESET);
        }
        if (taillePiocheTactique >= 0) {
            contenu.append(DIM).append("  │  ").append(RESET)
                    .append("Tactique : ").append(COULEUR_TACTIQUE).append(taillePiocheTactique).append(RESET);
        }

        String barre = repeter('─', LARGEUR_CADRE);
        System.out.println(DIM + "╭" + barre + "╮" + RESET);
        System.out.println(DIM + "│" + RESET + ajusterTexteAnsi(contenu.toString(), LARGEUR_CADRE) + DIM + "│" + RESET);
        System.out.println(DIM + "╰" + barre + "╯" + RESET);
    }

    private String formaterEtatBorne(Borne borne, Joueur j1, Joueur j2) {
        if (borne.estRevendiquee()) {
            Joueur prop = borne.getProprietaire();
            String couleurProp = (j1 != null && prop.equals(j1))
                    ? COULEUR_J1
                    : ((j2 != null && prop.equals(j2)) ? COULEUR_J2 : COULEUR_SUCCES);
            String nom = tronquerTexte(prop.getNom(), LARGEUR_COL_ETAT - 2);
            return couleurProp + "★ " + nom + RESET;
        }
        boolean cm = borne.estColinMaillard();
        boolean boue = borne.getCapaciteMax() > 3;
        if (cm && boue) {
            return DIM + "Libre " + RESET + COULEUR_ACCENT + "[CM/Boue]" + RESET;
        }
        if (cm) {
            return DIM + "Libre " + RESET + COULEUR_ACCENT + "[CM]" + RESET;
        }
        if (boue) {
            return DIM + "Libre " + RESET + COULEUR_ACCENT + "[Boue]" + RESET;
        }
        return DIM + "Libre" + RESET;
    }

    /**
     * Affiche les cartes actuellement en main du joueur avec codes couleur et rappels tactiques
     * @param joueur joueur concerné
     */
    public void afficherMain(Joueur joueur) {
        if (joueur == null) {
            return;
        }
        List<Carte> cartes = joueur.getMain().getCartes();
        System.out.println(GRAS + "  Main de " + joueur.getNom() + RESET
                + DIM + " (" + cartes.size() + " carte" + (cartes.size() > 1 ? "s" : "") + ") :" + RESET);
        if (cartes.isEmpty()) {
            System.out.println(DIM + "    (vide)" + RESET);
            return;
        }

        final int cartesParLigne = 3;
        final int largeurColMain = 28;
        StringBuilder ligne = new StringBuilder("    ");
        Set<CapaciteTactique> tactiquesEnMain = new LinkedHashSet<>();

        for (int i = 0; i < cartes.size(); i++) {
            Carte c = cartes.get(i);
            if (c instanceof Tactique t) {
                tactiquesEnMain.add(t.getCapacite());
            }
            String etiquette = DIM + "[" + (i + 1) + "] " + RESET + formaterCarteMain(c);
            if ((i + 1) % cartesParLigne == 0 || i == cartes.size() - 1) {
                ligne.append(etiquette);
                System.out.println(ligne);
                ligne = new StringBuilder("    ");
            } else {
                ligne.append(ajusterTexteAnsi(etiquette, largeurColMain));
            }
        }

        for (CapaciteTactique cap : tactiquesEnMain) {
            System.out.println("    " + COULEUR_TACTIQUE + "↳ " + cap.getNom() + RESET
                    + DIM + " : " + cap.getDescription() + RESET);
        }
    }

    /**
     * Affiche un message normal dans la console
     * @param message texte à afficher
     */
    public void afficherMessage(String message) {
        System.out.println(message);
    }

    /**
     * Affiche un message d'erreur dans la console
     * @param message texte de l'erreur
     */
    public void afficherErreur(String message) {
        System.out.println(COULEUR_ERREUR + "[Erreur] " + message + RESET);
    }

    /**
     * Affiche l'encadré final avec le nom du gagnant
     * @param gagnant joueur vainqueur ou null si match nul
     */
    public void afficherVainqueur(Joueur gagnant) {
        String barre = repeter('─', LARGEUR_CADRE);
        String msg = (gagnant == null)
                ? "Match nul."
                : "★  Victoire de " + gagnant.getNom() + " !  ★";
        System.out.println();
        System.out.println(COULEUR_SUCCES + "╭" + barre + "╮" + RESET);
        System.out.println(COULEUR_SUCCES + "│" + RESET
                + centrerTexteAnsi(COULEUR_SUCCES + msg + RESET, LARGEUR_CADRE)
                + COULEUR_SUCCES + "│" + RESET);
        System.out.println(COULEUR_SUCCES + "╰" + barre + "╯" + RESET);
    }

    /**
     * Demande au joueur humain de choisir une carte à jouer ou 0 pour quitter
     * @param joueur joueur qui doit choisir
     * @return carte choisie ou null si sortie demandée
     */
    public Carte demanderChoixCarte(Joueur joueur) {
        return demanderChoixCarte(joueur, false);
    }

    /**
     * Demande au joueur humain de choisir une carte à jouer avec option de passer
     * @param joueur joueur qui doit choisir
     * @param peutPasser indique si le joueur est autorisé à passer son tour
     * @return carte choisie ou null si sortie demandée
     */
    public Carte demanderChoixCarte(Joueur joueur, boolean peutPasser) {
        if (joueur == null || joueur.getMain().estVide()) {
            throw new IllegalStateException("La main du joueur est vide.");
        }
        System.out.println();
        afficherMain(joueur);
        int taille = joueur.getMain().getTaille();
        while (true) {
            String invite = peutPasser
                    ? "  Choisissez une carte (1-" + taille + "), ou 0 pour quitter : "
                    : "  Choisissez une carte (1-" + taille + ") ou 0 pour quitter : ";
            System.out.print(invite);
            String ligne = scanner.nextLine().trim().toLowerCase();
            if (ligne.equals("0") || ligne.equals("q")) {
                return null;
            }
            int choix = parserEntier(ligne);
            if (choix >= 1 && choix <= taille) {
                return joueur.getMain().getCarte(choix - 1);
            }
            afficherErreur("Choix invalide. Entrez un nombre entre 1 et " + taille + ", ou 0 pour quitter.");
        }
    }

    /**
     * Demande au joueur de choisir une carte de sa main sans option de sortie
     * @param joueur joueur concerné
     * @param message texte d'invite affiché
     * @return carte choisie dans la main
     */
    public Carte demanderChoixCarteEnMain(Joueur joueur, String message) {
        if (joueur == null || joueur.getMain().estVide()) {
            throw new IllegalStateException("La main du joueur est vide.");
        }
        afficherMain(joueur);
        int taille = joueur.getMain().getTaille();
        while (true) {
            System.out.print("  " + message + " (1-" + taille + ") : ");
            int choix = lireEntier();
            if (choix >= 1 && choix <= taille) {
                return joueur.getMain().getCarte(choix - 1);
            }
            afficherErreur("Choix invalide. Entrez un nombre entre 1 et " + taille + ".");
        }
    }

    /**
     * Demande au joueur de choisir une borne parmi une liste de bornes éligibles
     * @param bornes liste des bornes autorisées
     * @param message texte d'invite affiché
     * @return borne sélectionnée
     */
    public Borne demanderChoixBorneParmi(List<Borne> bornes, String message) {
        if (bornes == null || bornes.isEmpty()) {
            throw new IllegalArgumentException("La liste des bornes eligibles ne peut pas etre vide.");
        }
        System.out.println("  " + message);
        for (Borne borne : bornes) {
            System.out.println("    " + GRAS + "Borne " + borne.getNumero() + RESET
                    + DIM + " │ J1: " + RESET + formaterCartesCamp(borne.getCartesJoueur1(), borne.getCapaciteMax())
                    + DIM + " │ J2: " + RESET + formaterCartesCamp(borne.getCartesJoueur2(), borne.getCapaciteMax()));
        }
        while (true) {
            System.out.print("  Numero de la borne : ");
            int numero = lireEntier();
            for (Borne borne : bornes) {
                if (borne.getNumero() == numero) {
                    return borne;
                }
            }
            afficherErreur("Borne non eligible. Choisissez parmi les bornes proposees.");
        }
    }

    /**
     * Demande au joueur de choisir une carte parmi celles éligibles sur une borne
     * @param borne borne concernée
     * @param cartesEligibles cartes sélectionnables sur cette borne
     * @param message texte d'invite affiché
     * @return carte sélectionnée
     */
    public Carte demanderChoixCarteSurBorne(Borne borne, List<Carte> cartesEligibles, String message) {
        if (cartesEligibles == null || cartesEligibles.isEmpty()) {
            throw new IllegalArgumentException("Aucune carte eligible sur la borne.");
        }
        System.out.println("  " + message + " (Borne " + borne.getNumero() + ")");
        for (int i = 0; i < cartesEligibles.size(); i++) {
            System.out.println("    " + DIM + "[" + (i + 1) + "] " + RESET + formaterCarteMain(cartesEligibles.get(i)));
        }
        while (true) {
            System.out.print("  Choix de la carte (1-" + cartesEligibles.size() + ") : ");
            int choix = lireEntier();
            if (choix >= 1 && choix <= cartesEligibles.size()) {
                return cartesEligibles.get(choix - 1);
            }
            afficherErreur("Choix invalide. Entrez un nombre entre 1 et " + cartesEligibles.size() + ".");
        }
    }

    /**
     * Demande au joueur le numéro d'une borne libre non pleine entre 1 et 9
     * @param plateau plateau actuel
     * @param indexJoueur numéro du joueur (1 ou 2)
     * @return numéro de borne choisi
     */
    public int demanderChoixBorne(Plateau plateau, int indexJoueur) {
        if (plateau == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas etre null.");
        }
        while (true) {
            System.out.print("  Choisissez le numero de la borne (1-9) : ");
            int numero = lireEntier();
            if (numero < 1 || numero > Plateau.NOMBRE_BORNES) {
                afficherErreur("Numero de borne invalide (attendu entre 1 et 9).");
                continue;
            }
            Borne borne = plateau.getBorne(numero);
            if (borne.estRevendiquee()) {
                afficherErreur("Cette borne est deja revendiquee.");
                continue;
            }
            if (borne.estCompletPour(indexJoueur)) {
                afficherErreur("Votre cote sur cette borne est deja plein.");
                continue;
            }
            return numero;
        }
    }

    /**
     * Demande au joueur le numéro d'une borne non revendiquée entre 1 et 9
     * @param plateau plateau actuel
     * @return numéro de la borne choisie
     */
    public int demanderChoixBorneNonRevendiquee(Plateau plateau) {
        if (plateau == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas etre null.");
        }
        while (true) {
            System.out.print("  Choisissez le numero d'une borne libre (1-9) : ");
            int numero = lireEntier();
            if (numero < 1 || numero > Plateau.NOMBRE_BORNES) {
                afficherErreur("Numero de borne invalide (attendu entre 1 et 9).");
                continue;
            }
            Borne borne = plateau.getBorne(numero);
            if (borne.estRevendiquee()) {
                afficherErreur("Cette borne est deja revendiquee.");
                continue;
            }
            return numero;
        }
    }

    /**
     * Demande dans quelle pioche le joueur souhaite tirer une carte
     * @param clanDisponible true si la pioche Clan n'est pas vide
     * @param tactiqueDisponible true si la pioche Tactique n'est pas vide
     * @return 1 pour Clan, 2 pour Tactique
     */
    public int demanderChoixPioche(boolean clanDisponible, boolean tactiqueDisponible) {
        if (!clanDisponible && !tactiqueDisponible) {
            throw new IllegalStateException("Les deux pioches sont vides.");
        }
        if (clanDisponible && !tactiqueDisponible) {
            return 1;
        }
        if (!clanDisponible) {
            return 2;
        }
        while (true) {
            System.out.print("  Dans quelle pioche voulez-vous piocher ? (1: Clan, 2: "
                    + COULEUR_TACTIQUE + "Tactique" + RESET + ") : ");
            int choix = lireEntier();
            if (choix == 1 || choix == 2) {
                return choix;
            }
            afficherErreur("Choix invalide. Tapez 1 pour Clan ou 2 pour Tactique.");
        }
    }

    /**
     * Demande au joueur de choisir une couleur parmi les 6 disponibles
     * @return couleur choisie
     */
    public Couleur demanderCouleur() {
        Couleur[] couleurs = Couleur.values();
        while (true) {
            System.out.println("  Couleurs disponibles :");
            for (int i = 0; i < couleurs.length; i++) {
                System.out.println("    " + DIM + (i + 1) + ". " + RESET
                        + codeCouleur(couleurs[i]) + GRAS + couleurs[i].getNom() + RESET);
            }
            System.out.print("  Choisissez une couleur (1-" + couleurs.length + ") : ");
            int choix = lireEntier();
            if (choix >= 1 && choix <= couleurs.length) {
                return couleurs[choix - 1];
            }
            afficherErreur("Choix de couleur invalide.");
        }
    }

    /**
     * Demande un nombre entier compris entre min et max
     * @param min borne minimale incluse
     * @param max borne maximale incluse
     * @return entier saisi
     */
    public int demanderValeur(int min, int max) {
        while (true) {
            System.out.print("  Choisissez une valeur (" + min + "-" + max + ") : ");
            int valeur = lireEntier();
            if (valeur >= min && valeur <= max) {
                return valeur;
            }
            afficherErreur("Valeur invalide. Entrez un entier entre " + min + " et " + max + ".");
        }
    }

    /**
     * Pose une question fermée oui/non au joueur
     * @param question texte de la question
     * @return true pour oui, false pour non
     */
    public boolean demanderConfirmation(String question) {
        while (true) {
            System.out.print(question + " (o/n) : ");
            String ligne = scanner.nextLine().trim().toLowerCase();
            if (ligne.equals("o") || ligne.equals("oui")) {
                return true;
            }
            if (ligne.equals("n") || ligne.equals("non")) {
                return false;
            }
            afficherErreur("Reponse invalide. Tapez 'o' ou 'n'.");
        }
    }

    /**
     * Lit une ligne de texte ou renvoie une valeur par défaut si rien n'est saisi
     * @param invite texte affiché devant la saisie
     * @param valeurParDefaut valeur retournée si l'utilisateur appuie sur Entrée
     * @return texte saisi ou valeur par défaut
     */
    public String demanderTexte(String invite, String valeurParDefaut) {
        System.out.print(invite + " : ");
        String saisie = scanner.nextLine().trim();
        return saisie.isEmpty() ? valeurParDefaut : saisie;
    }

    /**
     * Affiche la liste des sauvegardes avec date et heure et fait choisir l'utilisateur
     * @param sauvegardes liste des fichiers disponibles
     * @return fichier choisi ou null si annulé ou liste vide
     */
    public File demanderChoixSauvegarde(List<File> sauvegardes) {
        if (sauvegardes == null || sauvegardes.isEmpty()) {
            afficherMessage("Aucune sauvegarde trouvee.");
            return null;
        }
        SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        System.out.println(GRAS + "  Sauvegardes disponibles :" + RESET);
        for (int i = 0; i < sauvegardes.size(); i++) {
            File fichier = sauvegardes.get(i);
            String date = formatDate.format(new Date(fichier.lastModified()));
            System.out.println("    " + DIM + "[" + (i + 1) + "] " + RESET + fichier.getName()
                    + DIM + " (" + date + ")" + RESET);
        }
        while (true) {
            System.out.print("  Choisissez une sauvegarde (1-" + sauvegardes.size() + ") ou 0 pour annuler : ");
            int choix = lireEntier();
            if (choix == 0) {
                return null;
            }
            if (choix >= 1 && choix <= sauvegardes.size()) {
                return sauvegardes.get(choix - 1);
            }
            afficherErreur("Choix invalide. Entrez un nombre entre 1 et " + sauvegardes.size() + ", ou 0 pour annuler.");
        }
    }

    /**
     * Affiche le menu de fin de partie et lit le choix du joueur
     * @return 1 pour relancer avec les mêmes paramètres, 2 pour nouveaux paramètres, 3 pour charger, 4 pour quitter
     */
    public int demanderMenuFinPartie() {
        System.out.println();
        System.out.println(GRAS + "Que souhaitez-vous faire ?" + RESET);
        System.out.println("  " + COULEUR_SUCCES + "[1]" + RESET + " Relancer avec les memes parametres");
        System.out.println("  " + COULEUR_TACTIQUE + "[2]" + RESET + " Relancer avec de nouveaux parametres");
        System.out.println("  " + COULEUR_ACCENT + "[3]" + RESET + " Charger une partie");
        System.out.println("  " + DIM + "[4]" + RESET + " Quitter");
        while (true) {
            System.out.print("Votre choix (1-4) : ");
            int choix = lireEntier();
            if (choix >= 1 && choix <= 4) {
                return choix;
            }
            afficherErreur("Choix invalide. Entrez un nombre entre 1 et 4.");
        }
    }

    private int lireEntier() {
        return parserEntier(scanner.nextLine().trim());
    }

    private int parserEntier(String texte) {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String formaterCartesCamp(List<Carte> cartes) {
        if (cartes.isEmpty()) {
            return DIM + "-" + RESET;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cartes.size(); i++) {
            sb.append(formaterCarteCourte(cartes.get(i)));
            if (i < cartes.size() - 1) {
                sb.append(DIM).append(", ").append(RESET);
            }
        }
        return sb.toString();
    }

    private String formaterCartesCamp(List<Carte> cartes, int capaciteMax) {
        String sep = (capaciteMax >= 4) ? " " : "  ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < capaciteMax; i++) {
            if (i > 0) {
                sb.append(sep);
            }
            if (i < cartes.size()) {
                sb.append(formaterCarteCourte(cartes.get(i)));
            } else {
                sb.append(DIM).append("·").append(RESET);
            }
        }
        return sb.toString();
    }

    private String formaterCarteCourte(Carte carte) {
        if (!carte.estTactique()) {
            String nomCouleur = carte.getCouleur().getNom();
            String abrev = nomCouleur.length() >= 3 ? nomCouleur.substring(0, 3) : nomCouleur;
            return codeCouleur(carte.getCouleur()) + GRAS + carte.getValeur() + " " + abrev + RESET;
        }
        Tactique t = (Tactique) carte;
        return COULEUR_TACTIQUE + formaterNomTactiqueCourt(t.getCapacite()) + RESET;
    }

    private String formaterCarteMain(Carte carte) {
        if (!carte.estTactique()) {
            return codeCouleur(carte.getCouleur()) + GRAS
                    + carte.getValeur() + " " + carte.getCouleur().getNom() + RESET;
        }
        Tactique t = (Tactique) carte;
        return COULEUR_TACTIQUE + "★ " + t.getCapacite().getNom() + RESET;
    }

    private String formaterNomTactiqueCourt(CapaciteTactique capacite) {
        switch (capacite) {
            case JOKER:
                return "★Joker";
            case ESPION:
                return "★Espion";
            case PORTE_BOUCLIER:
                return "★Boucl";
            case CHAMPION:
                return "★Champ";
            default:
                return "★" + capacite.getNom();
        }
    }

    private String codeCouleur(Couleur couleur) {
        if (couleur == null) {
            return "";
        }
        switch (couleur) {
            case ROUGE:
                return COULEUR_ROUGE;
            case BLEU:
                return COULEUR_BLEU;
            case VERT:
                return COULEUR_VERT;
            case JAUNE:
                return COULEUR_JAUNE;
            case VIOLET:
                return COULEUR_VIOLET;
            case MARRON:
                return COULEUR_MARRON;
            default:
                return "";
        }
    }

    private String retirerAnsi(String texte) {
        if (texte == null) {
            return "";
        }
        return texte.replaceAll("\u001B\\[[0-9;]*m", "");
    }

    private int longueurVisible(String texte) {
        return retirerAnsi(texte).length();
    }

    private String tronquerTexte(String texte, int largeur) {
        if (texte == null) {
            return "";
        }
        if (texte.length() <= largeur) {
            return texte;
        }
        if (largeur <= 3) {
            return texte.substring(0, Math.max(0, largeur));
        }
        return texte.substring(0, largeur - 3) + "...";
    }

    private String ajusterTexteAnsi(String texteAnsi, int largeur) {
        if (texteAnsi == null) {
            texteAnsi = "";
        }
        int visible = longueurVisible(texteAnsi);
        if (visible > largeur) {
            return tronquerTexte(retirerAnsi(texteAnsi), largeur);
        }
        if (visible == largeur) {
            return texteAnsi;
        }
        return texteAnsi + repeter(' ', largeur - visible);
    }

    private String centrerTexteAnsi(String texteAnsi, int largeur) {
        int visible = longueurVisible(texteAnsi);
        if (visible >= largeur) {
            return ajusterTexteAnsi(texteAnsi, largeur);
        }
        int gauche = (largeur - visible) / 2;
        int droite = largeur - visible - gauche;
        return repeter(' ', gauche) + texteAnsi + repeter(' ', droite);
    }

    private String repeter(char c, int fois) {
        StringBuilder sb = new StringBuilder(Math.max(0, fois));
        for (int i = 0; i < fois; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
