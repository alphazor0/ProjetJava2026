package fr.seatech.volley;

/**
 * Point d'entrée pour la simulation
 */
public class CApplication {
	public static void main(String[] args) {
	    CEquipe equipe1 = new CEquipe("Equipe A");
	    CEquipe equipe2 = new CEquipe("Equipe B");
	    CEquipe equipe3 = new CEquipe("Equipe C");
	    CEquipe equipe4 = new CEquipe("Equipe D");

	    CMatch match1 = new CMatch(equipe1, equipe2);
	    CMatch match2 = new CMatch(equipe3, equipe4);

	    Thread thread1 = new Thread(match1, "Match 1");
	    Thread thread2 = new Thread(match2, "Match 2");

	    thread1.start();
	    thread2.start();

	    try {
	        thread1.join();
	        thread2.join();
	    } catch (InterruptedException e) {
	        Thread.currentThread().interrupt();
	        System.err.println("L'attente des matchs a été interrompue.");
	        return;
	    }

	    System.out.println("Les deux matchs sont terminés.");
	}
}