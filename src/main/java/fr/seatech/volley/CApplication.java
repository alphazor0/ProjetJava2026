package fr.seatech.volley;

/**
 * Point d'entrée pour la simulation
 */
public class CApplication {
    public static void main(String[] args) {
        CEquipe equipe1 = new CEquipe("Equipe A");
        CEquipe equipe2 = new CEquipe("Equipe B");

        CMatch match = new CMatch(equipe1, equipe2);
        match.jouer();

        System.out.printf(
                "%s : %d victoire(s), %d défaite(s)%n",
                equipe1,
                equipe1.getMatchsGagnes(),
                equipe1.getMatchsPerdus()
        );
        System.out.printf(
                "%s : %d victoire(s), %d défaite(s)%n",
                equipe2,
                equipe2.getMatchsGagnes(),
                equipe2.getMatchsPerdus()
        );
    }
}