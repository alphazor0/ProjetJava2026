package fr.seatech.volley;

/**
 * Gère le score et la règle de victoire d'un set de volley.
 */
public class CSet {
    private final CEquipe equipe1;
    private final CEquipe equipe2;
    private final int pointsMinimum;

    private int scoreEquipe1;
    private int scoreEquipe2;

    public CSet(CEquipe equipe1, CEquipe equipe2, boolean setDecisif) {
        if (equipe1 == null || equipe2 == null || equipe1 == equipe2) {
            throw new IllegalArgumentException("Il faut deux équipes différentes.");
        }

        this.equipe1 = equipe1;
        this.equipe2 = equipe2;
        this.pointsMinimum = setDecisif ? 15 : 25;
    }

    public void ajouterPoint(CEquipe equipe) {
        if (estTermine()) {
            throw new IllegalStateException("Le set est déjà terminé.");
        }

        if (equipe == equipe1) {
            scoreEquipe1++;
        } else if (equipe == equipe2) {
            scoreEquipe2++;
        } else {
            throw new IllegalArgumentException("Cette équipe ne participe pas au set.");
        }
    }

    public boolean estTermine() {
        return getVainqueur() != null;
    }

    public CEquipe getVainqueur() {
        if (scoreEquipe1 >= pointsMinimum
                && scoreEquipe1 - scoreEquipe2 >= 2) {
            return equipe1;
        }

        if (scoreEquipe2 >= pointsMinimum
                && scoreEquipe2 - scoreEquipe1 >= 2) {
            return equipe2;
        }

        return null;
    }

    public int getScoreEquipe1() {
        return scoreEquipe1;
    }

    public int getScoreEquipe2() {
        return scoreEquipe2;
    }
}