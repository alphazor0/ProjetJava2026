package fr.seatech.volley;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Simule un match de volley en mode console, reste à traiter le multithreading
 */
public class CMatch {
    private final CEquipe equipe1;
    private final CEquipe equipe2;
    private final List<CSet> sets = new ArrayList<>();
    private final Random hasard = new Random();

    private int setsGagnesEquipe1;
    private int setsGagnesEquipe2;
    private CEquipe vainqueur;
    private boolean termine;

    public CMatch(CEquipe equipe1, CEquipe equipe2) {
        if (equipe1 == null || equipe2 == null || equipe1 == equipe2) {
            throw new IllegalArgumentException("Il faut deux équipes différentes.");
        }

        this.equipe1 = equipe1;
        this.equipe2 = equipe2;
    }

    public void jouer() {
        if (termine) {
            throw new IllegalStateException("Ce match est déjà terminé.");
        }

        while (setsGagnesEquipe1 < 3 && setsGagnesEquipe2 < 3) {
            boolean setDecisif = setsGagnesEquipe1 == 2 && setsGagnesEquipe2 == 2;
            CSet set = new CSet(equipe1, equipe2, setDecisif);
            sets.add(set);

            while (!set.estTermine()) {
                CEquipe equipeQuiMarque = hasard.nextBoolean() ? equipe1 : equipe2;
                set.ajouterPoint(equipeQuiMarque);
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