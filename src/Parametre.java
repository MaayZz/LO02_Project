import java.io.Serializable;

public class Parametre implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Parametre parametrePartie;

    private boolean activerVariante;
    private boolean modeExtension;

    private Parametre() {
        this.activerVariante = false;
        this.modeExtension = false;
    }

    public static Parametre getParametre() {
        if (parametrePartie == null) {
            parametrePartie = new Parametre();
        }
        return parametrePartie;
    }

    public boolean estVarianteActive() {
        return activerVariante;
    }

    public void setActiverVariante(boolean activerVariante) {
        this.activerVariante = activerVariante;
    }

    public boolean estExtensionActive() {
        return modeExtension;
    }

    public void setModeExtension(boolean modeExtension) {
       this.modeExtension = modeExtension;
    }

    private Object readResolve() { // Assure que la sérialisation ne crée pas de nouvelle instance
        parametrePartie = this;
        return parametrePartie;
    }
}
