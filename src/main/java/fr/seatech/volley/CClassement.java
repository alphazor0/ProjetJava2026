package fr.seatech.volley;

import java.util.Comparator;
import java.util.List;

/**
 * Ordonne les équipes éliminées au même stade d'un tournoi.
 */
public class CClassement {

    /**
     * Trie d'abord par victoires décroissantes, puis par nom pour départager les égalités.
     *
     * @param equipes équipes à ordonner
     * @return nouvelle liste ordonnée
     */
    public List<CEquipe> classer(List<CEquipe> equipes) {
        if (equipes == null) {
            throw new IllegalArgumentException("La liste des équipes est absente.");
        }

        return equipes.stream()
                .sorted(Comparator.comparingInt(CEquipe::getMatchsGagnes)
                        .reversed()
                        .thenComparing(CEquipe::getNom))
                .toList();
    }
}