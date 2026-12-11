package ma.estk.autoecole.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

import ma.estk.autoecole.dao.CandidatDao;
import ma.estk.autoecole.dao.MoniteurDao;
import ma.estk.autoecole.dao.SeanceDao;
import ma.estk.autoecole.modele.Candidat;
import ma.estk.autoecole.modele.Moniteur;
import ma.estk.autoecole.modele.Seance;

public class SeanceService {

    private static final Logger JOURNAL = Logger.getLogger(SeanceService.class.getName());
    private static final Set<String> STATUTS = Set.of("PLANIFIEE", "TERMINEE", "ANNULEE");

    private final SeanceDao seanceDao;
    private final CandidatDao candidatDao;
    private final MoniteurDao moniteurDao;

    public SeanceService(SeanceDao seanceDao, CandidatDao candidatDao, MoniteurDao moniteurDao) {
        this.seanceDao = seanceDao;
        this.candidatDao = candidatDao;
        this.moniteurDao = moniteurDao;
    }

    public List<Seance> lister(Long candidatId, String statut) throws MetierException {
        if (statut != null && !STATUTS.contains(statut)) {
            throw new MetierException("Statut de séance invalide.");
        }
        try {
            return seanceDao.lister(candidatId, statut);
        } catch (SQLException e) {
            throw erreurTechnique("Impossible de charger les séances.", e);
        }
    }

    public Seance trouverSeance(Long id) throws MetierException {
        if (id == null) {
            throw new MetierException("Identifiant de séance manquant.");
        }
        try {
            Seance s = seanceDao.trouverParId(id);
            if (s == null) {
                throw new MetierException("Séance introuvable.");
            }
            return s;
        } catch (SQLException e) {
            throw erreurTechnique("Impossible de charger la séance.", e);
        }
    }

    public void planifierSeance(Seance seance) throws MetierException {
        validerDonneesDeBase(seance, true);
        seance.setStatut("PLANIFIEE");

        try {
            verifierEligibiliteCandidat(seance.getCandidatId(), null);
            verifierEligibiliteMoniteur(seance.getMoniteurId());

            if (seanceDao.aConflitHoraire(seance.getMoniteurId(), seance.getCandidatId(),
                    seance.getDebut(), seance.getFin(), null)) {
                throw new MetierException("Conflit d'horaire : le moniteur ou le candidat a déjà une séance sur ce créneau.");
            }

            seanceDao.creer(seance);
        } catch (SQLException e) {
            throw erreurTechnique("Impossible de planifier la séance.", e);
        }
    }

    public void modifierSeance(Seance seance) throws MetierException {
        if (seance.getId() == null) {
            throw new MetierException("Identifiant de séance manquant.");
        }
        validerDonneesDeBase(seance, false);

        try {
            Seance existante = seanceDao.trouverParId(seance.getId());
            if (existante == null) {
                throw new MetierException("Séance introuvable.");
            }
            if (!"PLANIFIEE".equals(existante.getStatut())) {
                throw new MetierException("Seule une séance planifiée peut être modifiée.");
            }

            verifierEligibiliteCandidat(seance.getCandidatId(), seance.getId());
            verifierEligibiliteMoniteur(seance.getMoniteurId());

            if (seanceDao.aConflitHoraire(seance.getMoniteurId(), seance.getCandidatId(),
                    seance.getDebut(), seance.getFin(), seance.getId())) {
                throw new MetierException("Conflit d'horaire : le moniteur ou le candidat est déjà occupé sur ce créneau.");
            }

            seance.setStatut(existante.getStatut());
            seanceDao.modifier(seance);
        } catch (SQLException e) {
            throw erreurTechnique("Impossible de modifier la séance.", e);
        }
    }

    public void changerStatutSeance(Long id, String nouveauStatut) throws MetierException {
        if (id == null || id <= 0) {
            throw new MetierException("Identifiant de séance invalide.");
        }
        if (!"TERMINEE".equals(nouveauStatut) && !"ANNULEE".equals(nouveauStatut)) {
            throw new MetierException("Statut invalide.");
        }
        try {
            Seance existante = seanceDao.trouverParId(id);
            if (existante == null) {
                throw new MetierException("Séance introuvable.");
            }
            if (!"PLANIFIEE".equals(existante.getStatut())) {
                throw new MetierException("Impossible de changer le statut d'une séance déjà clôturée ou annulée.");
            }
            seanceDao.changerStatut(id, nouveauStatut);
        } catch (SQLException e) {
            throw erreurTechnique("Impossible de changer le statut de la séance.", e);
        }
    }

    public void supprimer(long id) throws MetierException {
        try {
            if (!seanceDao.supprimer(id)) {
                throw new MetierException("Séance introuvable.");
            }
        } catch (SQLException erreur) {
            throw erreurTechnique("Impossible de supprimer la séance.", erreur);
        }
    }

    public Map<Long, String> listerCandidats() throws MetierException {
        return listerCandidats(null);
    }

    public Map<Long, String> listerCandidatsActifs() throws MetierException {
        return listerCandidats("ACTIF");
    }

    private Map<Long, String> listerCandidats(String statut) throws MetierException {
        Map<Long, String> candidats = new LinkedHashMap<>();
        try {
            for (Candidat candidat : candidatDao.lister(null, statut)) {
                String libelle = candidat.getPrenom() + " " + candidat.getNom()
                        + " (" + candidat.getCin() + " - Forfait: " + candidat.getNbLeconsForfait() + ")";
                candidats.put(candidat.getId(), libelle);
            }
            return candidats;
        } catch (SQLException erreur) {
            throw erreurTechnique("Impossible de charger les candidats.", erreur);
        }
    }

    public Map<Long, String> listerMoniteursActifs() throws MetierException {
        Map<Long, String> moniteurs = new LinkedHashMap<>();
        try {
            for (Moniteur moniteur : moniteurDao.lister(null, "ACTIF")) {
                moniteurs.put(moniteur.getId(), moniteur.getPrenom() + " " + moniteur.getNom());
            }
            return moniteurs;
        } catch (SQLException erreur) {
            throw erreurTechnique("Impossible de charger les moniteurs.", erreur);
        }
    }

    private void validerDonneesDeBase(Seance seance, boolean verifierFutur) throws MetierException {
        if (seance == null || seance.getCandidatId() == null || seance.getMoniteurId() == null) {
            throw new MetierException("Veuillez sélectionner un candidat et un moniteur.");
        }
        if (seance.getDebut() == null || seance.getFin() == null) {
            throw new MetierException("Les dates et heures de début et de fin sont obligatoires.");
        }
        if (!seance.getFin().isAfter(seance.getDebut())) {
            throw new MetierException("L'heure de fin doit être strictement postérieure à l'heure de début.");
        }
        if (verifierFutur && seance.getDebut().isBefore(LocalDateTime.now())) {
            throw new MetierException("Impossible de planifier une séance dans le passé.");
        }
        if (seance.getNotes() != null && seance.getNotes().length() > 255) {
            throw new MetierException("Les notes ne doivent pas dépasser 255 caractères.");
        }
    }

    private void verifierEligibiliteCandidat(Long candidatId, Long exclureSeanceId)
            throws SQLException, MetierException {
        Candidat candidat = candidatDao.trouverParId(candidatId)
                .orElseThrow(() -> new MetierException("Candidat introuvable."));
        if (!"ACTIF".equals(candidat.getStatut())) {
            throw new MetierException("Ce candidat est inactif et ne peut pas réserver de séance.");
        }

        int forfait = candidat.getNbLeconsForfait();
        int utilisees = candidatDao.compterLeconsComptabilisees(candidatId, exclureSeanceId);
        if (utilisees >= forfait) {
            throw new MetierException(
                    "Forfait épuisé : ce candidat a déjà atteint son maximum de " + forfait + " leçons.");
        }
    }

    private void verifierEligibiliteMoniteur(Long moniteurId)
            throws SQLException, MetierException {
        Moniteur moniteur = moniteurDao.trouverParId(moniteurId)
                .orElseThrow(() -> new MetierException("Moniteur introuvable."));
        if (!moniteur.isActif()) {
            throw new MetierException("Ce moniteur est inactif et ne peut pas assurer de séance.");
        }
    }

    private static MetierException erreurTechnique(String message, SQLException erreur) {
        JOURNAL.log(Level.WARNING, message, erreur);
        return new MetierException(message);
    }
}