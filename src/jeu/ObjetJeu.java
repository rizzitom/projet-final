package jeu;

import java.io.Serializable;

/**
 * Represente un objet manipulable par le joueur.
 */
public class ObjetJeu implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nom;
    private final String description;
    private final boolean portable;
    private final boolean artefact;
    private final int points;
    private boolean pointsAttribues;

    /**
     * Construit un objet de jeu.
     *
     * @param nom le nom de l'objet
     * @param description la description
     * @param portable vrai si l'objet peut etre pris
     * @param artefact vrai si l'objet compte comme artefact
     * @param points le nombre de points gagnes a la premiere recuperation
     */
    public ObjetJeu(String nom, String description, boolean portable,
            boolean artefact, int points) {
        this.nom = nom;
        this.description = description;
        this.portable = portable;
        this.artefact = artefact;
        this.points = points;
        pointsAttribues = false;
    }

    /**
     * Retourne le nom de l'objet.
     *
     * @return le nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne la description de l'objet.
     *
     * @return la description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Indique si l'objet est portable.
     *
     * @return vrai si l'objet est portable
     */
    public boolean isPortable() {
        return portable;
    }

    /**
     * Indique si l'objet est un artefact.
     *
     * @return vrai si l'objet est un artefact
     */
    public boolean isArtefact() {
        return artefact;
    }

    /**
     * Compare l'objet avec un nom saisi par le joueur.
     *
     * @param texte le texte saisi
     * @return vrai si le texte correspond
     */
    public boolean correspondA(String texte) {
        return nom.equalsIgnoreCase(texte);
    }

    /**
     * Retourne les points a attribuer pour cet objet.
     *
     * @return les points gagnes une seule fois
     */
    public int attribuerPoints() {
        if (pointsAttribues) {
            return 0;
        }
        pointsAttribues = true;
        return points;
    }
}
