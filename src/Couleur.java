public enum Couleur {
    ROUGE("Rouge"),
    BLEU("Bleu"),
    VERT("Vert"),
    JAUNE("Jaune"),
    VIOLET("Violet"),
    MARRON("Marron");

    private final String nom;

    Couleur(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    @Override
    public String toString() {
        return nom;
    }
}
