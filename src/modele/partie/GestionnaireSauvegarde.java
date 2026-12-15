package modele.partie;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Gère l'enregistrement et le chargement d'une partie sur disque
 */
public class GestionnaireSauvegarde {

    /**
     * Sauvegarde une partie dans un fichier binaire
     * @param partie partie à enregistrer
     * @param cheminFichier chemin du fichier cible
     * @throws IOException en cas d'erreur d'écriture
     */
    public static void sauvegarder(Partie partie, String cheminFichier) throws IOException {
        if (partie == null) {
            throw new IllegalArgumentException("La partie a sauvegarder ne peut pas etre null.");
        }
        if (cheminFichier == null || cheminFichier.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier de sauvegarde est invalide.");
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(cheminFichier))) {
            oos.writeObject(partie);
        }
    }

    /**
     * Charge une partie enregistrée depuis un fichier
     * @param cheminFichier chemin du fichier à lire
     * @return partie rechargée
     * @throws IOException en cas d'erreur de lecture
     * @throws ClassNotFoundException si une classe sauvegardée est introuvable
     */
    public static Partie charger(String cheminFichier) throws IOException, ClassNotFoundException {
        if (cheminFichier == null || cheminFichier.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier de chargement est invalide.");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cheminFichier))) {
            return (Partie) ois.readObject();
        }
    }
}