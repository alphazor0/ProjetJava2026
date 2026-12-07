package fr.seatech.volley;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

/**
 * Affiche les tableaux du tournoi, les scores des rencontres et le vainqueur
 * final.
 *
 * Assistance IA : Génération pour la conception et l'implémentation de ce
 * composant spécifiquement pour l'affichage des matchs sur l'interface
 * graphique
 */

public class CArbreTournoi extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Pattern SCORE = Pattern.compile(
            "^Set\\s+(\\d+)\\s*:\\s*(.+?)\\s+(\\d+)\\s*-\\s*(\\d+)\\s+(.+)$");
    private static final Pattern RESULTAT = Pattern.compile(
            "^Match terminé : (.+) gagne (\\d+) sets à (\\d+)\\.$");

    private final JTabbedPane tableaux = new JTabbedPane();
    private final JLabel bandeauVainqueur = new JLabel("Vainqueur du tournoi : en attente", SwingConstants.CENTER);
    private final ZoneTableau principal = new ZoneTableau();
    private final ZoneTableau secondaire = new ZoneTableau();
    private final ZoneTableau finales = new ZoneTableau();
    private final Map<String, CarteMatch> cartes = new LinkedHashMap<>();

    /** Construit les onglets des tableaux et le bandeau du vainqueur final. */
    public CArbreTournoi() {
        super(new BorderLayout());
        tableaux.addTab("Tableau principal", principal.panneauDefilant());
        tableaux.addTab("Tableau secondaire", secondaire.panneauDefilant());
        tableaux.addTab("Finales", finales.panneauDefilant());
        bandeauVainqueur.setOpaque(true);
        bandeauVainqueur.setBackground(new Color(28, 125, 70));
        bandeauVainqueur.setForeground(Color.WHITE);
        bandeauVainqueur.setFont(bandeauVainqueur.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        bandeauVainqueur.setBorder(BorderFactory.createEmptyBorder(12, 8, 12, 8));
        add(bandeauVainqueur, BorderLayout.NORTH);
        add(tableaux, BorderLayout.CENTER);
        reinitialiser();
    }

    /** Efface les anciennes cartes et remet les tableaux à leur état initial. */
    public void reinitialiser() {
        bandeauVainqueur.setText("Vainqueur du tournoi : en attente");
        cartes.clear();
        principal.reinitialiser();
        secondaire.reinitialiser();
        finales.reinitialiser();
        tableaux.setSelectedIndex(0);
    }

    /** Interprète un message de tournoi pour mettre à jour le champion ou les cartes de match. */
    public void ajouterMessage(String message) {
        if (message.startsWith("1. ")) {
            bandeauVainqueur.setText("CHAMPION DU TOURNOI : " + message.substring(3));
            return;
        }

        int separateur = message.indexOf(" — ");
        if (separateur < 0) {
            return;
        }

        String phase = message.substring(0, separateur);
        String detail = message.substring(separateur + 3);
        Matcher score = SCORE.matcher(detail);
        if (score.matches()) {
            int numeroSet = Integer.parseInt(score.group(1));
            String equipe1 = score.group(2);
            int pointsEquipe1 = Integer.parseInt(score.group(3));
            int pointsEquipe2 = Integer.parseInt(score.group(4));
            String equipe2 = score.group(5);

            String cle = phase + "|" + equipe1 + "|" + equipe2;
            CarteMatch carte = cartes.get(cle);
            if (carte == null) {
                carte = new CarteMatch(phase, equipe1, equipe2);
                cartes.put(cle, carte);
                zonePour(phase).ajouterCarte(phase, carte);
            }
            carte.mettreAJourScore(numeroSet, pointsEquipe1, pointsEquipe2);
            return;
        }

        Matcher resultat = RESULTAT.matcher(detail);
        if (resultat.matches()) {
            String vainqueur = resultat.group(1);
            CarteMatch carte = cartes.values().stream()
                    .filter(candidate -> candidate.phase.equals(phase)
                            && !candidate.terminee
                            && candidate.contient(vainqueur))
                    .findFirst()
                    .orElse(null);
            if (carte != null) {
                carte.terminer(vainqueur,
                        Integer.parseInt(resultat.group(2)),
                        Integer.parseInt(resultat.group(3)));
            }
        }
    }

    /** Choisit le panneau correspondant au tableau principal, secondaire ou aux finales. */
    private ZoneTableau zonePour(String phase) {
        if (phase.startsWith("Tableau principal")) {
            return principal;
        }
        if (phase.startsWith("Tableau secondaire")) {
            return secondaire;
        }
        return finales;
    }

    /** Gère le panneau défilant, les colonnes et les cartes d'un tableau. */
    private static class ZoneTableau {
        private final CanevasTableau colonnes = new CanevasTableau();
        private final Map<String, ColonneTableau> colonnesParPhase = new LinkedHashMap<>();
        private final JLabel messageVide = new JLabel(
                "Lance un tournoi pour afficher les rencontres.", SwingConstants.CENTER);
        private final JScrollPane defilant = new JScrollPane(
                colonnes,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        /** Initialise la zone défilante et son message affiché avant le tournoi. */
        private ZoneTableau() {
            colonnes.setBackground(new Color(242, 245, 249));
            colonnes.add(messageVide);
            defilant.getHorizontalScrollBar().setUnitIncrement(18);
            defilant.getVerticalScrollBar().setUnitIncrement(18);
        }

        /** @return panneau avec barres de défilement contenant les cartes du tableau */
        private JScrollPane panneauDefilant() {
            return defilant;
        }

        /** Ajoute la carte à sa colonne et relie son match précédent si une équipe progresse. */
        private void ajouterCarte(String phase, CarteMatch carte) {
            if (colonnesParPhase.isEmpty()) {
                colonnes.remove(messageVide);
            }
            ColonneTableau colonne = colonnesParPhase.get(phase);
            if (colonne == null) {
                colonne = new ColonneTableau(phase);
                colonnesParPhase.put(phase, colonne);
                colonnes.add(colonne);
            }

            colonne.ajouter(carte);
            java.util.List<ColonneTableau> ordre = new java.util.ArrayList<>(
                    colonnesParPhase.values());
            int index = ordre.indexOf(colonne);
            if (index > 0) {
                ColonneTableau precedente = ordre.get(index - 1);
                for (CarteMatch source : precedente.cartes) {
                    if (source.vainqueur != null && carte.contient(source.vainqueur)) {
                        colonnes.ajouterLien(source, carte);
                        break;
                    }
                }
            }

            colonnes.revalidate();
            colonnes.repaint();
        }

        /** Supprime les colonnes et les liens puis réaffiche le message vide. */
        private void reinitialiser() {
            colonnes.removeAll();
            colonnes.effacerLiens();
            colonnesParPhase.clear();
            colonnes.add(messageVide);
            colonnes.revalidate();
            colonnes.repaint();
        }
    }

    /** Affiche verticalement les cartes d'une phase du tournoi. */
    private static class ColonneTableau extends JPanel {
        private static final long serialVersionUID = 1L;
        private final java.util.List<CarteMatch> cartes = new java.util.ArrayList<>();

        /** Crée une colonne verticale pour les matchs d'une phase. */
        private ColonneTableau(String phase) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(new Color(242, 245, 249));
            setBorder(BorderFactory.createTitledBorder(phase));
            setPreferredSize(new Dimension(250, 460));
        }

        /** Ajoute une carte de match et ajuste la hauteur de la colonne. */
        private void ajouter(CarteMatch carte) {
            carte.setAlignmentX(LEFT_ALIGNMENT);
            cartes.add(carte);
            add(carte);
            add(Box.createVerticalStrut(14));
            int hauteur = Math.max(460, cartes.size() * 114 + 35);
            setPreferredSize(new Dimension(250, hauteur));
        }
    }

    /** Dessine les colonnes de matchs et les liens de progression entre elles. */
    private static class CanevasTableau extends JPanel {
        private static final long serialVersionUID = 1L;
        private final java.util.List<Lien> liens = new java.util.ArrayList<>();

        /** Prépare la surface sur laquelle sont dessinées les colonnes et les liens. */
        private CanevasTableau() {
            super(new FlowLayout(FlowLayout.LEFT, 38, 18));
        }

        /** Mémorise le lien entre un match et celui auquel son vainqueur accède. */
        private void ajouterLien(CarteMatch source, CarteMatch destination) {
            liens.add(new Lien(source, destination));
        }

        /** Efface les liens de progression dessinés entre les colonnes. */
        private void effacerLiens() {
            liens.clear();
        }
        

        
        
        /** Dessine les liens de progression après avoir affiché le fond du canevas. */
        @Override
        protected void paintComponent(java.awt.Graphics graphics) {
            super.paintComponent(graphics);
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) graphics.create();
            g2.setColor(new Color(95, 119, 145));
            g2.setStroke(new java.awt.BasicStroke(2f));

            for (Lien lien : liens) {
                if (lien.source.getParent() == null || lien.destination.getParent() == null) {
                    continue;
                }
                java.awt.Point depart = javax.swing.SwingUtilities.convertPoint(
                        lien.source, lien.source.getWidth(), lien.source.getHeight() / 2, this);
                java.awt.Point arrivee = javax.swing.SwingUtilities.convertPoint(
                        lien.destination, 0, lien.destination.getHeight() / 2, this);
                int milieuX = (depart.x + arrivee.x) / 2;

                g2.drawLine(depart.x, depart.y, milieuX, depart.y);
                g2.drawLine(milieuX, depart.y, milieuX, arrivee.y);
                g2.drawLine(milieuX, arrivee.y, arrivee.x, arrivee.y);
                g2.fillPolygon(
                        new int[] { arrivee.x, arrivee.x - 7, arrivee.x - 7 },
                        new int[] { arrivee.y, arrivee.y - 4, arrivee.y + 4 },
                        3);
            }
            g2.dispose();
        }
    }

    /** Représente une connexion graphique entre deux cartes de match. */
    private record Lien(CarteMatch source, CarteMatch destination) {
    }

    /** Affiche les équipes, le score en cours et le résultat final d'un match. */
    private static class CarteMatch extends JPanel {
        private static final long serialVersionUID = 1L;
        private final String phase;
        private final String equipe1;
        private final String equipe2;
        private final JLabel titre = new JLabel("En cours", SwingConstants.CENTER);
        private final JLabel nomEquipe1;
        private final JLabel nomEquipe2;
        private final JLabel scoreEquipe1 = new JLabel("0 sets  |  0 pts");
        private final JLabel scoreEquipe2 = new JLabel("0 sets  |  0 pts");
        private int numeroSet;
        private int pointsEquipe1;
        private int pointsEquipe2;
        private int setsEquipe1;
        private int setsEquipe2;
        private boolean terminee;
        private String vainqueur;

        /** Crée la carte affichant la phase, les deux équipes et leurs scores. */
        private CarteMatch(String phase, String equipe1, String equipe2) {
            super(new GridLayout(0, 1, 3, 3));
            this.phase = phase;
            this.equipe1 = equipe1;
            this.equipe2 = equipe2;
            nomEquipe1 = new JLabel(equipe1);
            nomEquipe2 = new JLabel(equipe2);

            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(190, 200, 213)),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            setMaximumSize(new Dimension(220, 100));

            titre.setFont(titre.getFont().deriveFont(java.awt.Font.BOLD));
            add(titre);
            add(ligneEquipe(nomEquipe1, scoreEquipe1));
            add(ligneEquipe(nomEquipe2, scoreEquipe2));
        }

        /** Assemble le nom et le score d'une équipe sur une ligne de la carte. */
        private JPanel ligneEquipe(JLabel nom, JLabel score) {
            JPanel ligne = new JPanel(new BorderLayout(8, 0));
            ligne.setBackground(Color.WHITE);
            ligne.add(nom, BorderLayout.CENTER);
            score.setHorizontalAlignment(SwingConstants.RIGHT);
            ligne.add(score, BorderLayout.EAST);
            return ligne;
        }

        /** Met à jour les points du set courant et le nombre de sets gagnés. */
        private void mettreAJourScore(int set, int points1, int points2) {
            if (numeroSet > 0 && set > numeroSet) {
                if (pointsEquipe1 > pointsEquipe2) {
                    setsEquipe1++;
                } else {
                    setsEquipe2++;
                }
            }
            numeroSet = set;
            pointsEquipe1 = points1;
            pointsEquipe2 = points2;
            titre.setText("Set " + set + " en cours");
            scoreEquipe1.setText(setsEquipe1 + " sets  |  " + points1 + " pts");
            scoreEquipe2.setText(setsEquipe2 + " sets  |  " + points2 + " pts");
        }

        /** @return vrai si le nom correspond à l'une des deux équipes de la carte */
        private boolean contient(String equipe) {
            return equipe1.equals(equipe) || equipe2.equals(equipe);
        }

        /** Affiche le résultat final du match et met visuellement le vainqueur en évidence. */
        private void terminer(String vainqueur, int setsGagnes, int setsPerdus) {
            terminee = true;
            this.vainqueur = vainqueur;
            titre.setText("Terminé");
            if (equipe1.equals(vainqueur)) {
                setsEquipe1 = setsGagnes;
                setsEquipe2 = setsPerdus;
                nomEquipe1.setFont(nomEquipe1.getFont().deriveFont(java.awt.Font.BOLD));
                nomEquipe1.setForeground(new Color(28, 125, 70));
            } else {
                setsEquipe1 = setsPerdus;
                setsEquipe2 = setsGagnes;
                nomEquipe2.setFont(nomEquipe2.getFont().deriveFont(java.awt.Font.BOLD));
                nomEquipe2.setForeground(new Color(28, 125, 70));
            }
            scoreEquipe1.setText(setsEquipe1 + " sets");
            scoreEquipe2.setText(setsEquipe2 + " sets");
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(80, 170, 110), 2),
                    BorderFactory.createEmptyBorder(7, 9, 7, 9)));
            revalidate();
            repaint();
        }
    }
}