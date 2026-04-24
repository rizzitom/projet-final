package jeu;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Represente une zone du jeu.
 */
public class Zone implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String identifiant;
    private final String nom;
    private final String description;
    private final String nomImage;
    private final Map<Direction, Sortie> sorties;
    private final List<ObjetJeu> objets;
    private final List<Conteneur> conteneurs;

    /**
     * Construit une zone.
     *
     * @param identifiant l'identifiant technique
     * @param nom le nom affiche
     * @param description la description
     * @param nomImage le fichier image
     */
    public Zone(String identifiant, String nom, String description,
            String nomImage) {
        this.identifiant = identifiant;
        this.nom = nom;
        this.description = description;
        this.nomImage = nomImage;
        sorties = new EnumMap<>(Direction.class);
        objets = new ArrayList<>();
        conteneurs = new ArrayList<>();
    }

    /**
     * Ajoute une sortie.
     *
     * @param direction la direction
     * @param destination la zone voisine
     * @param visible vrai si la sortie est visible
     * @param ouverte vrai si la sortie est ouverte
     * @param retourPossible vrai si un retour reste autorise
     * @param messageBlocage message affiche si la sortie est fermee
     */
    public void ajouteSortie(Direction direction, Zone destination,
            boolean visible, boolean ouverte, boolean retourPossible,
            String messageBlocage) {
        sorties.put(direction, new Sortie(direction, destination, visible,
                ouverte, retourPossible, messageBlocage));
    }

    /**
     * Retourne la sortie associee a une direction.
     *
     * @param direction la direction
     * @return la sortie ou {@code null}
     */
    public Sortie obtientSortie(Direction direction) {
        return sorties.get(direction);
    }

    /**
     * Ajoute un objet dans la zone.
     *
     * @param objet l'objet a ajouter
     */
    public void ajouteObjet(ObjetJeu objet) {
        objets.add(objet);
    }

    /**
     * Ajoute un conteneur dans la zone.
     *
     * @param conteneur le conteneur
     */
    public void ajouteConteneur(Conteneur conteneur) {
        conteneurs.add(conteneur);
    }

    /**
     * Recherche un conteneur.
     *
     * @param nomConteneur le nom cherche
     * @return le conteneur ou {@code null}
     */
    public Conteneur trouveConteneur(String nomConteneur) {
        for (Conteneur conteneur : conteneurs) {
            if (conteneur.correspondA(nomConteneur)) {
                return conteneur;
            }
        }
        return null;
    }

    /**
     * Retire un objet visible et accessible.
     *
     * @param nomObjet le nom de l'objet
     * @return l'objet retire ou {@code null}
     */
    public ObjetJeu retireObjetAccessible(String nomObjet) {
        ObjetJeu objet = retireObjetDeLaZone(nomObjet);
        if (objet != null) {
            return objet;
        }
        for (Conteneur conteneur : conteneurs) {
            if (conteneur.estOuvert()) {
                objet = conteneur.retireObjet(nomObjet);
                if (objet != null) {
                    return objet;
                }
            }
        }
        return null;
    }

    /**
     * Recherche un objet visible et accessible.
     *
     * @param nomObjet le nom cherche
     * @return l'objet ou {@code null}
     */
    public ObjetJeu trouveObjetAccessible(String nomObjet) {
        ObjetJeu objet = trouveObjetDansLaZone(nomObjet);
        if (objet != null) {
            return objet;
        }
        for (Conteneur conteneur : conteneurs) {
            if (conteneur.estOuvert()) {
                objet = conteneur.trouveObjet(nomObjet);
                if (objet != null) {
                    return objet;
                }
            }
        }
        return null;
    }

    /**
     * Retourne le nom du fichier image.
     *
     * @return le nom de l'image
     */
    public String nomImage() {
        return nomImage;
    }

    /**
     * Retourne l'identifiant de la zone.
     *
     * @return l'identifiant
     */
    public String getIdentifiant() {
        return identifiant;
    }

    /**
     * Retourne le nom de la zone.
     *
     * @return le nom
     */
    public String getNom() {
        return nom;
    }

    /**
     * Retourne la description longue de la zone.
     *
     * @return la description complete
     */
    public String descriptionLongue() {
        StringBuilder descriptionLongue = new StringBuilder();
        descriptionLongue.append("Vous etes dans ").append(nom).append(".\n");
        descriptionLongue.append(description).append("\n");
        descriptionLongue.append("Sorties visibles : ").append(sortiesVisibles());
        if (!objets.isEmpty()) {
            descriptionLongue.append("\nObjets visibles : ").append(nomsObjets());
        }
        if (!conteneurs.isEmpty()) {
            descriptionLongue.append("\nConteneurs : ").append(nomsConteneurs());
        }
        return descriptionLongue.toString();
    }

    private ObjetJeu retireObjetDeLaZone(String nomObjet) {
        for (int index = 0; index < objets.size(); index++) {
            ObjetJeu objet = objets.get(index);
            if (objet.correspondA(nomObjet)) {
                objets.remove(index);
                return objet;
            }
        }
        return null;
    }

    private ObjetJeu trouveObjetDansLaZone(String nomObjet) {
        for (ObjetJeu objet : objets) {
            if (objet.correspondA(nomObjet)) {
                return objet;
            }
        }
        return null;
    }

    private String sortiesVisibles() {
        List<String> noms = new ArrayList<>();
        for (Sortie sortie : sorties.values()) {
            if (sortie.estVisible()) {
                if (sortie.estOuverte()) {
                    noms.add(sortie.getDirection().name());
                } else {
                    noms.add(sortie.getDirection().name() + " (fermee)");
                }
            }
        }
        if (noms.isEmpty()) {
            return "aucune";
        }
        return String.join(", ", noms);
    }

    private String nomsObjets() {
        List<String> noms = new ArrayList<>();
        for (ObjetJeu objet : objets) {
            noms.add(objet.getNom());
        }
        return String.join(", ", noms);
    }

    private String nomsConteneurs() {
        List<String> noms = new ArrayList<>();
        for (Conteneur conteneur : conteneurs) {
            noms.add(conteneur.resume());
        }
        return String.join(", ", noms);
    }
}
