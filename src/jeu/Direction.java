package jeu;

/**
 * Enumeration des directions possibles.
 */
public enum Direction implements Commande {
    NORD("N", "N ou NORD"),
    SUD("S", "S ou SUD"),
    EST("E", "E ou EST"),
    OUEST("O", "O ou OUEST");

    private final String abreviation;
    private final String description;

    Direction(String abreviation, String description) {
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

    /**
     * Retourne la direction opposee.
     *
     * @return la direction opposee
     */
    public Direction opposee() {
        return switch (this) {
            case NORD -> SUD;
            case SUD -> NORD;
            case EST -> OUEST;
            case OUEST -> EST;
        };
    }

    /**
     * Recherche une direction a partir du texte saisi.
     *
     * @param texte la commande
     * @return la direction ou {@code null}
     */
    public static Direction depuisCommande(String texte) {
        if (texte == null) {
            return null;
        }
        for (Direction direction : values()) {
            if (direction.name().equals(texte)
                    || direction.abreviation.equals(texte)) {
                return direction;
            }
        }
        return null;
    }
}
