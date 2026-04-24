package jeu;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represente l'etat du joueur pendant une partie.
 */
public class Joueur implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int CAPACITE_SAC = 5;
    private static final int VIES_INITIALES = 3;
    private static final int TOURS_INITIAUX = 25;

    private final String pseudo;
    private final List<ObjetJeu> inventaire;
    private int score;
    private int vies;
    private int toursRestants;

    /**
     * Construit un joueur.
     *
     * @param pseudo le pseudo du joueur
     */
    public Joueur(String pseudo) {
        this.pseudo = pseudo;
        inventaire = new ArrayList<>();
        score = 0;
        vies = VIES_INITIALES;
        toursRestants = TOURS_INITIAUX;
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
     * Retourne le score.
     *
     * @return le score
     */
    public int getScore() {
        return score;
    }

    /**
     * Retourne le nombre de vies.
     *
     * @return les vies restantes
     */
    public int getVies() {
        return vies;
    }

    /**
     * Retourne le nombre de tours restants.
     *
     * @return les tours restants
     */
    public int getToursRestants() {
        return toursRestants;
    }

    /**
     * Retourne le texte de l'inventaire.
     *
     * @return le texte pret a afficher
     */
    public String inventaireTexte() {
        if (inventaire.isEmpty()) {
            return "Votre sac est vide.";
        }
        List<String> noms = new ArrayList<>();
        for (ObjetJeu objet : inventaire) {
            noms.add(objet.getNom());
        }
        return "Inventaire (" + inventaire.size() + "/" + CAPACITE_SAC + ") : "
                + String.join(", ", noms);
    }

    /**
     * Indique si un nouvel objet peut etre ajoute au sac.
     *
     * @return vrai si le sac a encore de la place
     */
    public boolean peutAjouterObjet() {
        return inventaire.size() < CAPACITE_SAC;
    }

    /**
     * Tente d'ajouter un objet dans le sac.
     *
     * @param objet l'objet a ajouter
     * @return vrai si l'ajout reussit
     */
    public boolean ajouterObjet(ObjetJeu objet) {
        if (inventaire.size() >= CAPACITE_SAC) {
            return false;
        }
        inventaire.add(objet);
        score += objet.attribuerPoints();
        return true;
    }

    /**
     * Recherche un objet dans le sac.
     *
     * @param nomObjet le nom cherche
     * @return l'objet ou {@code null}
     */
    public ObjetJeu trouveObjet(String nomObjet) {
        for (ObjetJeu objet : inventaire) {
            if (objet.correspondA(nomObjet)) {
                return objet;
            }
        }
        return null;
    }

    /**
     * Retire un objet du sac.
     *
     * @param nomObjet le nom cherche
     * @return l'objet retire ou {@code null}
     */
    public ObjetJeu retireObjet(String nomObjet) {
        for (int index = 0; index < inventaire.size(); index++) {
            ObjetJeu objet = inventaire.get(index);
            if (objet.correspondA(nomObjet)) {
                inventaire.remove(index);
                return objet;
            }
        }
        return null;
    }

    /**
     * Indique si le joueur possede un objet.
     *
     * @param nomObjet le nom cherche
     * @return vrai si l'objet est present
     */
    public boolean possedeObjet(String nomObjet) {
        return trouveObjet(nomObjet) != null;
    }

    /**
     * Ajoute des points au score.
     *
     * @param pointsAjoutes les points a ajouter
     */
    public void ajouteScore(int pointsAjoutes) {
        score += pointsAjoutes;
    }

    /**
     * Consomme un tour.
     */
    public void consommeTour() {
        toursRestants--;
    }

    /**
     * Retire une vie au joueur.
     */
    public void retireVie() {
        vies--;
    }
}
