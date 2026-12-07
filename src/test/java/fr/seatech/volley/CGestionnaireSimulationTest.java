package fr.seatech.volley;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Vérifie que le gestionnaire exécute une liste de matchs et attend leur fin.
 * Assistance IA : implémentation des tests par IA pour vérifier le comportement attendu
 */
class CGestionnaireSimulationTest {

    /** Vérifie que le gestionnaire attend la fin de chaque match de la phase. */
    @Test
    void executeTousLesMatchsDeLaListeEtAttendLeurFin() throws InterruptedException {
        List<CMatch> matchs = List.of(
                new CMatch(new CEquipe("A"), new CEquipe("B"), 0L),
                new CMatch(new CEquipe("C"), new CEquipe("D"), 0L),
                new CMatch(new CEquipe("E"), new CEquipe("F"), 0L)
        );

        new CGestionnaireSimulation().executer(matchs);

        for (CMatch match : matchs) {
            assertTrue(match.estTermine(), "Chaque match doit être terminé.");
            assertTrue(match.getVainqueur() != null, "Chaque match doit avoir un vainqueur.");
        }
    }
}