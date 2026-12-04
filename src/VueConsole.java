import java.util.Scanner;

public class VueConsole {
    private final Scanner scanner;

    public VueConsole() {
        this.scanner = new Scanner(System.in);
    }

    public void afficherPlateau(Plateau plateau) {
        if (plateau == null) {
            return;
        }
        System.out.println(plateau);
    }

    public void afficherMain(Joueur joueur) {
        if (joueur == null) {
            return;
        }
        System.out.println("Main de " + joueur.getNom() + " : " + joueur.getMain());
    }

    public void afficherMessage(String message) {
        System.out.println(message);
    }

    public void afficherErreur(String message) {
        System.out.println("[Erreur] " + message);
    }

    public void afficherVainqueur(Joueur gagnant) {
        if (gagnant == null) {
            System.out.println("Match nul.");
        } else {
            System.out.println("Victoire de " + gagnant.getNom() + " !");
        }
    }

    public Carte demanderChoixCarte(Joueur joueur) {
        if (joueur == null || joueur.getMain().estVide()) {
            throw new IllegalStateException("La main du joueur est vide.");
        }
        afficherMain(joueur);
        int taille = joueur.getMain().getTaille();
        while (true) {
            System.out.print("Choisissez le numero de la carte a jouer (1-" + taille + ") : ");
            int choix = lireEntier();
            if (choix >= 1 && choix <= taille) {
                return joueur.getMain().getCarte(choix - 1);
            }
            afficherErreur("Choix invalide. Entrez un nombre entre 1 et " + taille + ".");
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

    private int lireEntier() {
        String ligne = scanner.nextLine().trim();
        try {
            return Integer.parseInt(ligne);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
