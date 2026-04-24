package jeu;

/**
 * Enumeration des commandes non directionnelles du jeu.
 */
public enum CommandeNonDirectionnelle implements Commande {
    AIDE("?", "? ou AIDE"),
    QUITTER("Q", "Q ou QUITTER"),
    RETOUR("R", "R ou RETOUR"),
    PRENDRE("PRENDRE", "PRENDRE objet"),
    DEPOSER("DEPOSER", "DEPOSER objet"),
    INVENTAIRE("I", "I ou INVENTAIRE"),
    EXAMINER("EXAMINER", "EXAMINER element"),
    UTILISER("UTILISER", "UTILISER objet"),
    OUVRIR("OUVRIR", "OUVRIR conteneur code"),
    PARLER("PARLER", "PARLER personnage"),
    PREPARER("PREPARER", "PREPARER ingredients"),
    TRAPPE("TRAPPE", "TRAPPE"),
    TELEPORTER("TELEPORTER", "TELEPORTER"),
    ACTIVER("ACTIVER", "ACTIVER PORTAIL"),
    SAUVEGARDER("SAUVEGARDER", "SAUVEGARDER nom"),
    CHARGER("CHARGER", "CHARGER nom"),
    PROFIL("PROFIL", "PROFIL"),
    STATS("STATS", "STATS"),
    TEST("T", "T ou TEST fichier");

    private final String abreviation;
    private final String description;

    CommandeNonDirectionnelle(String abreviation, String description) {
        this.abreviation = abreviation;
        this.description = description;
    }

    @Override
    public String getAbreviation() {
        return abreviation;
    }

    @Override
    public String getDescription() {
        return description;
    }
}
