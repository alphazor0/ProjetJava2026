package fr.seatech.volley;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Vérifie le classement produit par un tournoi à double élimination.
 * Assistance IA : génération des tests par IA suite à un prompt encadré
 */
class CTournoiTest {

    /** Vérifie le classement complet et le nombre de matchs pour chaque format accepté. */
    @ParameterizedTest
    @ValueSource(ints = { 4, 8, 16 })
    void tournoiClasseToutesLesEquipesEtJoueLeNombreAttenduDeMatchs(int nombreEquipes)
            throws InterruptedException {
        List<CEquipe> equipes = new ArrayList<>();
        for (int i = 1; i <= nombreEquipes; i++) {
            equipes.add(new CEquipe("Equipe " + i));
        }
        CTournoi tournoi = new CTournoi(equipes, 0L, message -> {
        });

        List<CEquipe> classement = tournoi.jouer();

        assertEquals(nombreEquipes, classement.size());
        assertEquals(nombreEquipes, classement.stream().distinct().count());
        assertTrue(equipes.containsAll(classement));
        assertTrue(tournoi.getNombreMatchsJoues() >= 2 * nombreEquipes - 2);
        assertTrue(tournoi.getNombreMatchsJoues() <= 2 * nombreEquipes - 1);
        assertEquals(classement, tournoi.getClassementFinal());
    }

    /** Vérifie qu'un tournoi refuse une taille non prise en charge. */
    @Test
    void tournoiRefuseUnNombreDEquipesNonPrisEnCharge() {
        List<CEquipe> equipes = List.of(
                new CEquipe("A"), new CEquipe("B"), new CEquipe("C"));

        assertThrows(IllegalArgumentException.class,
                () -> new CTournoi(equipes, 0L, message -> {
                }));
    }
}