package jeu;

import java.io.Serializable;

/**
 * Represente une sortie entre deux zones.
 */
public class Sortie implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Direction direction;
    private final Zone destination;
    private boolean visible;
    private boolean ouverte;
    private final boolean retourPossible;
    private final String messageBlocage;

    /**
     * Construit une sortie.
     *
     * @param direction la direction de la sortie
     * @param destination la zone cible
     * @param visible vrai si la sortie est visible
     * @param ouverte vrai si la sortie est ouverte
     * @param retourPossible vrai si elle autorise le retour
     * @param messageBlocage le message de blocage
     */
    public Sortie(Direction direction, Zone destination, boolean visible,
            boolean ouverte, boolean retourPossible, String messageBlocage) {
        this.direction = direction;
        this.destination = destination;
        this.visible = visible;
        this.ouverte = ouverte;
        this.retourPossible = retourPossible;
        this.messageBlocage = messageBlocage;
    }

    /**
     * Retourne la direction.
     *
     * @return la direction
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Retourne la destination.
     *
     * @return la zone cible
     */
    public Zone getDestination() {
        return destination;
    }

    /**
     * Indique si la sortie est visible.
     *
     * @return vrai si la sortie est visible
     */
    public boolean estVisible() {
        return visible;
    }

    /**
     * Modifie la visibilite de la sortie.
     *
     * @param visible la nouvelle valeur
     */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /**
     * Indique si la sortie est ouverte.
     *
     * @return vrai si la sortie est ouverte
     */
    public boolean estOuverte() {
        return ouverte;
    }

    /**
     * Ouvre ou ferme la sortie.
     *
     * @param ouverte la nouvelle valeur
     */
    public void setOuverte(boolean ouverte) {
        this.ouverte = ouverte;
    }

    /**
     * Indique si la sortie preserve l'historique de retour.
     *
     * @return vrai si le retour est possible
     */
    public boolean isRetourPossible() {
        return retourPossible;
    }

    /**
     * Retourne le message de blocage.
     *
     * @return le message
     */
    public String getMessageBlocage() {
        return messageBlocage;
    }
}
