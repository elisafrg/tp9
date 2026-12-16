package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameRunTest {

	private PartieMonoJoueur partie;

	@BeforeEach
	public void setUp() {
		partie = new PartieMonoJoueur();
	}

	@Test
	void testBeginGame() {
		assertEquals(1, partie.numeroTourCourant(),
			"On doit commencer au tour n°1");
		assertEquals(1, partie.numeroProchainLancer(),
			"On doit commencer à la boule n°1");
	}

	@Test
	void passeAuTourSuivant() {
		assertTrue(partie.enregistreLancer(1), "Premier lancer, le tour continue");
		assertFalse(partie.enregistreLancer(1), "Deuxième lancer, le tour est fini");
		assertEquals(2, partie.numeroTourCourant(), "On doit être au tour n°2");
		assertEquals(1, partie.numeroProchainLancer(), "On doit être à la boule n°1");
	}

	@Test
	void testAllOnes() {
		lancerPlusieurs(20, 1);
		assertEquals(0, partie.numeroTourCourant(),
			"On a fini, le n° de tour doit être 0");
		assertTrue(partie.estTerminee(),
			"Le jeu doit être terminé");
	}

	@Test
	void testOneSpare() {
		faireUnSpare();
		assertEquals(2, partie.numeroTourCourant(),
			"On a fini le premier tour, le n° de tour doit être 2");
		assertEquals(1, partie.numeroProchainLancer(),
			"On doit commencer le tour à la boule n°1");
	}

	@Test
	void testOneStrike() {
		faireUnStrike();

		assertEquals(2, partie.numeroTourCourant(),
			"On a fini le premier tour, le n° de tour doit être 2");
		assertEquals(1, partie.numeroProchainLancer(),
			"On doit commencer le tour à la boule n°1");
	}

	/**
	 * Pas plus de 20 boules dans un jeu
	 */
	@Test
	void unLancerDeTrop() {
		lancerPlusieurs(20, 0); // Le jeu est fini

		assertThrows(IllegalStateException.class, () -> {
			// On doit avoir une exception
			partie.enregistreLancer(0);
		}, "Le jeu est fini, on doit avoir une exception");
	}

	// --- Validation des entrées et cas limites ---

	@Test
	void lancerNegatifDoitLeverException() {
		assertThrows(IllegalArgumentException.class, () -> {
			partie.enregistreLancer(-1);
		}, "Un nombre de quilles négatif est interdit");
	}

	@Test
	void plusDeDixQuillesSurPremierLancerDoitLeverException() {
		assertThrows(IllegalArgumentException.class, () -> {
			partie.enregistreLancer(11);
		}, "On ne peut pas abattre plus de 10 quilles");
	}

	@Test
	void sommeSuperieureADixDansUnTourNormalDoitLeverException() {
		partie.enregistreLancer(6);
		assertThrows(IllegalArgumentException.class, () -> {
			partie.enregistreLancer(5);
		}, "La somme des deux lancers d'un tour normal ne peut pas dépasser 10");
	}

	@Test
	void lancerNegatifAuDernierTourDoitLeverException() {
		lancerPlusieurs(18, 0); // On arrive au tour 10
		assertThrows(IllegalArgumentException.class, () -> {
			partie.enregistreLancer(-2);
		});
	}

	@Test
	void spareAuDernierTourDonneUnTroisiemeLancer() {
		lancerPlusieurs(18, 0); // 9 tours à 0
		assertEquals(10, partie.numeroTourCourant());

		assertTrue(partie.enregistreLancer(4), "1er lancer du 10e tour : continue");
		assertEquals(2, partie.numeroProchainLancer());

		assertTrue(partie.enregistreLancer(6), "2e lancer (spare) au 10e tour : donne droit à un 3e lancer");
		assertEquals(3, partie.numeroProchainLancer());
		assertFalse(partie.estTerminee());

		assertFalse(partie.enregistreLancer(5), "3e lancer : le tour et la partie se terminent");
		assertTrue(partie.estTerminee());
		assertEquals(0, partie.numeroProchainLancer());
		assertEquals(15, partie.score());
	}

	@Test
	void strikeAuDernierTourDonneDeuxLancersBonus() {
		lancerPlusieurs(18, 0); // 9 tours à 0

		assertTrue(partie.enregistreLancer(10), "Strike au 10e tour : continue");
		assertEquals(2, partie.numeroProchainLancer());

		assertTrue(partie.enregistreLancer(3), "2e lancer au 10e tour : continue");
		assertEquals(3, partie.numeroProchainLancer());

		assertFalse(partie.enregistreLancer(4), "3e lancer au 10e tour : partie terminée");
		assertTrue(partie.estTerminee());
		assertEquals(17, partie.score());
	}

	@Test
	void pasDeTroisiemeLancerSansStrikeNiSpareAuDernierTour() {
		lancerPlusieurs(18, 0);
		partie.enregistreLancer(4);
		assertFalse(partie.enregistreLancer(3), "Pas de bonus, la partie doit s'arrêter après 2 boules");
		assertTrue(partie.estTerminee());

		assertThrows(IllegalStateException.class, () -> {
			partie.enregistreLancer(1);
		});
	}

	@Test
	void scoreEnCoursDePartieAvecStrikeEnAttenteDeBonus() {
		partie.enregistreLancer(10); // Strike au tour 1
		assertEquals(10, partie.score(), "Avant les lancers suivants, le bonus vaut 0");

		partie.enregistreLancer(4); // 1er lancer du tour 2
		assertEquals(18, partie.score(), "10 + 4 (bonus) + 4 = 18");
	}

	@Test
	void spareAvecZeroPuisDix() {
		assertTrue(partie.enregistreLancer(0), "1er lancer : le tour continue");
		assertFalse(partie.enregistreLancer(10), "0 puis 10 : le tour 1 est terminé, on passe au tour 2");
		assertEquals(2, partie.numeroTourCourant());

		partie.enregistreLancer(5); // Bonus de spare = 5
		partie.enregistreLancer(2);
		assertEquals(10 + 5 + 5 + 2, partie.score());
	}

	@Test
	void constructionTourInvalideDoitLeverException() {
		Tour tourValide = new DernierTour();
		assertThrows(IllegalArgumentException.class, () -> new Tour(0, tourValide));
		assertThrows(IllegalArgumentException.class, () -> new Tour(10, tourValide));
		assertThrows(IllegalArgumentException.class, () -> new Tour(5, null));
	}

	private boolean lancerPlusieurs(int n, int quilles) {
		boolean leTourcontinue = false;
		for (int i = 0; i < n; i++) {
			leTourcontinue = partie.enregistreLancer(quilles);
		}
		return leTourcontinue;
	}

	private void faireUnSpare() {
		partie.enregistreLancer(7);
		partie.enregistreLancer(3);
	}

	private void faireUnStrike() {
		partie.enregistreLancer(10);
	}

	@Test
	void couvertureTourEtDernierTourDirects() {
		DernierTour dernierTour = new DernierTour();
		Tour tour = new Tour(1, dernierTour);

		// Couvre toString() de Tour et DernierTour
		assertTrue(tour.toString().contains("Tour# 1"));
		assertTrue(dernierTour.toString().contains("Troisième lancer: 0"));

		// Couvre la branche boulesLancees > 1 dans Tour.enregistreLancer
		tour.enregistreLancer(2);
		tour.enregistreLancer(3);
		assertThrows(IllegalStateException.class, () -> tour.enregistreLancer(1));

		// Couvre bonusPourStrike() et la branche default (boulesLancees > 3) dans DernierTour
		dernierTour.enregistreLancer(10);
		dernierTour.enregistreLancer(5);
		assertEquals(15, dernierTour.bonusPourStrike());
		dernierTour.enregistreLancer(2);
		assertThrows(IllegalStateException.class, () -> dernierTour.enregistreLancer(1));
	}
}