package jeu;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represente un conteneur d'objets.
 */
public class Conteneur implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nom;
    private final String description;
    private final String codeOuverture;
    private final List<ObjetJeu> objets;
    private boolean ouvert;

    /**
     * Construit un conteneur.
     *
     * @param nom le nom du conteneur
     * @param description la description
     * @param codeOuverture le code d'ouverture, ou chaine vide
     */
    public Conteneur(String nom, String description, String codeOuverture) {
        this.nom = nom;
        this.description = description;
        this.codeOuverture = codeOuverture;
        objets = new ArrayList<>();
        ouvert = false;
    }

    /**
     * Ajoute un objet au conteneur.
     *
     * @param objet l'objet ajoute
     */
    public void ajouteObjet(ObjetJeu objet) {
        objets.add(objet);
    }

    /**
     * Recherche un objet dans le conteneur.
     *
     * @param nomObjet le nom de l'objet
     * @return l'objet ou {@code null}
     */
    public ObjetJeu trouveObjet(String nomObjet) {
        for (ObjetJeu objet : objets) {
            if (objet.correspondA(nomObjet)) {
                return objet;
            }
        }
        return null;
    }

    /**
     * Retire un objet du conteneur.
     *
     * @param nomObjet le nom de l'objet
     * @return l'objet retire ou {@code null}
     */
    public ObjetJeu retireObjet(String nomObjet) {
        for (int index = 0; index < objets.size(); index++) {
            ObjetJeu objet = objets.get(index);
            if (objet.correspondA(nomObjet)) {
                objets.remove(index);
                return objet;
            }
        }
        return null;
    }

    /**
     * Tente d'ouvrir le conteneur avec un code.
     *
     * @param code le code propose
     * @return vrai si l'ouverture reussit
     */
    public boolean ouvrirAvecCode(String code) {
        if (ouvert) {
            return true;
        }
        if (codeOuverture.isEmpty() || codeOuverture.equals(code)) {
            ouvert = true;
            return true;
        }
        return false;
    }

    /**
     * Indique si le conteneur est ouvert.
     *
     * @return vrai si le conteneur est ouvert
     */
    public boolean estOuvert() {
        return ouvert;
    }

    /**
     * Compare le conteneur avec un texte saisi.
     *
     * @param texte le texte saisi
     * @return vrai si cela correspond
     */
    public boolean correspondA(String texte) {
        return nom.equalsIgnoreCase(texte);
    }

    /**
     * Retourne le nom du conteneur.
     *
     * @return le nom du conteneur
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne la description du conteneur.
     *
     * @return la description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retourne un resume du conteneur.
     *
     * @return un texte court
     */
    public String resume() {
        if (ouvert) {
            return nom + " (ouvert)";
        }
        return nom + " (ferme)";
    }
}
