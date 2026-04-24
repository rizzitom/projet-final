package jeu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represente une commande du jeu.
 */
public interface Commande {
    /**
     * Retourne l'abreviation de la commande.
     *
     * @return l'abreviation
     */
    String getAbreviation();

    /**
     * Retourne la description complete de la commande.
     *
     * @return la description
     */
    String getDescription();

    /**
     * Retourne toutes les commandes connues du jeu.
     *
     * @return la liste complete
     */
    static List<Commande> toutes() {
        List<Commande> commandes = new ArrayList<>();
        commandes.addAll(Arrays.asList(Direction.values()));
        commandes.addAll(Arrays.asList(CommandeNonDirectionnelle.values()));
        return commandes;
    }

    /**
     * Retourne toutes les descriptions de commandes.
     *
     * @return les descriptions
     */
    static List<String> toutesLesDescriptions() {
        List<String> descriptions = new ArrayList<>();
        for (Commande commande : toutes()) {
            descriptions.add(commande.getDescription());
        }
        return descriptions;
    }
}
