/**
 * Liste des capacités spéciales des cartes Tactiques
 */
public enum CapaciteTactique {
    JOKER("Joker", CategorieTactique.TROUPE_ELITE, "Carte Clan de couleur et de valeur (1 a 9) au choix."),
    ESPION("Espion", CategorieTactique.TROUPE_ELITE, "Carte Clan de valeur 7 et de couleur au choix."),
    PORTE_BOUCLIER("Porte-Bouclier", CategorieTactique.TROUPE_ELITE, "Carte Clan de valeur 1, 2 ou 3 et de couleur au choix."),
    COLIN_MAILLARD("Colin-Maillard", CategorieTactique.MODE_COMBAT, "Seule la somme des valeurs compte sur cette borne."),
    COMBAT_DE_BOUE("Combat de Boue", CategorieTactique.MODE_COMBAT, "La borne passe a 4 cartes par cote."),
    CHASSEUR_DE_TETE("Chasseur de Tete", CategorieTactique.RUSE, "Piochez 3 cartes puis remettez 2 cartes sous les pioches."),
    STRATEGE("Stratege", CategorieTactique.RUSE, "Deplacez ou defaussez une de vos cartes d'une borne libre."),
    BANSHEE("Banshee", CategorieTactique.RUSE, "Defaussez une carte adverse d'une borne libre."),
    TRAITRE("Traitre", CategorieTactique.RUSE, "Prenez une carte Clan adverse d'une borne libre vers votre cote.");

    /**
     * Famille de la carte Tactique
     */
    public enum CategorieTactique {
        TROUPE_ELITE,
        MODE_COMBAT,
        RUSE
    }

    private final String nom;
    private final CategorieTactique categorie;
    private final String description;

    CapaciteTactique(String nom, CategorieTactique categorie, String description) {
        this.nom = nom;
        this.categorie = categorie;
        this.description = description;
    }

    /**
     * Retourne le nom de la carte Tactique
     * @return nom de la capacité
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne la catégorie de la capacité
     * @return catégorie de la carte
     */
    public CategorieTactique getCategorie() {
        return categorie;
    }

    /**
     * Retourne le texte d'explication de l'effet
     * @return description de l'effet
     */
    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return nom;
    }
}
