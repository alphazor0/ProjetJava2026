package fr.seatech.volley;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Vérifie la simulation des matchs et leur exécution dans des threads.
 * Assistance IA : tests générés avec IA pour vérifier le bon comportement du match
 */
class CMatchTest {

    /** Vérifie la fin du match, ses sets, son vainqueur et les statistiques associées. */
    @Test
    void unMatchSeTermineEtMetAJourLesStatistiques() {
        CEquipe equipeA = new CEquipe("A");
        CEquipe equipeB = new CEquipe("B");
        CMatch match = new CMatch(equipeA, equipeB, 0L);

        match.jouer();

        assertTrue(match.estTermine());
        assertNotNull(match.getVainqueur());
        assertTrue(match.getVainqueur() == equipeA
                || match.getVainqueur() == equipeB);

        assertTrue(match.getSets().size() >= 3);
        assertTrue(match.getSets().size() <= 5);

        long setsGagnesParLeVainqueur = match.getSets().stream()
                .filter(set -> set.getVainqueur() == match.getVainqueur())
                .count();
        assertEquals(3, setsGagnesParLeVainqueur);

        assertEquals(1, equipeA.getMatchsGagnes() + equipeB.getMatchsGagnes());
        assertEquals(1, equipeA.getMatchsPerdus() + equipeB.getMatchsPerdus());

        for (int i = 0; i < match.getSets().size(); i++) {
            CSet set = match.getSets().get(i);
            CEquipe gagnantDuSet = set.getVainqueur();

            int scoreGagnant = gagnantDuSet == equipeA
                    ? set.getScoreEquipe1()
                    : set.getScoreEquipe2();
            int scorePerdant = gagnantDuSet == equipeA
                    ? set.getScoreEquipe2()
                    : set.getScoreEquipe1();

            int minimum = i == 4 ? 15 : 25;
            assertTrue(scoreGagnant >= minimum);
            assertTrue(scoreGagnant - scorePerdant >= 2);
        }
    }

    /** Vérifie que deux matchs lancés sur des threads se terminent sans rester bloqués. */
    @Test
    void deuxMatchsLancesDansDesThreadsSeTerminantCorrectement()
            throws InterruptedException {
        CMatch match1 = new CMatch(
                new CEquipe("A"), new CEquipe("B"), 0L);
        CMatch match2 = new CMatch(
                new CEquipe("C"), new CEquipe("D"), 0L);

        Thread thread1 = new Thread(match1, "Test match 1");
        Thread thread2 = new Thread(match2, "Test match 2");

        thread1.start();
        thread2.start();

        thread1.join(5000);
        thread2.join(5000);

        if (thread1.isAlive()) {
            thread1.interrupt();
        }
        if (thread2.isAlive()) {
            thread2.interrupt();
        }

        thread1.join(1000);
        thread2.join(1000);

        assertFalse(thread1.isAlive(), "Le premier thread devrait être terminé.");
        assertFalse(thread2.isAlive(), "Le second thread devrait être terminé.");
        assertTrue(match1.estTermine());
        assertTrue(match2.estTermine());
    }
}