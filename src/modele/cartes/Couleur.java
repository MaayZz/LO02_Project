package modele.cartes;

/**
 * Couleurs possibles pour les cartes Clan du jeu
 */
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

    /**
     * Retourne le nom lisible de la couleur
     * @return nom de la couleur
     */
    public String getNom() {
        return nom;
    }

    @Override
    public String toString() {
        return nom;
    }
}
