package jeu;

import java.io.Serializable;

/**
 * Represente un compte joueur persistant.
 */
public class CompteJoueur implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String pseudo;
    private int partiesJouees;
    private int partiesGagnees;
    private int partiesPerdues;
    private int meilleurScore;
    private String derniereSauvegarde;

    /**
     * Construit un compte joueur.
     *
     * @param pseudo le pseudo du joueur
     */
    public CompteJoueur(String pseudo) {
        this.pseudo = pseudo;
        derniereSauvegarde = "";
    }

    /**
     * Retourne le pseudo.
     *
     * @return le pseudo
     */
    public String getPseudo() {
        return pseudo;
    }

    /**
     * Retourne la derniere sauvegarde.
     *
     * @return le nom de la derniere sauvegarde
     */
    public String getDerniereSauvegarde() {
        return derniereSauvegarde;
    }

    /**
     * Met a jour la derniere sauvegarde connue.
     *
     * @param derniereSauvegarde le nom de la sauvegarde
     */
    public void setDerniereSauvegarde(String derniereSauvegarde) {
        this.derniereSauvegarde = derniereSauvegarde;
    }

    /**
     * Enregistre le resultat d'une partie.
     *
     * @param victoire vrai si la partie a ete gagnee
     * @param score le score final
     */
    public void enregistrerFinPartie(boolean victoire, int score) {
        partiesJouees++;
        if (victoire) {
            partiesGagnees++;
        } else {
            partiesPerdues++;
        }
        if (score > meilleurScore) {
            meilleurScore = score;
        }
    }

    /**
     * Retourne un resume du compte.
     *
     * @return le resume pret a afficher
     */
    public String resume() {
        StringBuilder resume = new StringBuilder();
        resume.append("Pseudo : ").append(pseudo);
        resume.append(" | Parties : ").append(partiesJouees);
        resume.append(" | Victoires : ").append(partiesGagnees);
        resume.append(" | Defaites : ").append(partiesPerdues);
        resume.append(" | Meilleur score : ").append(meilleurScore);
        if (!derniereSauvegarde.isBlank()) {
            resume.append(" | Derniere sauvegarde : ").append(derniereSauvegarde);
        }
        return resume.toString();
    }
}
