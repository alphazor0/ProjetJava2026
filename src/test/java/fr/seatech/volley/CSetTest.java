package fr.seatech.volley;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Vérifie les règles de victoire d'un set.
 * Assistance IA : écriture des tests pour vérifier le comportement attendu
 */
class CSetTest {

    @Test
    void setClassiqueSeTermineA25AvecDeuxPointsDEcart() {
        CEquipe equipeA = new CEquipe("A");
        CEquipe equipeB = new CEquipe("B");
        CSet set = new CSet(equipeA, equipeB, false);

        for (int i = 0; i < 24; i++) {
            set.ajouterPoint(equipeA);
        }
        for (int i = 0; i < 23; i++) {
            set.ajouterPoint(equipeB);
        }

        assertFalse(set.estTermine()); // 24–23
        set.ajouterPoint(equipeA);

        assertTrue(set.estTermine());  // 25–23
        assertSame(equipeA, set.getVainqueur());
    }

    @Test
    void setClassiqueContinueTantQueDeuxPointsDEcartManquent() {
        CEquipe equipeA = new CEquipe("A");
        CEquipe equipeB = new CEquipe("B");
        CSet set = new CSet(equipeA, equipeB, false);

        for (int i = 0; i < 24; i++) {
            set.ajouterPoint(equipeA);
            set.ajouterPoint(equipeB);
        }

        set.ajouterPoint(equipeA); // 25–24
        assertFalse(set.estTermine());

        set.ajouterPoint(equipeB); // 25–25
        set.ajouterPoint(equipeA); // 26–25
        assertFalse(set.estTermine());

        set.ajouterPoint(equipeA); // 27–25
        assertTrue(set.estTermine());
        assertSame(equipeA, set.getVainqueur());
    }

    @Test
    void setDecisifSeTermineA15AvecDeuxPointsDEcart() {
        CEquipe equipeA = new CEquipe("A");
        CEquipe equipeB = new CEquipe("B");
        CSet set = new CSet(equipeA, equipeB, true);

        for (int i = 0; i < 14; i++) {
            set.ajouterPoint(equipeA);
            set.ajouterPoint(equipeB);
        }

        set.ajouterPoint(equipeA); // 15–14
        assertFalse(set.estTermine());

        set.ajouterPoint(equipeA); // 16–14

        assertTrue(set.estTermine());
        assertSame(equipeA, set.getVainqueur());
    }
}