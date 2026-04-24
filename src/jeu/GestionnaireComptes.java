package jeu;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gere les comptes persistants des joueurs.
 */
public class GestionnaireComptes implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Path DOSSIER_SAUVEGARDE = Paths.get("sauvegardes");
    private static final Path FICHIER_COMPTES = DOSSIER_SAUVEGARDE.resolve("joueurs.dat");

    private Map<String, CompteJoueur> comptes;

    /**
     * Construit le gestionnaire et charge les comptes existants.
     */
    public GestionnaireComptes() {
        chargerComptes();
    }

    /**
     * Charge un compte existant ou en cree un nouveau.
     *
     * @param pseudo le pseudo demande
     * @return le compte charge ou cree
     */
    public CompteJoueur chargerOuCreerCompte(String pseudo) {
        String pseudoNettoye = pseudo.trim();
        CompteJoueur compte = comptes.get(pseudoNettoye);
        if (compte == null) {
            compte = new CompteJoueur(pseudoNettoye);
            comptes.put(pseudoNettoye, compte);
            enregistrerComptes();
        }
        return compte;
    }

    /**
     * Enregistre une sauvegarde comme derniere sauvegarde connue.
     *
     * @param compte le compte a mettre a jour
     * @param nomSauvegarde le nom logique de la sauvegarde
     */
    public void enregistrerSauvegarde(CompteJoueur compte, String nomSauvegarde) {
        compte.setDerniereSauvegarde(nomSauvegarde);
        comptes.put(compte.getPseudo(), compte);
        enregistrerComptes();
    }

    /**
     * Enregistre la fin d'une partie.
     *
     * @param compte le compte a mettre a jour
     * @param victoire vrai en cas de victoire
     * @param score le score final
     */
    public void enregistrerFinPartie(CompteJoueur compte, boolean victoire,
            int score) {
        compte.enregistrerFinPartie(victoire, score);
        comptes.put(compte.getPseudo(), compte);
        enregistrerComptes();
    }

    private void chargerComptes() {
        comptes = new LinkedHashMap<>();
        if (!Files.exists(FICHIER_COMPTES)) {
            return;
        }
        try (ObjectInputStream entree =
                new ObjectInputStream(Files.newInputStream(FICHIER_COMPTES))) {
            Object contenu = entree.readObject();
            comptes = convertirComptes(contenu);
        } catch (IOException | ClassNotFoundException exception) {
            comptes = new LinkedHashMap<>();
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, CompteJoueur> convertirComptes(Object contenu) {
        return (Map<String, CompteJoueur>) contenu;
    }

    private void enregistrerComptes() {
        try {
            Files.createDirectories(DOSSIER_SAUVEGARDE);
            try (ObjectOutputStream sortie =
                    new ObjectOutputStream(Files.newOutputStream(FICHIER_COMPTES))) {
                sortie.writeObject(comptes);
            }
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }
}
