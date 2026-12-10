import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class GestionnaireSauvegarde {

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

    public static Partie charger(String cheminFichier) throws IOException, ClassNotFoundException {
        if (cheminFichier == null || cheminFichier.trim().isEmpty()) {
            throw new IllegalArgumentException("Le chemin du fichier de chargement est invalide.");
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(cheminFichier))) {
            return (Partie) ois.readObject();
        }
    }
}