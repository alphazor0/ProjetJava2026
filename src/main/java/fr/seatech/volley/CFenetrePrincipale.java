package fr.seatech.volley;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Fenêtre principale de l'application de tournoi.
 * Assistance IA : aide pour le choix des fonctions à utiliser pour la gestion de l'interface graphique
 */
public class CFenetrePrincipale extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextArea zoneScores = new JTextArea();
    private final CArbreTournoi arbreTournoi = new CArbreTournoi();
    private final JButton boutonLancerMatch = new JButton("Lancer un match individuel");
    private final JButton boutonLancerTournoi = new JButton("Lancer un tournoi");
    private final JMenuItem menuMatch = new JMenuItem("Match individuel");
    private final JMenuItem menuTournoi = new JMenuItem("Lancer un tournoi");

    public CFenetrePrincipale() {
        setTitle("Tournoi de volley");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(900, 600));
        setLayout(new BorderLayout(8, 8));
        construireMenu();

        JLabel titre = new JLabel("Tournoi de volley", SwingConstants.CENTER);
        add(titre, BorderLayout.NORTH);

        zoneScores.setEditable(false);
        JTabbedPane ongletsCentre = new JTabbedPane();
        ongletsCentre.addTab("Tableaux du tournoi", arbreTournoi);
        ongletsCentre.addTab("Journal", new JScrollPane(zoneScores));
        add(ongletsCentre, BorderLayout.CENTER);

        JButton boutonQuitter = new JButton("Quitter");
        JPanel panneauBoutons = new JPanel(new FlowLayout());
        panneauBoutons.add(boutonLancerMatch);
        panneauBoutons.add(boutonLancerTournoi);
        panneauBoutons.add(boutonQuitter);
        add(panneauBoutons, BorderLayout.SOUTH);

        boutonLancerMatch.addActionListener(event -> lancerMatch());
        boutonLancerTournoi.addActionListener(event -> demanderEtLancerTournoi());
        boutonQuitter.addActionListener(event -> dispose());

        pack();
        setLocationRelativeTo(null);
    }

    private void construireMenu() {
        JMenu menu = new JMenu("Simulation");
        menuMatch.addActionListener(event -> lancerMatch());
        menuTournoi.addActionListener(event -> demanderEtLancerTournoi());
        JMenuItem menuQuitter = new JMenuItem("Quitter");
        menuQuitter.addActionListener(event -> dispose());
        menu.add(menuMatch);
        menu.add(menuTournoi);
        menu.addSeparator();
        menu.add(menuQuitter);
        JMenuBar barre = new JMenuBar();
        barre.add(menu);
        setJMenuBar(barre);
    }

    private void lancerMatch() {
        preparerSimulation();
        CEquipe equipeA = new CEquipe("Equipe A");
        CEquipe equipeB = new CEquipe("Equipe B");
        CMatch match = new CMatch(equipeA, equipeB, 50L,
                message -> afficherMessage("Match individuel", message));

        new Thread(match, "Match individuel").start();
    }

    private void demanderEtLancerTournoi() {
        String saisie = JOptionPane.showInputDialog(
                this, "Nombre d'équipes (4, 8 ou 16) :", "4");
        if (saisie == null) {
            return;
        }

        int nombreEquipes;
        try {
            nombreEquipes = Integer.parseInt(saisie.trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Saisis 4, 8 ou 16.",
                    "Nombre invalide", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (nombreEquipes != 4 && nombreEquipes != 8 && nombreEquipes != 16) {
            JOptionPane.showMessageDialog(this, "Le tournoi accepte 4, 8 ou 16 équipes.",
                    "Nombre invalide", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<CEquipe> equipes = new ArrayList<>();
        for (int i = 1; i <= nombreEquipes; i++) {
            equipes.add(new CEquipe("Equipe " + i));
        }

        preparerSimulation();
        CTournoi tournoi = new CTournoi(equipes, 50L,
                message -> afficherMessage("Tournoi", message));

        Thread gestionnaire = new Thread(() -> {
            try {
                tournoi.jouer();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                afficherMessage("Tournoi", "Simulation interrompue.");
            } finally {
                SwingUtilities.invokeLater(() -> definirCommandesActives(true));
            }
        }, "Gestionnaire du tournoi");
        gestionnaire.start();
    }

    private void preparerSimulation() {
        zoneScores.setText("");
        arbreTournoi.reinitialiser();
        definirCommandesActives(false);
    }

    private void definirCommandesActives(boolean actives) {
        boutonLancerMatch.setEnabled(actives);
        boutonLancerTournoi.setEnabled(actives);
        menuMatch.setEnabled(actives);
        menuTournoi.setEnabled(actives);
    }

    private void afficherMessage(String source, String message) {
        SwingUtilities.invokeLater(() -> {
            zoneScores.append("[" + source + "] " + message + "\n");
            zoneScores.setCaretPosition(zoneScores.getDocument().getLength());

            if (source.equals("Tournoi")) {
                arbreTournoi.ajouterMessage(message);
            }

            if (source.equals("Match individuel") && message.startsWith("Match terminé")) {
                definirCommandesActives(true);
            }
        });
    }
}