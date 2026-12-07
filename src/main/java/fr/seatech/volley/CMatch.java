package fr.seatech.volley;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Simule lezs matchs de volley avec gestion de threads
 */
public class CMatch implements Runnable {
    private final long delaiEntrePointsMs;

    private final CEquipe equipe1;
    private final CEquipe equipe2;
    private final List<CSet> sets = new ArrayList<>();
    private final Random hasard = new Random();

    private int setsGagnesEquipe1;
    private int setsGagnesEquipe2;
    private CEquipe vainqueur;
    private boolean termine;
    private boolean demarre;

    private final Consumer<String> observateurScore;

    /** Crée un match avec le délai par défaut et sans observateur de score externe. */
    public CMatch(CEquipe equipe1, CEquipe equipe2) {
        this(equipe1, equipe2, 50L, message -> {});
    }

    /** Crée un match avec un délai choisi et sans observateur de score externe. */
    public CMatch(CEquipe equipe1, CEquipe equipe2, long delaiEntrePointsMs) {
        this(equipe1, equipe2, delaiEntrePointsMs, message -> {});
    }

    /**
     * Crée un match et configure le délai ainsi que le destinataire des messages de score.
     * @param equipe1 première équipe
     * @param equipe2 seconde équipe
     * @param delaiEntrePointsMs pause entre deux points, en millisecondes
     * @param observateurScore reçoit les mises à jour du score et le résultat final
     * @throws IllegalArgumentException si les équipes, le délai ou l'observateur sont invalides
     */
    public CMatch(
            CEquipe equipe1,
            CEquipe equipe2,
            long delaiEntrePointsMs,
            Consumer<String> observateurScore) {

        if (equipe1 == null || equipe2 == null || equipe1 == equipe2) {
            throw new IllegalArgumentException("Il faut deux équipes différentes.");
        }
        if (delaiEntrePointsMs < 0 || observateurScore == null) {
            throw new IllegalArgumentException("Délai ou observateur invalide.");
        }

        this.equipe1 = equipe1;
        this.equipe2 = equipe2;
        this.delaiEntrePointsMs = delaiEntrePointsMs;
        this.observateurScore = observateurScore;
    }

    /** Point d'entrée ^our le thread  */
    @Override
    public void run() {
        jouer();
    }

    /** Lance une seule fois la simulation  */
    public void jouer() {
        if (demarre) {
            throw new IllegalStateException("Ce match a déjà été lancé.");
        }
        demarre = true;

        try {
            simulerMatch();
        } catch (InterruptedException e) {
            // On signale l'interruption au thread appelant.
            Thread.currentThread().interrupt();
        }
    }

    /** Joue les sets successifs, diffuse les scores et enregistre le vainqueur du match. */
    private void simulerMatch() throws InterruptedException {
        while (setsGagnesEquipe1 < 3 && setsGagnesEquipe2 < 3) {
            boolean setDecisif = setsGagnesEquipe1 == 2 && setsGagnesEquipe2 == 2;
            CSet set = new CSet(equipe1, equipe2, setDecisif);
            sets.add(set);

            while (!set.estTermine()) {
                CEquipe equipeQuiMarque = hasard.nextBoolean() ? equipe1 : equipe2;
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException("Match interrompu.");
                }
                set.ajouterPoint(equipeQuiMarque);
                observateurScore.accept(String.format(
                        "Set %d : %s %d - %d %s",
                        sets.size(),
                        equipe1,
                        set.getScoreEquipe1(),
                        set.getScoreEquipe2(),
                        equipe2
                ));

                if (!set.estTermine() && delaiEntrePointsMs > 0) {
                    Thread.sleep(delaiEntrePointsMs);
                }
            }

            if (set.getVainqueur() == equipe1) {
                setsGagnesEquipe1++;
            } else {
                setsGagnesEquipe2++;
            }

            System.out.printf(
                    "Set %d : %s %d - %d %s%n",
                    sets.size(),
                    equipe1,
                    set.getScoreEquipe1(),
                    set.getScoreEquipe2(),
                    equipe2
            );
        }

        if (setsGagnesEquipe1 == 3) {
            vainqueur = equipe1;
            equipe1.enregistrerVictoire();
            equipe2.enregistrerDefaite();
        } else {
            vainqueur = equipe2;
            equipe2.enregistrerVictoire();
            equipe1.enregistrerDefaite();
        }

        termine = true;
        String resultat = String.format(
                "Match terminé : %s gagne %d sets à %d.",
                vainqueur,
                Math.max(setsGagnesEquipe1, setsGagnesEquipe2),
                Math.min(setsGagnesEquipe1, setsGagnesEquipe2)
        );
        System.out.println(resultat);
        observateurScore.accept(resultat);
    }

    /** @return vainqueur une fois le match terminé, sinon null */
    public CEquipe getVainqueur() {
        return vainqueur;
    }

    /** @return vrai lorsque le match a atteint son résultat final */
    public boolean estTermine() {
        return termine;
    }

    /** @return copie non modifiable de la liste des sets joués */
    public List<CSet> getSets() {
        return List.copyOf(sets);
    }
}