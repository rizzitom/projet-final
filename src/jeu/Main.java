package jeu;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Point d'entree du jeu.
 */
public final class Main {
    private Main() {
    }

    /**
     * Lance l'application.
     *
     * @param args arguments inutilises
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GestionnaireComptes gestionnaireComptes = new GestionnaireComptes();
            String pseudo = demanderPseudo();
            Jeu jeu = new Jeu(pseudo, gestionnaireComptes);
            GUI gui = new GUI(jeu);
            jeu.setGUI(gui);
        });
    }

    private static String demanderPseudo() {
        String pseudo = JOptionPane.showInputDialog(
                null,
                "Entrez votre pseudo :",
                "World Of Evasion",
                JOptionPane.QUESTION_MESSAGE);
        if (pseudo == null || pseudo.isBlank()) {
            return "Aventurier";
        }
        return pseudo.trim();
    }
}
