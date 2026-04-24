package jeu;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Interface graphique Swing du jeu.
 */
public class GUI implements ActionListener {
    private static final String NOM_REPERTOIRE_IMAGES = "jeu/images/";

    private final Jeu jeu;
    private final JFrame fenetre;
    private final JTextField entree;
    private final JTextArea texte;
    private final JLabel image;

    /**
     * Construit la fenetre du jeu.
     *
     * @param jeu le jeu associe
     */
    public GUI(Jeu jeu) {
        this.jeu = jeu;
        fenetre = new JFrame("World Of Evasion - " + jeu.getPseudoJoueur());
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        texte = new JTextArea();
        texte.setEditable(false);
        texte.setLineWrap(true);
        texte.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(texte);
        scroll.setPreferredSize(new Dimension(580, 340));

        entree = new JTextField();
        entree.addActionListener(this);

        image = new JLabel();
        image.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(image, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(entree, BorderLayout.SOUTH);

        fenetre.getContentPane().add(panel);
        fenetre.pack();
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
        SwingUtilities.invokeLater(entree::requestFocusInWindow);
    }

    /**
     * Affiche une ligne de texte.
     *
     * @param message le message
     */
    public void afficher(String message) {
        SwingUtilities.invokeLater(() -> {
            texte.append(message + "\n");
            texte.setCaretPosition(texte.getDocument().getLength());
        });
    }

    /**
     * Affiche une ligne vide.
     */
    public void afficher() {
        afficher("");
    }

    /**
     * Affiche l'image d'une zone.
     *
     * @param nomImage le nom du fichier image
     */
    public void afficheImage(String nomImage) {
        SwingUtilities.invokeLater(() -> {
            URL imageUrl = getClass().getClassLoader()
                    .getResource(NOM_REPERTOIRE_IMAGES + nomImage);
            if (imageUrl != null) {
                image.setIcon(new ImageIcon(imageUrl));
                fenetre.pack();
            } else {
                File fichier = new File("src/" + NOM_REPERTOIRE_IMAGES + nomImage);
                if (fichier.exists()) {
                    image.setIcon(new ImageIcon(fichier.getPath()));
                    fenetre.pack();
                } else {
                    image.setIcon(null);
                }
            }
        });
    }

    /**
     * Active ou desactive la saisie.
     *
     * @param active vrai si la saisie reste disponible
     */
    public void enable(boolean active) {
        entree.setEditable(active);
        if (!active) {
            entree.getCaret().setBlinkRate(0);
        }
    }

    @Override
    public void actionPerformed(ActionEvent evenement) {
        executerCommande();
    }

    private void executerCommande() {
        String commande = entree.getText().trim();
        if (commande.isEmpty()) {
            return;
        }
        entree.setText("");
        jeu.traiterCommande(commande);
    }
}
