package fr.seatech.volley;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Organise un tournoi à double élimination pour 4, 8 ou 16 équipes.
 * Assistance IA : aide pour comprendre la logique des threads et génération
 * pour corriger des erreurs de logiques précédentes
 */
public class CTournoi {
    private final List<CEquipe> equipes;
    private final long delaiEntrePointsMs;
    private final Consumer<String> observateur;
    private final CGestionnaireSimulation gestionnaire = new CGestionnaireSimulation();
    private final CClassement classement = new CClassement();

    private int nombreMatchsJoues;
    private List<CEquipe> classementFinal = List.of();

    /**
     * Prépare un tournoi et vérifie le format, les équipes et les paramètres de simulation.
     * @param equipes équipes inscrites au tournoi
     * @param delaiEntrePointsMs pause entre les points des matchs
     * @param observateur reçoit les événements et les résultats du tournoi
     * @throws IllegalArgumentException si les paramètres sont invalides ou une équipe est dupliquée
     */
    public CTournoi(List<CEquipe> equipes, long delaiEntrePointsMs,
            Consumer<String> observateur) {
        if (equipes == null || !(equipes.size() == 4 || equipes.size() == 8
                || equipes.size() == 16)) {
            throw new IllegalArgumentException("Le tournoi accepte 4, 8 ou 16 équipes");
        }
        if (delaiEntrePointsMs < 0 || observateur == null) {
            throw new IllegalArgumentException("Délai ou observateur invalide");
        }

        Set<CEquipe> equipesUniques = new HashSet<>(equipes);
        if (equipesUniques.size() != equipes.size() || equipes.contains(null)) {
            throw new IllegalArgumentException("Chaque équipe doit être unique et non null");
        }

        this.equipes = List.copyOf(equipes);
        this.delaiEntrePointsMs = delaiEntrePointsMs;
        this.observateur = observateur;
    }

    /**
     * Joue le tableau principal, le tableau secondaire et la finale.
     * Cette méthode attend la fin de chaque phase  l'interface doit l'appeler en
     * arrière-plan.
     *
     * @return classement final, du premier au dernier
     * @throws InterruptedException si le thread qui coordonne le tournoi est
     *                              interrompu
     */
    public List<CEquipe> jouer() throws InterruptedException {
        ResultatTableaux tableaux = jouerTableaux();
        ResultatFinal finale = jouerGrandeFinale(
                tableaux.championPrincipal(), tableaux.championSecondaire());

        classementFinal = construireClassementFinal(finale, tableaux.elimineesParPhase());
        publierClassementFinal();
        return classementFinal;
    }

    /** Fait progresser les tableaux principal et secondaire jusqu'à leurs deux champions */
    private ResultatTableaux jouerTableaux() throws InterruptedException {
        List<CEquipe> tableauPrincipal = new ArrayList<>(equipes);
        List<CEquipe> tableauSecondaire = new ArrayList<>();
        List<List<CEquipe>> elimineesParPhase = new ArrayList<>();
        int numeroTourPrincipal = 1;
        int numeroTourSecondaire = 1;

        observateur.accept("Début du tournoi à double élimination.");

        while (tableauPrincipal.size() > 1) {
            observateur.accept("Tableau principal, tour " + numeroTourPrincipal + ".");
            ResultatManche principal = jouerManche(
                    tableauPrincipal, "Tableau principal - tour " + numeroTourPrincipal);
            tableauPrincipal = principal.gagnants();

            ResultatProgression secondaire = jouerTourSecondaire(
                    principal.perdants(), tableauSecondaire, numeroTourSecondaire);
            tableauSecondaire = secondaire.gagnants();
            elimineesParPhase.addAll(secondaire.eliminees());
            numeroTourSecondaire = secondaire.prochainNumeroTour();

            ResultatProgression reduction = reduireTableauSecondaire(
                    tableauPrincipal, tableauSecondaire, numeroTourSecondaire);
            tableauSecondaire = reduction.gagnants();
            elimineesParPhase.addAll(reduction.eliminees());
            numeroTourSecondaire = reduction.prochainNumeroTour();

            numeroTourPrincipal++;
        }

        return new ResultatTableaux(
                tableauPrincipal.get(0), tableauSecondaire.get(0), elimineesParPhase);
    }

    /** Fait entrer les perdants du principal dans le secondaire et joue leur tour */
    private ResultatProgression jouerTourSecondaire(
            List<CEquipe> perdantsPrincipal,
            List<CEquipe> tableauSecondaire,
            int numeroTourSecondaire) throws InterruptedException {
        List<CEquipe> equipesCroisees = new ArrayList<>();
        if (tableauSecondaire.isEmpty()) {
            equipesCroisees.addAll(perdantsPrincipal);
        } else {
            if (tableauSecondaire.size() != perdantsPrincipal.size()) {
                throw new IllegalStateException("Les tableaux ne peuvent pas être appariés.");
            }

            for (int i = 0; i < tableauSecondaire.size(); i++) {
                equipesCroisees.add(tableauSecondaire.get(i));
                equipesCroisees.add(perdantsPrincipal.get(i));
            }
        }

        ResultatManche secondaire = jouerManche(
                equipesCroisees, "Tableau secondaire - tour " + numeroTourSecondaire);
        return new ResultatProgression(
                secondaire.gagnants(), List.of(secondaire.perdants()), numeroTourSecondaire + 1);
    }

    /** Réduit le tableau secondaire au nombre d'équipes nécessaire pour le tour suivant */
    private ResultatProgression reduireTableauSecondaire(
            List<CEquipe> tableauPrincipal,
            List<CEquipe> tableauSecondaire,
            int numeroTourSecondaire) throws InterruptedException {
        int tailleCibleSecondaire = tableauPrincipal.size() / 2;
        List<CEquipe> equipesEliminees = new ArrayList<>();

        while (tableauPrincipal.size() > 1
                && tableauSecondaire.size() > tailleCibleSecondaire) {
            ResultatManche secondaire = jouerManche(
                    tableauSecondaire, "Tableau secondaire - tour " + numeroTourSecondaire++);
            tableauSecondaire = secondaire.gagnants();
            equipesEliminees.addAll(secondaire.perdants());
        }

        return new ResultatProgression(
                tableauSecondaire, List.of(equipesEliminees), numeroTourSecondaire);
    }

    /** Joue la finale et organise une revanche si le champion du secondaire gagne la première */
    private ResultatFinal jouerGrandeFinale(
            CEquipe championTableauPrincipal,
            CEquipe championTableauSecondaire) throws InterruptedException {
        ResultatManche grandeFinale = jouerManche(
                List.of(championTableauPrincipal, championTableauSecondaire), "Grande finale");

        CEquipe champion = grandeFinale.gagnants().get(0);
        CEquipe finaliste = grandeFinale.perdants().get(0);

        if (champion == championTableauSecondaire) {
            observateur.accept("Le tableau secondaire a gagné : une seconde finale est nécessaire.");
            ResultatManche finaleDecisive = jouerManche(
                    List.of(championTableauPrincipal, championTableauSecondaire),
                    "Grande finale décisive");
            champion = finaleDecisive.gagnants().get(0);
            finaliste = finaleDecisive.perdants().get(0);
        }

        return new ResultatFinal(champion, finaliste);
    }

    /** Assemble le classement final à partir de la finale et des éliminations successives */
    private List<CEquipe> construireClassementFinal(
            ResultatFinal finale,
            List<List<CEquipe>> elimineesParPhase) {
        List<CEquipe> resultat = new ArrayList<>();
        resultat.add(finale.champion());
        resultat.add(finale.finaliste());
        for (int i = elimineesParPhase.size() - 1; i >= 0; i--) {
            resultat.addAll(classement.classer(elimineesParPhase.get(i)));
        }
        return List.copyOf(resultat);
    }

    /** Envoie le classement final puis le message de fin à l'observateur */
    private void publierClassementFinal() {
        for (int i = 0; i < classementFinal.size(); i++) {
            observateur.accept((i + 1) + ". " + classementFinal.get(i));
        }
        observateur.accept("Tournoi terminé.");
    }


    /** Conserve les champions des deux tableaux et les équipes éliminées à chaque phase */
    private record ResultatTableaux(
            CEquipe championPrincipal,
            CEquipe championSecondaire,
            List<List<CEquipe>> elimineesParPhase) {
    }

    /** Regroupe l'état du tableau secondaire et le numéro du prochain tour */
    private record ResultatProgression(
            List<CEquipe> gagnants,
            List<List<CEquipe>> eliminees,
            int prochainNumeroTour) {
    }

    /** Contient les deux équipes issues de la grande finale */
    private record ResultatFinal(CEquipe champion, CEquipe finaliste) {
    }
    /** FEfectue l'appariement des équipes, exécute les matchs en parallèle et sépare gagnants et perdants */
    private ResultatManche jouerManche(List<CEquipe> participantes, String phase)
            throws InterruptedException {
        if (participantes.size() < 2 || participantes.size() % 2 != 0) {
            throw new IllegalArgumentException("Une phase doit contenir un nombre pair d'équipes.");
        }

        List<Rencontre> rencontres = new ArrayList<>();
        List<CMatch> matchs = new ArrayList<>();
        for (int i = 0; i < participantes.size(); i += 2) {
            CEquipe equipe1 = participantes.get(i);
            CEquipe equipe2 = participantes.get(i + 1);
            CMatch match = new CMatch(equipe1, equipe2, delaiEntrePointsMs,
                    message -> observateur.accept(phase + " — " + message));
            rencontres.add(new Rencontre(equipe1, equipe2, match));
            matchs.add(match);
        }

        gestionnaire.executer(matchs);
        nombreMatchsJoues += matchs.size();

        List<CEquipe> gagnants = new ArrayList<>();
        List<CEquipe> perdants = new ArrayList<>();
        for (Rencontre rencontre : rencontres) {
            CEquipe vainqueur = rencontre.match().getVainqueur();
            if (vainqueur == null) {
                throw new IllegalStateException("Un match de la phase n'a pas de vainqueur.");
            }
            gagnants.add(vainqueur);
            perdants.add(vainqueur == rencontre.equipe1()
                    ? rencontre.equipe2()
                    : rencontre.equipe1());
        }
        return new ResultatManche(gagnants, perdants);
    }

    /** @return nombre total de matchs exécutés  */
    public int getNombreMatchsJoues() {
        return nombreMatchsJoues;
    }

    /** @return classement final ou liste vide tant que le tournoi n'est pas fini */
    public List<CEquipe> getClassementFinal() {
        return classementFinal;
    }

    /** Relie un match aux deux équipes appariées pour récupérer son résultat */
    private record Rencontre(CEquipe equipe1, CEquipe equipe2, CMatch match) {
    }

    /** Sépare les gagnants et les perdants d'une phase du tableau */
    private record ResultatManche(List<CEquipe> gagnants, List<CEquipe> perdants) {
    }
}