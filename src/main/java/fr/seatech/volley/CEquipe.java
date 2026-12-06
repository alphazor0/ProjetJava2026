package fr.seatech.volley;

/**
 * Représente une équipe et ses statistiques de tournoi.
 */
public class CEquipe {
    private final String nom;
    private int matchsGagnes;
    private int matchsPerdus;

    public CEquipe(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'équipe ne peut pas être vide.");
        }
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    public int getMatchsGagnes() {
        return matchsGagnes;
    }

    public int getMatchsPerdus() {
        return matchsPerdus;
    }

    public void enregistrerVictoire() {
        matchsGagnes++;
    }

    public void enregistrerDefaite() {
        matchsPerdus++;
    }

    @Override
    public String toString() {
        return nom;
    }
}