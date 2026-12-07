package fr.seatech.volley;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Fenêtre principale de l'application de tournoi.
 * Assistance IA : aide pour debugger la gestion de l'interface graphique
 */
public class CFenetrePrincipale extends JFrame {
    private static final long serialVersionUID = 1L;
    private final JTextArea zoneScores = new JTextArea();
    private final CArbreTournoi arbreTournoi = new CArbreTournoi();
    private final JButton boutonLancerMatch = new JButton("Lancer un match individuel");
    private final JButton boutonLancerTournoi = new JButton("Lancer un tournoi");
    private final JMenuItem menuMatch = new JMenuItem("Match individuel");
    private final JMenuItem menuTournoi = new JMenuItem("Lancer un tournoi");
    private final JTabbedPane ongletsCentre = new JTabbedPane();
    private final JComboBox<Integer> choixNombreEquipes =
            new JComboBox<>(new Integer[] { 4, 8, 16 });
    private final DefaultTableModel modeleEquipes =
            new DefaultTableModel(new Object[] { "Nom de l'équipe" }, 0);
    private final DefaultTableModel modeleClassement = new DefaultTableModel(
            new Object[] { "Rang", "Équipe", "Matchs gagnés", "Matchs perdus" }, 0) {
        private static final long serialVersionUID = 1L;

        /** Rend les cellules du classement non modifiables par l'utilisateur. */
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table;

    /** Construit la fenêtre, ses onglets, ses commandes et les actions associées. */
    public CFenetrePrincipale() {
        setTitle("Tournoi de volley");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(900, 600));
        getContentPane().setLayout(new BorderLayout(8, 8));
        construireMenu();

        JLabel titre = new JLabel("Tournoi de volley", SwingConstants.CENTER);
        getContentPane().add(titre, BorderLayout.NORTH);

        zoneScores.setEditable(false);

        JPanel Équipes = new JPanel();
        ongletsCentre.addTab("Équipes", null, Équipes, null);
        Équipes.setLayout(new BorderLayout(0, 0));

        JPanel panneauChoixEquipes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panneauChoixEquipes.add(new JLabel("Nombre d'équipes :"));
        panneauChoixEquipes.add(choixNombreEquipes);
        Équipes.add(panneauChoixEquipes, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane();
        Équipes.add(scrollPane, BorderLayout.CENTER);

        table = new JTable();
        table.setModel(modeleEquipes);
        table.setFillsViewportHeight(true);
        scrollPane.setViewportView(table);
        choixNombreEquipes.addActionListener(event -> mettreAJourNombreEquipes());
        mettreAJourNombreEquipes();

        ongletsCentre.addTab("Tableaux du tournoi", arbreTournoi);
        ongletsCentre.addTab("Classement", new JScrollPane(new JTable(modeleClassement)));
        ongletsCentre.addTab("Journal", new JScrollPane(zoneScores));
        getContentPane().add(ongletsCentre, BorderLayout.CENTER);

        JButton boutonQuitter = new JButton("Quitter");
        JPanel panneauBoutons = new JPanel(new FlowLayout());
        panneauBoutons.add(boutonLancerMatch);
        panneauBoutons.add(boutonLancerTournoi);
        panneauBoutons.add(boutonQuitter);
        getContentPane().add(panneauBoutons, BorderLayout.SOUTH);

        boutonLancerMatch.addActionListener(event -> lancerMatch());
        boutonLancerTournoi.addActionListener(event -> demanderEtLancerTournoi());
        boutonQuitter.addActionListener(event -> dispose());

        pack();
        setLocationRelativeTo(null);
    }

    /** Crée le menu Simulation et relie ses éléments aux commandes de la fenêtre. */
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

    /** Valide les deux équipes puis démarre leur match dans un thread séparé. */
    private void lancerMatch() {
        List<CEquipe> equipes;
        try {
            equipes = lireEquipes(2);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Équipes invalides", JOptionPane.ERROR_MESSAGE);
            return;
        }

        preparerSimulation();
        CMatch match = new CMatch(equipes.get(0), equipes.get(1), 50L,
                message -> afficherMessage("Match individuel", message));

        new Thread(match, "Match individuel").start();
    }

    /** Demande les paramètres, valide les équipes puis lance le tournoi en arrière-plan. */
    private void demanderEtLancerTournoi() {
        JComboBox<Integer> choixNombre = new JComboBox<>(new Integer[] { 4, 8, 16 });
        choixNombre.setSelectedItem(choixNombreEquipes.getSelectedItem());
        JSpinner choixDelai = new JSpinner(new SpinnerNumberModel(50, 0, 2000, 10));

        JPanel parametres = new JPanel(new GridLayout(0, 2, 8, 8));
        parametres.add(new JLabel("Nombre d'équipes :"));
        parametres.add(choixNombre);
        parametres.add(new JLabel("Délai entre les points (ms) :"));
        parametres.add(choixDelai);

        int choix = JOptionPane.showConfirmDialog(
                this, parametres, "Paramètres du tournoi",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choix != JOptionPane.OK_OPTION) {
            return;
        }

        int nombreEquipes = (Integer) choixNombre.getSelectedItem();
        choixNombreEquipes.setSelectedItem(nombreEquipes);

        List<CEquipe> equipes;
        try {
            equipes = lireEquipes(nombreEquipes);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Équipes invalides", JOptionPane.ERROR_MESSAGE);
            return;
        }

        long delaiEntrePointsMs = ((Number) choixDelai.getValue()).longValue();
        preparerSimulation();
        CTournoi tournoi = new CTournoi(equipes, delaiEntrePointsMs,
                message -> afficherMessage("Tournoi", message));

        Thread gestionnaire = new Thread(() -> {
            try {
                List<CEquipe> classement = tournoi.jouer();
                SwingUtilities.invokeLater(() -> afficherClassement(classement));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                afficherMessage("Tournoi", "Simulation interrompue.");
            } finally {
                SwingUtilities.invokeLater(() -> definirCommandesActives(true));
            }
        }, "Gestionnaire du tournoi");
        gestionnaire.start();
    }

    /** Lit les noms demandés, les valide et crée les objets équipe. */
    private List<CEquipe> lireEquipes(int nombreEquipes) {
        if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
            throw new IllegalArgumentException("Valide le nom de l'équipe en cours de modification.");
        }

        List<CEquipe> equipes = new ArrayList<>();
        Set<String> noms = new HashSet<>();
        for (int i = 0; i < nombreEquipes; i++) {
            Object valeur = modeleEquipes.getValueAt(i, 0);
            String nom = valeur == null ? "" : valeur.toString().trim();
            if (nom.isEmpty()) {
                throw new IllegalArgumentException("Le nom d'une équipe ne peut pas être vide.");
            }
            if (!noms.add(nom.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Les noms des équipes doivent être distincts.");
            }
            equipes.add(new CEquipe(nom));
        }
        return equipes;
    }

    /** Ajuste le nombre de lignes du tableau selon le format sélectionné. */
    private void mettreAJourNombreEquipes() {
        int nombreEquipes = (Integer) choixNombreEquipes.getSelectedItem();
        while (modeleEquipes.getRowCount() < nombreEquipes) {
            modeleEquipes.addRow(new Object[] { "Equipe " + (modeleEquipes.getRowCount() + 1) });
        }
        while (modeleEquipes.getRowCount() > nombreEquipes) {
            modeleEquipes.removeRow(modeleEquipes.getRowCount() - 1);
        }
    }

    /** Remplit le tableau de classement final avec les équipes et leurs statistiques. */
    private void afficherClassement(List<CEquipe> classement) {
        modeleClassement.setRowCount(0);
        for (int i = 0; i < classement.size(); i++) {
            CEquipe equipe = classement.get(i);
            modeleClassement.addRow(new Object[] {
                    i + 1,
                    equipe.getNom(),
                    equipe.getMatchsGagnes(),
                    equipe.getMatchsPerdus()
            });
        }
    }

    /** Efface les résultats précédents et désactive les commandes pendant la simulation. */
    private void preparerSimulation() {
        zoneScores.setText("");
        modeleClassement.setRowCount(0);
        arbreTournoi.reinitialiser();
        definirCommandesActives(false);
    }

    /** Active ou désactive les boutons et les entrées de menu de lancement. */
    private void definirCommandesActives(boolean actives) {
        boutonLancerMatch.setEnabled(actives);
        boutonLancerTournoi.setEnabled(actives);
        menuMatch.setEnabled(actives);
        menuTournoi.setEnabled(actives);
    }

    /** Ajoute un message au journal et transmet les résultats du tournoi à la vue graphique sur l'EDT. */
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
