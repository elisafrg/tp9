package bowling;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Implémentation d'une partie de bowling pour plusieurs joueurs,
 * reposant sur une instance de {@link PartieMonoJoueur} par joueur.
 */
public class PartieMultiJoueurs implements IPartieMultiJoueurs {

	private final Map<String, PartieMonoJoueur> partiesParJoueur = new LinkedHashMap<>();
	private String[] ordreJoueurs;
	private int indexJoueurCourant = -1;
	private boolean partieDemarree = false;
	private boolean partieTerminee = false;

	@Override
	public String demarreNouvellePartie(String[] nomsDesJoueurs) throws IllegalArgumentException {
		if (nomsDesJoueurs == null || nomsDesJoueurs.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur pour démarrer une partie");
		}

		partiesParJoueur.clear();
		ordreJoueurs = nomsDesJoueurs.clone();
		for (String nom : ordreJoueurs) {
			if (nom == null) {
				throw new IllegalArgumentException("Le nom d'un joueur ne peut pas être null");
			}
			partiesParJoueur.put(nom, new PartieMonoJoueur());
		}

		indexJoueurCourant = 0;
		partieDemarree = true;
		partieTerminee = false;

		return formaterProchainTir();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (!partieDemarree) {
			throw new IllegalStateException("La partie n'est pas démarrée");
		}
		if (partieTerminee) {
			return "Partie terminée";
		}

		String joueurCourant = ordreJoueurs[indexJoueurCourant];
		PartieMonoJoueur partieCourante = partiesParJoueur.get(joueurCourant);

		boolean leTourContinue = partieCourante.enregistreLancer(nombreDeQuillesAbattues);

		if (!leTourContinue) {
			indexJoueurCourant = (indexJoueurCourant + 1) % ordreJoueurs.length;
			String prochainJoueur = ordreJoueurs[indexJoueurCourant];
			if (partiesParJoueur.get(prochainJoueur).estTerminee()) {
				partieTerminee = true;
				return "Partie terminée";
			}
		}

		return formaterProchainTir();
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		PartieMonoJoueur partieJoueur = partiesParJoueur.get(nomDuJoueur);
		if (partieJoueur == null) {
			throw new IllegalArgumentException("Le joueur '" + nomDuJoueur + "' ne participe pas à cette partie");
		}
		return partieJoueur.score();
	}

	private String formaterProchainTir() {
		String joueur = ordreJoueurs[indexJoueurCourant];
		PartieMonoJoueur partie = partiesParJoueur.get(joueur);
		return String.format(
			"Prochain tir : joueur %s, tour n° %d, boule n° %d",
			joueur,
			partie.numeroTourCourant(),
			partie.numeroProchainLancer()
		);
	}
}