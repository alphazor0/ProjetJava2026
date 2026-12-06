package fr.seatech.volley;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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

    public CMatch(CEquipe equipe1, CEquipe equipe2) {
        this(equipe1, equipe2, 50L);
    }

    public CMatch(CEquipe equipe1, CEquipe equipe2, long delaiEntrePointsMs) {
        if (equipe1 == null || equipe2 == null || equipe1 == equipe2) {
            throw new IllegalArgumentException("Il faut deux équipes différentes.");
        }
        if (delaiEntrePointsMs < 0) {
            throw new IllegalArgumentException("Le délai ne peut pas être négatif.");
        }

        this.equipe1 = equipe1;
        this.equipe2 = equipe2;
        this.delaiEntrePointsMs = delaiEntrePointsMs;
    }

    @Override
    public void run() {
        jouer();
    }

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
        System.out.printf(
                "Match terminé : %s gagne %d sets à %d.%n",
                vainqueur,
                Math.max(setsGagnesEquipe1, setsGagnesEquipe2),
                Math.min(setsGagnesEquipe1, setsGagnesEquipe2)
        );
    }

    public CEquipe getVainqueur() {
        return vainqueur;
    }

    public boolean estTermine() {
        return termine;
    }

    public List<CSet> getSets() {
        return List.copyOf(sets);
    }
}