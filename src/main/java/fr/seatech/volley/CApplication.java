package fr.seatech.volley;

/**
 * Lance l'application sur le fil graphique Swing.
 * Assistance IA : proposition initiale avec ChatGPT, à vérifier et adapter.
 */

/**
 * Point d'entrée pour la simulation
 */
public class CApplication {
    /** Crée et affiche la fenêtre principale sur l'Event Dispatch Thread de Swing. */
	public static void main(String[] args) {
	    javax.swing.SwingUtilities.invokeLater(() -> {
	        CFenetrePrincipale fenetre = new CFenetrePrincipale();
	        fenetre.setVisible(true);
	    });
	}
}