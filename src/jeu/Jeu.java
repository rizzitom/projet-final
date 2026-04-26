package jeu;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Logique principale de World Of Evasion.
 */
public class Jeu implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Path DOSSIER_SAUVEGARDE = Paths.get("sauvegardes");
    private static final String[][] RECETTES = {
        {"FEU", "EAU", "LUNE"},
        {"OMBRE", "SEL", "VENT"},
        {"CRISTAL", "BRUME", "BRAISE"}
    };
    private static final String[] CODES_COFFRE = {"3142", "5813", "7624"};

    private transient GUI gui;
    private transient Random hasard;
    private transient GestionnaireComptes gestionnaireComptes;

    private Joueur joueur;
    private CompteJoueur compteJoueur;
    private Map<String, Zone> zones;
    private Zone zoneCourante;
    private ArrayList<Zone> historique;
    private int indexRecette;
    private String codeCoffre;
    private boolean queteExpliquee;
    private boolean porteBibliothequeOuverte;
    private boolean troneOuvert;
    private boolean trappeVisible;
    private boolean teleportationUtilisee;
    private boolean victoire;
    private boolean partieTerminee;
    private boolean finEnregistree;
    private boolean codeCoffreTrouve;

    /**
     * Construit une nouvelle partie avec un compte par defaut.
     */
    public Jeu() {
        this("Aventurier", new GestionnaireComptes());
    }

    /**
     * Construit une nouvelle partie.
     *
     * @param pseudo le pseudo du joueur
     * @param gestionnaireComptes le gestionnaire de comptes
     */
    public Jeu(String pseudo, GestionnaireComptes gestionnaireComptes) {
        reinitialiserTransients();
        this.gestionnaireComptes = gestionnaireComptes;
        compteJoueur = gestionnaireComptes.chargerOuCreerCompte(pseudo);
        initialiserNouvellePartie();
    }

    /**
     * Associe l'interface graphique au jeu.
     *
     * @param gui la fenetre
     */
    public void setGUI(GUI gui) {
        this.gui = gui;
        afficherMessageDeBienvenue();
    }

    /**
     * Retourne le pseudo du joueur.
     *
     * @return le pseudo
     */
    public String getPseudoJoueur() {
        return joueur.getPseudo();
    }

    /**
     * Traite une ligne de commande.
     *
     * @param ligne la ligne saisie
     */
    public void traiterCommande(String ligne) {
        if (ligne == null || ligne.isBlank()) {
            return;
        }
        afficher("> " + ligne);
        if (partieTerminee && !commandeAutoriseeEnFinDePartie(ligne)) {
            afficher("La partie est terminee. Chargez une sauvegarde ou relancez le jeu.");
            return;
        }

        String[] morceaux = ligne.trim().toUpperCase().split("\\s+");
        String commande = morceaux[0];
        String argument = construitArgument(morceaux);
        boolean consommeTour = false;

        Direction direction = Direction.depuisCommande(commande);
        if (direction != null) {
            allerEn(direction);
            consommeTour = true;
        } else {
            switch (commande) {
                case "?":
                case "AIDE":
                    afficherAide();
                    break;
                case "Q":
                case "QUITTER":
                    quitter();
                    break;
                case "R":
                case "RETOUR":
                    retour();
                    consommeTour = true;
                    break;
                case "I":
                case "INVENTAIRE":
                    afficher(joueur.inventaireTexte());
                    break;
                case "PRENDRE":
                    prendre(argument);
                    consommeTour = true;
                    break;
                case "DEPOSER":
                    deposer(argument);
                    consommeTour = true;
                    break;
                case "EXAMINER":
                    examiner(argument);
                    break;
                case "UTILISER":
                    utiliser(argument);
                    consommeTour = true;
                    break;
                case "OUVRIR":
                    ouvrir(argument);
                    consommeTour = true;
                    break;
                case "PARLER":
                    parler(argument);
                    consommeTour = true;
                    break;
                case "PREPARER":
                    preparer(argument);
                    consommeTour = true;
                    break;
                case "TRAPPE":
                    entrerDansLaTrappe();
                    consommeTour = true;
                    break;
                case "TELEPORTER":
                    teleporter();
                    consommeTour = true;
                    break;
                case "ACTIVER":
                    activer(argument);
                    consommeTour = true;
                    break;
                case "SAUVEGARDER":
                    sauvegarder(argument);
                    break;
                case "CHARGER":
                    charger(argument);
                    break;
                case "PROFIL":
                    afficher(compteJoueur.resume());
                    break;
                case "STATS":
                    afficher(statutJoueur());
                    break;
                case "T":
                case "TEST":
                    executerFichierDeCommandes(argument);
                    break;
                default:
                    afficher("Commande inconnue.");
                    break;
            }
        }

        if (consommeTour && !partieTerminee) {
            joueur.consommeTour();
            verifierTempsRestant();
        }
    }

    /**
     * Retourne le nom de la zone courante.
     *
     * @return le nom de la zone
     */
    public String getNomZoneCourante() {
        return zoneCourante.getNom();
    }

    /**
     * Indique si le joueur possede un objet.
     *
     * @param nomObjet le nom cherche
     * @return vrai si l'objet est dans le sac
     */
    public boolean possedeObjet(String nomObjet) {
        return joueur.possedeObjet(nomObjet);
    }

    /**
     * Indique si la partie est terminee.
     *
     * @return vrai si la partie est terminee
     */
    public boolean estPartieTerminee() {
        return partieTerminee;
    }

    /**
     * Indique si le joueur a gagne.
     *
     * @return vrai en cas de victoire
     */
    public boolean estVictoire() {
        return victoire;
    }

    private void initialiserNouvellePartie() {
        joueur = new Joueur(compteJoueur.getPseudo());
        zones = new LinkedHashMap<>();
        historique = new ArrayList<>();
        indexRecette = hasard.nextInt(RECETTES.length);
        codeCoffre = CODES_COFFRE[hasard.nextInt(CODES_COFFRE.length)];
        queteExpliquee = false;
        porteBibliothequeOuverte = false;
        troneOuvert = false;
        trappeVisible = false;
        teleportationUtilisee = false;
        victoire = false;
        partieTerminee = false;
        finEnregistree = false;
        codeCoffreTrouve = false;
        creerCarte();
    }

    private void creerCarte() {
        Zone z1 = creerZone("Z1", "le Couloir des Veilleurs",
                "Un couloir sombre. Une ombre silencieuse semble vous attendre.",
                "couloir_veilleurs.png");
        Zone z2 = creerZone("Z2", "la Grande Salle du Trone",
                "Une salle centrale avec un trone ferme et une porte orientee vers l'est.",
                "grande_salle_trone.png");
        Zone z3 = creerZone("Z3", "le Laboratoire d'Alchimie",
                "Des fioles couvrent les tables. Une odeur etrange flotte dans l'air.",
                "labo_alchimie.png");
        Zone z4 = creerZone("Z4", "la Bibliotheque Arcanique",
                "Des grimoires anciens sont ranges du sol au plafond.",
                "bibliotheque_arcanique.png");
        Zone z5 = creerZone("Z5", "les Cachots Oublies",
                "Des cellules vides entourent un vieux coffre grave de runes.",
                "cachots_oublies.png");
        Zone z6 = creerZone("Z6", "le Sanctuaire du Portail",
                "Un portail ancien attend d'etre active par les trois artefacts.",
                "sanctuaire_portail.png");
        Zone z7 = creerZone("Z7", "l'Abime Corrompu",
                "Le sol s'effondre sous vos pieds. Il est impossible de remonter.",
                "abime_corrompu.png");
        
        z1.ajouteSortie(Direction.EST, z2, true, true, true, "");
        z2.ajouteSortie(Direction.OUEST, z1, true, true, true, "");
        z2.ajouteSortie(Direction.NORD, z3, true, true, true, "");
        z3.ajouteSortie(Direction.SUD, z2, true, true, true, "");
        z2.ajouteSortie(Direction.EST, z4, true, false, true,
                "La porte est scellee. Une potion semble necessaire.");
        z4.ajouteSortie(Direction.OUEST, z2, true, true, true, "");
        z4.ajouteSortie(Direction.NORD, z5, true, true, true, "");
        z5.ajouteSortie(Direction.SUD, z4, true, true, true, "");
        z3.ajouteSortie(Direction.EST, z7, false, true, false, "");

        z4.ajouteObjet(new ObjetJeu("TOME DES RUNES",
                "Un grimoire ancien, indispensable pour le portail.", true, true, 20));

        Conteneur coffre = new Conteneur("COFFRE",
                "Un coffre rune grave attend un code a quatre chiffres.",
                codeCoffre);
        coffre.ajouteObjet(new ObjetJeu("AMULETTE DE LA LUMIERE",
                "Le troisieme artefact du sceau.", true, true, 20));
        z5.ajouteConteneur(coffre);

        zoneCourante = z1;
    }

    private Zone creerZone(String identifiant, String nom, String description,
            String image) {
        Zone zone = new Zone(identifiant, nom, description, image);
        zones.put(identifiant, zone);
        return zone;
    }

    private void afficherMessageDeBienvenue() {
        afficher("Bienvenue dans World Of Evasion, " + joueur.getPseudo() + ".");
        afficher(compteJoueur.resume());
        afficher("Vous devez reunir trois artefacts et activer le portail final.");
        afficher("Tapez AIDE pour voir les commandes.");
        afficherZoneCourante();
    }

    private void afficherZoneCourante() {
        afficher(zoneCourante.descriptionLongue());
        afficher(statutJoueur());
        if (gui != null) {
            gui.afficheImage(zoneCourante.nomImage());
        }
        if ("Z7".equals(zoneCourante.getIdentifiant())) {
            afficher("Vous tombez dans l'Abime Corrompu. C'est une defaite.");
            terminer(false);
        }
    }

    private void afficherAide() {
        afficher("Commandes disponibles :");
        for (String description : Commande.toutesLesDescriptions()) {
            afficher("- " + description);
        }
    }

    private void allerEn(Direction direction) {
        Sortie sortie = zoneCourante.obtientSortie(direction);
        if (sortie == null || !sortie.estVisible()) {
            afficher("Pas de sortie dans cette direction.");
            return;
        }
        if (!sortie.estOuverte()) {
            afficher(sortie.getMessageBlocage());
            return;
        }
        if (sortie.isRetourPossible()) {
            historique.add(zoneCourante);
        } else {
            historique.clear();
        }
        zoneCourante = sortie.getDestination();
        afficherZoneCourante();
    }

    private void retour() {
        if (historique.isEmpty()) {
            afficher("Aucun retour possible.");
            return;
        }
        zoneCourante = historique.remove(historique.size() - 1);
        afficher("Vous revenez dans la zone precedente.");
        afficherZoneCourante();
    }

    private void prendre(String argument) {
        if (argument.isBlank()) {
            afficher("Precisez l'objet a prendre.");
            return;
        }
        if (!joueur.peutAjouterObjet()) {
            afficher("Votre sac est plein.");
            return;
        }
        ObjetJeu objet = zoneCourante.retireObjetAccessible(argument);
        if (objet == null) {
            afficher("Cet objet n'est pas accessible ici.");
            return;
        }
        if (!objet.isPortable()) {
            afficher("Vous ne pouvez pas prendre cet objet.");
            return;
        }
        joueur.ajouterObjet(objet);
        afficher("Objet ajoute au sac : " + objet.getNom());
        if (objet.isArtefact()) {
            afficher("Vous gagnez des points en recuperant un artefact.");
        }
    }

    private void deposer(String argument) {
        if (argument.isBlank()) {
            afficher("Precisez l'objet a deposer.");
            return;
        }
        ObjetJeu objet = joueur.retireObjet(argument);
        if (objet == null) {
            afficher("Vous ne possedez pas cet objet.");
            return;
        }
        zoneCourante.ajouteObjet(objet);
        afficher("Objet depose : " + objet.getNom());
    }

    private void examiner(String argument) {
        if (argument.isBlank() || "ZONE".equals(argument) || "SALLE".equals(argument)) {
            afficher(zoneCourante.descriptionLongue());
            return;
        }
        ObjetJeu objetDansLeSac = joueur.trouveObjet(argument);
        if (objetDansLeSac != null) {
            afficher(objetDansLeSac.getDescription());
            return;
        }
        ObjetJeu objetDansLaZone = zoneCourante.trouveObjetAccessible(argument);
        if (objetDansLaZone != null) {
            afficher(objetDansLaZone.getDescription());
            return;
        }
        Conteneur conteneur = zoneCourante.trouveConteneur(argument);
        if (conteneur != null) {
            afficher(conteneur.getDescription() + " Etat : " + conteneur.resume());
            return;
        }
        switch (zoneCourante.getIdentifiant()) {
            case "Z1":
                examinerZone1(argument);
                break;
            case "Z2":
                examinerZone2(argument);
                break;
            case "Z3":
                examinerZone3(argument);
                break;
            case "Z4":
                examinerZone4(argument);
                break;
            case "Z5":
                examinerZone5(argument);
                break;
            case "Z6":
                if (argument.contains("PORTAIL")) {
                    afficher("Le portail reagira uniquement si vous possedez les trois artefacts.");
                } else {
                    afficher("Rien de particulier.");
                }
                break;
            default:
                afficher("Rien de particulier.");
                break;
        }
    }

    private void examinerZone1(String argument) {
        if (argument.contains("OMBRE")) {
            afficher("L'Ombre Bienveillante murmure qu'il faut reunir trois artefacts.");
        } else {
            afficher("Des statues anciennes observent chaque mouvement.");
        }
    }

    private void examinerZone2(String argument) {
        if (argument.contains("TRONE")) {
            if (troneOuvert) {
                afficher("Le trone est ouvert.");
            } else {
                afficher("Le trone est verrouille. Une cle ancienne doit l'ouvrir.");
            }
        } else if (argument.contains("PORTE")) {
            if (porteBibliothequeOuverte) {
                afficher("La porte vers l'est est maintenant ouverte.");
            } else {
                afficher("La porte est recouverte d'un sceau magique fragile.");
            }
        } else {
            afficher("Le trone domine la salle.");
        }
    }

    private void examinerZone3(String argument) {
        if (argument.contains("CHAUDRON") || argument.contains("TABLE")
                || argument.contains("LABORATOIRE")) {
            afficher("Une note indique la recette utile : "
                    + String.join(" ", RECETTES[indexRecette]));
            afficher("Utilisez PREPARER suivi des trois ingredients.");
        } else if (argument.contains("SOL") || argument.contains("TRAPPE")) {
            trappeVisible = true;
            Sortie trappe = zoneCourante.obtientSortie(Direction.EST);
            if (trappe != null) {
                trappe.setVisible(true);
            }
            afficher("Une trappe cachee apparait a l'est. Elle semble dangereuse.");
        } else {
            afficher("Des ingredients sont eparpilles partout.");
        }
    }

    private void examinerZone4(String argument) {
        if (argument.contains("LIVRE") || argument.contains("LIVRES")
                || argument.contains("BIBLIOTHEQUE")) {
            afficher("Entre deux grimoires, vous trouvez le code du coffre : "
                    + codeCoffre);
            if (!codeCoffreTrouve) {
                joueur.ajouteScore(5);
                codeCoffreTrouve = true;
            }
        } else {
            afficher("Les etageres sont remplies d'ouvrages interdits.");
        }
    }

    private void examinerZone5(String argument) {
        if (argument.contains("COFFRE")) {
            Conteneur coffre = zoneCourante.trouveConteneur("COFFRE");
            afficher(coffre.getDescription() + " Etat : " + coffre.resume());
        } else if (argument.contains("RUNES")) {
            afficher("Les runes mentionnent un passage de teleportation reserve au porteur des trois artefacts.");
        } else {
            afficher("Les murs sont humides et froids.");
        }
    }

    private void utiliser(String argument) {
        if (argument.isBlank()) {
            afficher("Precisez l'objet a utiliser.");
            return;
        }
        if (argument.contains("POTION")) {
            utiliserPotion();
        } else if (argument.contains("CLE")) {
            utiliserCleDuTrone();
        } else {
            afficher("Cet objet ne peut pas etre utilise ainsi.");
        }
    }

    private void utiliserPotion() {
        if (!"Z2".equals(zoneCourante.getIdentifiant())) {
            afficher("La potion n'a aucun effet ici.");
            return;
        }
        if (!joueur.possedeObjet("POTION DE DISSOLUTION")) {
            afficher("Vous ne possedez pas cette potion.");
            return;
        }
        Sortie sortie = zoneCourante.obtientSortie(Direction.EST);
        if (sortie == null) {
            afficher("Rien ne reagit.");
            return;
        }
        sortie.setOuverte(true);
        porteBibliothequeOuverte = true;
        joueur.ajouteScore(10);
        afficher("Le sceau se dissout. La porte vers l'est est ouverte.");
    }

    private void utiliserCleDuTrone() {
        if (!"Z2".equals(zoneCourante.getIdentifiant())) {
            afficher("La cle n'ouvre rien ici.");
            return;
        }
        if (!joueur.possedeObjet("CLE DU TRONE")) {
            afficher("Vous ne possedez pas la cle du trone.");
            return;
        }
        if (troneOuvert) {
            afficher("Le trone est deja ouvert.");
            return;
        }
        troneOuvert = true;
        zoneCourante.ajouteObjet(new ObjetJeu("SCEPTRE DE L'ORDRE",
                "Le premier artefact du sceau.", true, true, 20));
        joueur.ajouteScore(10);
        afficher("Le trone s'ouvre et laisse apparaitre le Sceptre de l'Ordre.");
    }

    private void ouvrir(String argument) {
        if (!argument.startsWith("COFFRE")) {
            afficher("Vous ne pouvez ouvrir que le coffre ici.");
            return;
        }
        if (!"Z5".equals(zoneCourante.getIdentifiant())) {
            afficher("Il n'y a pas de coffre a ouvrir ici.");
            return;
        }
        String[] morceaux = argument.split("\\s+");
        if (morceaux.length < 2) {
            afficher("Utilisez OUVRIR COFFRE code.");
            return;
        }
        Conteneur coffre = zoneCourante.trouveConteneur("COFFRE");
        if (coffre.estOuvert()) {
            afficher("Le coffre est deja ouvert.");
            return;
        }
        if (!coffre.ouvrirAvecCode(morceaux[1])) {
            afficher("Le code est faux.");
            sanctionnerErreur();
            return;
        }
        joueur.ajouteScore(10);
        afficher("Le coffre s'ouvre. Vous pouvez maintenant prendre son contenu.");
    }

    private void parler(String argument) {
        if (!"Z1".equals(zoneCourante.getIdentifiant()) || !argument.contains("OMBRE")) {
            afficher("Personne ne repond.");
            return;
        }
        if (!queteExpliquee) {
            afficher("L'Ombre Bienveillante dit : reunis le sceptre, le tome et l'amulette.");
            queteExpliquee = true;
            joueur.ajouteScore(5);
        } else {
            afficher("L'Ombre repete : le salut passe par les trois artefacts.");
        }
    }

    private void preparer(String argument) {
        if (!"Z3".equals(zoneCourante.getIdentifiant())) {
            afficher("Vous ne pouvez rien preparer ici.");
            return;
        }
        if (joueur.possedeObjet("POTION DE DISSOLUTION")) {
            afficher("La potion a deja ete preparee.");
            return;
        }
        String recetteProposee = argument.trim();
        String recetteAttendue = String.join(" ", RECETTES[indexRecette]);
        if (!recetteAttendue.equals(recetteProposee)) {
            afficher("Le melange echoue. Le laboratoire tremble dangereusement.");
            sanctionnerErreur();
            return;
        }
        joueur.ajouterObjet(new ObjetJeu("POTION DE DISSOLUTION",
                "Une potion capable de lever un sceau magique.", true, false, 10));
        joueur.ajouterObjet(new ObjetJeu("CLE DU TRONE",
                "Une cle ancienne gravee du symbole de la salle du trone.", true, false, 10));
        joueur.ajouteScore(10);
        afficher("La preparation reussit. Vous obtenez la Potion de Dissolution et la Cle du Trone.");
    }

    private void entrerDansLaTrappe() {
        if (!"Z3".equals(zoneCourante.getIdentifiant()) || !trappeVisible) {
            afficher("Vous ne voyez aucune trappe utilisable.");
            return;
        }
        historique.clear();
        zoneCourante = zones.get("Z7");
        afficherZoneCourante();
    }

    private void teleporter() {
        if (!"Z5".equals(zoneCourante.getIdentifiant())) {
            afficher("Aucune teleportation n'est disponible ici.");
            return;
        }
        if (teleportationUtilisee) {
            afficher("La teleportation a deja ete utilisee.");
            return;
        }
        if (!possedeLesTroisArtefacts()) {
            afficher("Il vous manque encore des artefacts.");
            return;
        }
        teleportationUtilisee = true;
        historique.clear();
        zoneCourante = zones.get("Z6");
        joueur.ajouteScore(20);
        afficher("Les runes s'illuminent et vous transportent au Sanctuaire du Portail.");
        afficherZoneCourante();
    }

    private void activer(String argument) {
        if (!"Z6".equals(zoneCourante.getIdentifiant())
                || !argument.contains("PORTAIL")) {
            afficher("Rien ne s'active.");
            return;
        }
        if (!possedeLesTroisArtefacts()) {
            afficher("Le portail refuse de s'ouvrir. Les trois artefacts sont necessaires.");
            return;
        }
        joueur.ajouteScore(30);
        afficher("Les trois artefacts s'assemblent. Le portail s'ouvre.");
        afficher("Victoire.");
        terminer(true);
    }

    private void sauvegarder(String argument) {
        String nom = argument.isBlank() ? "partie" : argument.toLowerCase();
        String nomSauvegarde = joueur.getPseudo().toLowerCase() + "_" + nom;
        try {
            Files.createDirectories(DOSSIER_SAUVEGARDE);
            Path fichier = DOSSIER_SAUVEGARDE.resolve(nomSauvegarde + ".sav");
            try (ObjectOutputStream sortie =
                    new ObjectOutputStream(Files.newOutputStream(fichier))) {
                sortie.writeObject(this);
            }
            if (gestionnaireComptes != null) {
                gestionnaireComptes.enregistrerSauvegarde(compteJoueur, nomSauvegarde);
            }
            afficher("Partie sauvegardee dans " + fichier.toString());
        } catch (IOException exception) {
            afficher("Erreur pendant la sauvegarde : " + exception.getMessage());
        }
    }

    private void charger(String argument) {
        if (argument.isBlank()) {
            afficher("Precisez le nom de la sauvegarde.");
            return;
        }
        String nomSauvegarde = joueur.getPseudo().toLowerCase() + "_"
                + argument.toLowerCase();
        Path fichier = DOSSIER_SAUVEGARDE.resolve(nomSauvegarde + ".sav");
        if (!Files.exists(fichier)) {
            afficher("Sauvegarde introuvable : " + fichier.toString());
            return;
        }
        try (ObjectInputStream entree =
                new ObjectInputStream(Files.newInputStream(fichier))) {
            Jeu jeuCharge = (Jeu) entree.readObject();
            copierDepuis(jeuCharge);
            if (gui != null) {
                gui.enable(!partieTerminee);
            }
            afficher("Sauvegarde chargee.");
            afficherZoneCourante();
        } catch (IOException | ClassNotFoundException exception) {
            afficher("Erreur pendant le chargement : " + exception.getMessage());
        }
    }

    private void executerFichierDeCommandes(String argument) {
        if (argument.isBlank()) {
            afficher("Precisez le nom du fichier de commandes.");
            return;
        }
        Path fichier = Paths.get(argument);
        if (!Files.exists(fichier)) {
            afficher("Fichier introuvable : " + fichier.toAbsolutePath());
            return;
        }
        try {
            List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);
            for (String ligne : lignes) {
                if (ligne.isBlank() || ligne.trim().startsWith("#")) {
                    continue;
                }
                String commande = ligne.replace("$RECETTE",
                        String.join(" ", RECETTES[indexRecette]));
                commande = commande.replace("$CODE", codeCoffre);
                traiterCommande(commande);
                if (partieTerminee) {
                    break;
                }
            }
        } catch (IOException exception) {
            afficher("Impossible de lire le fichier de test : " + exception.getMessage());
        }
    }

    private void verifierTempsRestant() {
        if (joueur.getToursRestants() <= 0) {
            afficher("Le temps est ecoule. La citadelle s'effondre.");
            terminer(false);
        }
    }

    private void sanctionnerErreur() {
        joueur.retireVie();
        afficher("Vous perdez une vie. Vies restantes : " + joueur.getVies());
        if (joueur.getVies() <= 0) {
            afficher("Vous n'avez plus de vies.");
            terminer(false);
        }
    }

    private void terminer(boolean victoirePartie) {
        victoire = victoirePartie;
        partieTerminee = true;
        if (!finEnregistree && gestionnaireComptes != null) {
            gestionnaireComptes.enregistrerFinPartie(compteJoueur, victoirePartie,
                    joueur.getScore());
            finEnregistree = true;
        }
        if (gui != null) {
            gui.enable(false);
        }
    }

    private void quitter() {
        partieTerminee = true;
        afficher("Au revoir, " + joueur.getPseudo() + ".");
        if (gui != null) {
            gui.enable(false);
        }
    }

    private boolean possedeLesTroisArtefacts() {
        return joueur.possedeObjet("SCEPTRE DE L'ORDRE")
                && joueur.possedeObjet("TOME DES RUNES")
                && joueur.possedeObjet("AMULETTE DE LA LUMIERE");
    }

    private String statutJoueur() {
        return "Pseudo : " + joueur.getPseudo()
                + " | Score : " + joueur.getScore()
                + " | Vies : " + joueur.getVies()
                + " | Tours restants : " + joueur.getToursRestants();
    }

    private void afficher(String message) {
        if (gui != null) {
            gui.afficher(message);
        }
    }

    private boolean commandeAutoriseeEnFinDePartie(String ligne) {
        String commande = ligne.trim().toUpperCase().split("\\s+")[0];
        return "CHARGER".equals(commande) || "Q".equals(commande)
                || "QUITTER".equals(commande);
    }

    private String construitArgument(String[] morceaux) {
        if (morceaux.length < 2) {
            return "";
        }
        StringBuilder argument = new StringBuilder();
        for (int index = 1; index < morceaux.length; index++) {
            if (index > 1) {
                argument.append(' ');
            }
            argument.append(morceaux[index]);
        }
        return argument.toString();
    }

    private void copierDepuis(Jeu autre) {
        GUI guiActuelle = gui;
        GestionnaireComptes gestionnaireActuel = gestionnaireComptes;
        compteJoueur = autre.compteJoueur;
        joueur = autre.joueur;
        zones = autre.zones;
        zoneCourante = autre.zoneCourante;
        historique = autre.historique;
        indexRecette = autre.indexRecette;
        codeCoffre = autre.codeCoffre;
        queteExpliquee = autre.queteExpliquee;
        porteBibliothequeOuverte = autre.porteBibliothequeOuverte;
        troneOuvert = autre.troneOuvert;
        trappeVisible = autre.trappeVisible;
        teleportationUtilisee = autre.teleportationUtilisee;
        victoire = autre.victoire;
        partieTerminee = autre.partieTerminee;
        finEnregistree = autre.finEnregistree;
        codeCoffreTrouve = autre.codeCoffreTrouve;
        reinitialiserTransients();
        gui = guiActuelle;
        gestionnaireComptes = gestionnaireActuel;
    }

    private void reinitialiserTransients() {
        gui = null;
        hasard = new Random();
        gestionnaireComptes = null;
    }
}
