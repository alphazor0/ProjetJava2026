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

    /**
     * Crée un set classique ou décisif entre deux équipes distinctes.
     * @param equipe1 équipe représentée par le premier score
     * @param equipe2 équipe représentée par le second score
     * @param setDecisif vrai pour un set décisif en 15 points, faux pour un set en 25
     * @throws IllegalArgumentException si les équipes sont nulles ou identiques
     */
    public CSet(CEquipe equipe1, CEquipe equipe2, boolean setDecisif) {
        if (equipe1 == null || equipe2 == null || equipe1 == equipe2) {
            throw new IllegalArgumentException("Il faut deux équipes différentes.");
        }

        this.equipe1 = equipe1;
        this.equipe2 = equipe2;
        this.pointsMinimum = setDecisif ? 15 : 25;
    }

    /**
     * Ajoute un point à l'équipe désignée si elle participe au set.
     * @param equipe équipe qui marque
     * @throws IllegalArgumentException si l'équipe ne joue pas ce set
     * @throws IllegalStateException si le set est déjà terminé
     */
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

    /** @return vrai si une équipe a atteint le seuil avec au moins deux points d'avance */
    public boolean estTermine() {
        return getVainqueur() != null;
    }

    /** @return équipe gagnante, ou null tant que le set n'est pas terminé */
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

    /** @return points marqués par la première équipe */
    public int getScoreEquipe1() {
        return scoreEquipe1;
    }

    /** @return points marqués par la seconde équipe */
    public int getScoreEquipe2() {
        return scoreEquipe2;
    }
}