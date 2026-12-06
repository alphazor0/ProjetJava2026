package fr.seatech.volley;

import java.util.ArrayList;
import java.util.List;

/**
 * Lance tous les matchs d'une phase sur des threads distincts et attend leur
 * fin.
 * Assistance IA : aide pour la gestion des threads pour l'imlplémentation
 */
public class CGestionnaireSimulation {

    /**
     * Démarre chaque match de la liste dans son propre thread et attend la fin de
     * tous les matchs
     *
     * @param matchs matchs à exécuter en parallèle
     * @throws IllegalArgumentException si la liste est vide ou contient une valeur
     *                                  nulle
     * @throws InterruptedException     si le thread qui attend est interrompu
     */
    public void executer(List<CMatch> matchs) throws InterruptedException {
        if (matchs == null || matchs.isEmpty()) {
            throw new IllegalArgumentException("La liste des matchs est vide");
        }

        for (CMatch match : matchs) {
            if (match == null) {
                throw new IllegalArgumentException("La liste contient un match null");
            }
        }

        List<Thread> threads = new ArrayList<>();
        int numero = 1;

        for (CMatch match : matchs) {
            Thread thread = new Thread(match, "Match-" + numero++);
            threads.add(thread);
            thread.start();
        }

        try {
            for (Thread thread : threads) {
                thread.join();
            }
        } catch (InterruptedException e) {
            for (Thread thread : threads) {
                thread.interrupt();
            }
            throw e;
        }
    }
}