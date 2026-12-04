import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Partie implements Serializable {
    private static final long serialVersionUID = 1L;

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
        // TODO: Valider nbreMancheGagnante (> 0), initialiser les champs et recuperer Parametre.getParametre().
        this.nbreMancheGagnante = nbreMancheGagnante;
        this.scoreJoueur1 = 0;
        this.scoreJoueur2 = 0;
        this.manches = new ArrayList<>();
        this.parametre = Parametre.getParametre();
        this.vue = vue;
    }

    public void configurerPartie() {
        // TODO: Demander via VueConsole le type de chaque joueur (Physique ou Virtuel avec Aleatoire/Simple),
        // le nombre de manches gagnantes, l'activation de la variante tactique et l'activation des extensions dans Parametre.
    }

    public void demarrerPartie() {
        // TODO: Boucler sur les manches tant que aucun joueur n'a atteint nbreMancheGagnante.
        // TODO: Pour chaque manche : creer Manche, appeler distribuerCarte(), boucler sur jouerTour() jusqu'a verifierFinManche() != null,
        // proposer la sauvegarde en cours de partie et afficher le vainqueur final via vue.afficherVainqueur(...).
    }

    public void sauvegarderPartie(String cheminFichier) {
        // TODO: Appeler GestionnaireSauvegarde.sauvegarder(this, cheminFichier) et gerer les erreurs d'entree/sortie via vue.
    }

    public static Partie chargerPartie(String cheminFichier) {
        // TODO: Appeler GestionnaireSauvegarde.charger(cheminFichier), reattacher la VueConsole aux joueurs Physique si besoin et retourner la Partie.
        return null;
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
        // TODO: Proposer au joueur de demarrer une nouvelle partie ou de charger une partie sauvegardee, puis lancer demarrerPartie().
    }
}
