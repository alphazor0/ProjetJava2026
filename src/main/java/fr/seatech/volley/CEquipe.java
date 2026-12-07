package fr.seatech.volley;

/**
 * Représente une équipe et ses statistiques de tournoi.
 */
public class CEquipe {
    private final String nom;
    private int matchsGagnes;
    private int matchsPerdus;

    /**
     * Crée une équipe sans statistiques de match.
     * @param nom nom affiché de l'équipe
     * @throws IllegalArgumentException si le nom est nul ou vide
     */
    public CEquipe(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipe ne peut pas être vide.");
        }
        this.nom = nom;
    }

    /** @return nom de l'équipe */
    public String getNom() {
        return nom;
    }

    /** @return nombre de matchs gagnés */
    public int getMatchsGagnes() {
        return matchsGagnes;
    }

    /** @return nombre de matchs perdus */
    public int getMatchsPerdus() {
        return matchsPerdus;
    }

    /** Ajoute une victoire aux statistiques de l'équipe. */
    public void enregistrerVictoire() {
        matchsGagnes++;
    }

    /** Ajoute une défaite aux statistiques de l'équipe. */
    public void enregistrerDefaite() {
        matchsPerdus++;
    }

    /** @return nom de l'équipe pour son affichage dans les textes et composants Swing */
    @Override
    public String toString() {
        return nom;
    }
}