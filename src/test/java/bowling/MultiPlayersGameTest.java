package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MultiPlayerGameTest {

	private IPartieMultiJoueurs partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMultiJoueurs();
	}

	@Test
	void scenarioExemplePierreEtPaul() {
		String[] players = { "Pierre", "Paul" };

		assertEquals(
			"Prochain tir : joueur Pierre, tour n° 1, boule n° 1",
			partie.demarreNouvellePartie(players)
		);

		assertEquals(
			"Prochain tir : joueur Pierre, tour n° 1, boule n° 2",
			partie.enregistreLancer(5)
		);

		assertEquals(
			"Prochain tir : joueur Paul, tour n° 1, boule n° 1",
			partie.enregistreLancer(3)
		);

		// Paul fait un strike (10) -> son tour 1 est terminé, la main passe à Pierre (tour 2, boule 1)
		assertEquals(
			"Prochain tir : joueur Pierre, tour n° 2, boule n° 1",
			partie.enregistreLancer(10)
		);

		assertEquals(
			"Prochain tir : joueur Pierre, tour n° 2, boule n° 2",
			partie.enregistreLancer(7)
		);

		// Pierre fait 3 (7 + 3 = 10, spare) -> son tour 2 est terminé, la main passe à Paul (tour 2, boule 1)
		assertEquals(
			"Prochain tir : joueur Paul, tour n° 2, boule n° 1",
			partie.enregistreLancer(3)
		);

		// Pierre : tour 1 (5 + 3 = 8) + tour 2 (spare 10 + bonus 0 = 10) = 18
		assertEquals(18, partie.scorePour("Pierre"));

		// Paul : tour 1 (strike 10 + bonus 0 = 10) = 10
		assertEquals(10, partie.scorePour("Paul"));

		// Joueur absent de la partie
		assertThrows(IllegalArgumentException.class, () -> {
			partie.scorePour("Jacques");
		});
	}

	@Test
	void lancerAvantDemarrageDoitLeverException() {
		assertThrows(IllegalStateException.class, () -> {
			partie.enregistreLancer(5);
		}, "Impossible d'enregistrer un lancer tant que la partie n'est pas démarrée");
	}

	@Test
	void demarrageSansJoueurOuNullDoitLeverException() {
		assertThrows(IllegalArgumentException.class, () -> {
			partie.demarreNouvellePartie(null);
		});
		assertThrows(IllegalArgumentException.class, () -> {
			partie.demarreNouvellePartie(new String[0]);
		});
	}

	@Test
	void finDePartieMultiJoueurs() {
		String[] players = { "Alice", "Bob" };
		partie.demarreNouvellePartie(players);

		// 20 lancers pour Alice (10 tours) + 19 lancers pour Bob
		for (int i = 0; i < 39; i++) {
			partie.enregistreLancer(0);
		}

		// 40e lancer : dernier lancer de Bob -> fin de partie
		assertEquals("Partie terminée", partie.enregistreLancer(0));
		assertEquals(0, partie.scorePour("Alice"));
		assertEquals(0, partie.scorePour("Bob"));
	}
	@Test
	void nomJoueurNullDoitLeverException() {
		assertThrows(IllegalArgumentException.class, () -> {
			partie.demarreNouvellePartie(new String[]{ null });
		});
	}

	@Test
	void lancerApresFinDePartieRetournePartieTerminee() {
		String[] players = { "Alice" };
		partie.demarreNouvellePartie(players);

		for (int i = 0; i < 20; i++) {
			partie.enregistreLancer(0);
		}

		assertEquals("Partie terminée", partie.enregistreLancer(0));
	}
}