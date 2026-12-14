import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class VueConsole {
    private static final int LARGEUR_COL_BORNE = 7;
    private static final int LARGEUR_COL_CAMP = 26;
    private static final int LARGEUR_COL_ETAT = 20;

    private final Scanner scanner;

    public VueConsole() {
        this.scanner = new Scanner(System.in);
    }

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

    public void afficherEtape(String message, int pauseMs) {
        System.out.println(message);
        pause(pauseMs);
    }

    public void afficherBanniere() {
        System.out.println("+==================================================================+");
        System.out.println("|                         SCHOTTEN TOTTEN                          |");
        System.out.println("+==================================================================+");
    }

    public void afficherSeparateur() {
        System.out.println("+------------------------------------------------------------------+");
    }

    public void afficherPlateau(Plateau plateau) {
        afficherPlateau(plateau, null, null, -1, -1);
    }

    public void afficherPlateau(Plateau plateau, Joueur j1, Joueur j2,
                                int taillePiocheClan, int taillePiocheTactique) {
        if (plateau == null) {
            return;
        }
        String nomJ1 = (j1 != null) ? j1.getNom() : "Joueur 1";
        String nomJ2 = (j2 != null) ? j2.getNom() : "Joueur 2";

        String ligneBord = "+" + repeter('-', LARGEUR_COL_BORNE + 2)
                + "+" + repeter('-', LARGEUR_COL_CAMP + 2)
                + "+" + repeter('-', LARGEUR_COL_ETAT + 2)
                + "+" + repeter('-', LARGEUR_COL_CAMP + 2) + "+";

        System.out.println();
        System.out.println(ligneBord);
        System.out.println("| " + ajusterTexte("Borne", LARGEUR_COL_BORNE)
                + " | " + ajusterTexte(nomJ1, LARGEUR_COL_CAMP)
                + " | " + ajusterTexte("Etat", LARGEUR_COL_ETAT)
                + " | " + ajusterTexte(nomJ2, LARGEUR_COL_CAMP) + " |");
        System.out.println(ligneBord);

        for (Borne borne : plateau.getBornes()) {
            String colBorne = "B" + borne.getNumero() + " (" + borne.getCapaciteMax() + ")";
            String colJ1 = formaterCartesCamp(borne.getCartesJoueur1());
            String colJ2 = formaterCartesCamp(borne.getCartesJoueur2());
            String colEtat = borne.estRevendiquee()
                    ? "Gagnee: " + borne.getProprietaire().getNom()
                    : "Libre";

            System.out.println("| " + ajusterTexte(colBorne, LARGEUR_COL_BORNE)
                    + " | " + ajusterTexte(colJ1, LARGEUR_COL_CAMP)
                    + " | " + ajusterTexte(colEtat, LARGEUR_COL_ETAT)
                    + " | " + ajusterTexte(colJ2, LARGEUR_COL_CAMP) + " |");
        }
        System.out.println(ligneBord);

        if (j1 != null && j2 != null) {
            StringBuilder infos = new StringBuilder();
            infos.append("Scores : ").append(j1.getNom()).append(" ").append(j1.getScore())
                    .append(" | ").append(j2.getNom()).append(" ").append(j2.getScore());
            if (taillePiocheClan >= 0) {
                infos.append("   ||   Pioche Clan : ").append(taillePiocheClan);
            }
            if (taillePiocheTactique >= 0) {
                infos.append(" | Pioche Tactique : ").append(taillePiocheTactique);
            }
            System.out.println(infos);
        }
    }

    public void afficherMain(Joueur joueur) {
        if (joueur == null) {
            return;
        }
        System.out.println("Main de " + joueur.getNom() + " :");
        List<Carte> cartes = joueur.getMain().getCartes();
        if (cartes.isEmpty()) {
            System.out.println("  (vide)");
            return;
        }
        StringBuilder sb = new StringBuilder("  ");
        for (int i = 0; i < cartes.size(); i++) {
            sb.append("[").append(i + 1).append("] ").append(cartes.get(i));
            if (i < cartes.size() - 1) {
                sb.append("   ");
            }
        }
        System.out.println(sb);
    }

    public void afficherMessage(String message) {
        System.out.println(message);
    }

    public void afficherErreur(String message) {
        System.out.println("[Erreur] " + message);
    }

    public void afficherVainqueur(Joueur gagnant) {
        System.out.println();
        System.out.println("+==================================================================+");
        if (gagnant == null) {
            System.out.println("|                            Match nul.                            |");
        } else {
            String msg = "Victoire de " + gagnant.getNom() + " !";
            System.out.println("| " + ajusterTexte(msg, 64) + " |");
        }
        System.out.println("+==================================================================+");
    }

    public Carte demanderChoixCarte(Joueur joueur) {
        if (joueur == null || joueur.getMain().estVide()) {
            throw new IllegalStateException("La main du joueur est vide.");
        }
        afficherMain(joueur);
        int taille = joueur.getMain().getTaille();
        while (true) {
            System.out.print("Choisissez une carte (1-" + taille + ") ou 0 pour quitter : ");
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

    public int demanderChoixBorne(Plateau plateau, int indexJoueur) {
        if (plateau == null) {
            throw new IllegalArgumentException("Le plateau ne peut pas etre null.");
        }
        while (true) {
            System.out.print("Choisissez le numero de la borne (1-9) : ");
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
            System.out.print("Dans quelle pioche voulez-vous piocher ? (1: Clan, 2: Tactique) : ");
            int choix = lireEntier();
            if (choix == 1 || choix == 2) {
                return choix;
            }
            afficherErreur("Choix invalide. Tapez 1 pour Clan ou 2 pour Tactique.");
        }
    }

    public Couleur demanderCouleur() {
        Couleur[] couleurs = Couleur.values();
        while (true) {
            System.out.println("Couleurs disponibles :");
            for (int i = 0; i < couleurs.length; i++) {
                System.out.println((i + 1) + ". " + couleurs[i].getNom());
            }
            System.out.print("Choisissez une couleur (1-" + couleurs.length + ") : ");
            int choix = lireEntier();
            if (choix >= 1 && choix <= couleurs.length) {
                return couleurs[choix - 1];
            }
            afficherErreur("Choix de couleur invalide.");
        }
    }

    public int demanderValeur(int min, int max) {
        while (true) {
            System.out.print("Choisissez une valeur (" + min + "-" + max + ") : ");
            int valeur = lireEntier();
            if (valeur >= min && valeur <= max) {
                return valeur;
            }
            afficherErreur("Valeur invalide. Entrez un entier entre " + min + " et " + max + ".");
        }
    }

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

    public String demanderTexte(String invite, String valeurParDefaut) {
        System.out.print(invite + " : ");
        String saisie = scanner.nextLine().trim();
        return saisie.isEmpty() ? valeurParDefaut : saisie;
    }

    public File demanderChoixSauvegarde(List<File> sauvegardes) {
        if (sauvegardes == null || sauvegardes.isEmpty()) {
            afficherMessage("Aucune sauvegarde trouvee.");
            return null;
        }
        SimpleDateFormat formatDate = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        System.out.println("Sauvegardes disponibles :");
        for (int i = 0; i < sauvegardes.size(); i++) {
            File fichier = sauvegardes.get(i);
            String date = formatDate.format(new Date(fichier.lastModified()));
            System.out.println("  [" + (i + 1) + "] " + fichier.getName() + " (" + date + ")");
        }
        while (true) {
            System.out.print("Choisissez une sauvegarde (1-" + sauvegardes.size() + ") ou 0 pour annuler : ");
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
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cartes.size(); i++) {
            sb.append(formaterCarteCourte(cartes.get(i)));
            if (i < cartes.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    private String formaterCarteCourte(Carte carte) {
        if (!carte.estTactique()) {
            String nomCouleur = carte.getCouleur().getNom();
            String abrev = nomCouleur.length() >= 3 ? nomCouleur.substring(0, 3) : nomCouleur;
            return carte.getValeur() + " " + abrev;
        }
        Tactique t = (Tactique) carte;
        return t.getCapacite().getNom();
    }

    private String ajusterTexte(String texte, int largeur) {
        if (texte == null) {
            texte = "";
        }
        if (texte.length() > largeur) {
            return texte.substring(0, largeur - 3) + "...";
        }
        StringBuilder sb = new StringBuilder(texte);
        while (sb.length() < largeur) {
            sb.append(' ');
        }
        return sb.toString();
    }

    private String repeter(char c, int fois) {
        StringBuilder sb = new StringBuilder(fois);
        for (int i = 0; i < fois; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
