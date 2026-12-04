import java.io.Serializable;

public class Parametre implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Parametre parametrePartie;

    private boolean activerVariante;
    private boolean modeExtension;

    private Parametre() {
        // TODO: Initialiser les parametres par defaut (variante et extension desactivees au depart).
    }

    public static Parametre getParametre() {
        // TODO: Retourner l'instance unique (patron Singleton), en la creant si elle est null.
        return null;
    }

    public boolean estVarianteActive() {
        // TODO: Retourner true si la variante tactique est activee.
        return activerVariante;
    }

    public void setActiverVariante(boolean activerVariante) {
        // TODO: Mettre a jour l'activation de la variante tactique.
    }

    public boolean estExtensionActive() {
        // TODO: Retourner true si les cartes d'extension sont activees.
        return modeExtension;
    }

    public void setModeExtension(boolean modeExtension) {
        // TODO: Mettre a jour l'activation du mode extension.
    }
}
