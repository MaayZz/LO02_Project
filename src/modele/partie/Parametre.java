package modele.partie;

import java.io.Serializable;

/**
 * Regroupe les paramètres globaux de la partie (patron Singleton)
 */
public class Parametre implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Parametre parametrePartie;

    private boolean activerVariante;
    private boolean modeExtension;

    private Parametre() {
        this.activerVariante = false;
        this.modeExtension = false;
    }

    /**
     * Retourne l'instance unique des paramètres
     * @return instance unique de Parametre
     */
    public static Parametre getParametre() {
        if (parametrePartie == null) {
            parametrePartie = new Parametre();
        }
        return parametrePartie;
    }

    /**
     * Indique si la variante Tactique est active
     * @return true si activée
     */
    public boolean estVarianteActive() {
        return activerVariante;
    }

    /**
     * Active ou désactive la variante Tactique
     * @param activerVariante nouvel état
     */
    public void setActiverVariante(boolean activerVariante) {
        this.activerVariante = activerVariante;
    }

    /**
     * Indique si les cartes d'extension sont activées
     * @return true si activées
     */
    public boolean estExtensionActive() {
        return modeExtension;
    }

    /**
     * Active ou désactive l'extension
     * @param modeExtension nouvel état
     */
    public void setModeExtension(boolean modeExtension) {
       this.modeExtension = modeExtension;
    }

    // Garde le même singleton après un chargement de sauvegarde
    private Object readResolve() {
        parametrePartie = this;
        return parametrePartie;
    }
}
