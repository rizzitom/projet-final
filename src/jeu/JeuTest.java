package jeu;

/**
 * Petits tests automatiques avec assertions Java.
 */
public final class JeuTest {
    private JeuTest() {
    }

    /**
     * Execute les tests.
     *
     * @param args inutilise
     */
    public static void main(String[] args) {
        testRetour();
        testBlocagePorteEst();
        testConteneurEtVictoire();
        testSauvegardeEtChargement();
        testCompteUtilisateur();
    }

    private static void testRetour() {
        Jeu jeu = new Jeu("TesteurRetour", new GestionnaireComptes());
        jeu.traiterCommande("EST");
        jeu.traiterCommande("NORD");
        jeu.traiterCommande("RETOUR");
        assert "la Grande Salle du Trone".equals(jeu.getNomZoneCourante());
    }

    private static void testBlocagePorteEst() {
        Jeu jeu = new Jeu("TesteurPorte", new GestionnaireComptes());
        jeu.traiterCommande("EST");
        jeu.traiterCommande("EST");
        assert "la Grande Salle du Trone".equals(jeu.getNomZoneCourante());
    }

    private static void testConteneurEtVictoire() {
        Jeu jeu = new Jeu("TesteurVictoire", new GestionnaireComptes());
        jeu.traiterCommande("TEST solution.txt");
        assert jeu.estPartieTerminee();
        assert jeu.estVictoire();
    }

    private static void testSauvegardeEtChargement() {
        Jeu jeu = new Jeu("TesteurSave", new GestionnaireComptes());
        jeu.traiterCommande("EST");
        jeu.traiterCommande("SAUVEGARDER test_auto");

        Jeu autreJeu = new Jeu("TesteurSave", new GestionnaireComptes());
        autreJeu.traiterCommande("CHARGER test_auto");
        assert "la Grande Salle du Trone".equals(autreJeu.getNomZoneCourante());
    }

    private static void testCompteUtilisateur() {
        GestionnaireComptes gestionnaire = new GestionnaireComptes();
        CompteJoueur compte = gestionnaire.chargerOuCreerCompte("ProfilTest");
        gestionnaire.enregistrerSauvegarde(compte, "ProfilTest_test");
        assert "ProfilTest_test".equals(compte.getDerniereSauvegarde());
    }
}
