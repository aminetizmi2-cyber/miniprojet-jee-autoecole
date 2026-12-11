package ma.estk.autoecole.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.naming.NamingException;
import ma.estk.autoecole.config.SourceDonnees;
import ma.estk.autoecole.dao.SeanceDao;
import ma.estk.autoecole.modele.Seance;

public class SeanceService {

    private final SeanceDao seanceDao = new SeanceDao();

    public List<Seance> listerToutesLesSeances() throws MetierException {
        try {
            return seanceDao.listerTout();
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur technique lors du chargement des séances : " + e.getMessage());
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
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur technique : " + e.getMessage());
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
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur lors de la planification : " + e.getMessage());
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
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur lors de la modification : " + e.getMessage());
        }
    }

    public void changerStatutSeance(Long id, String nouveauStatut) throws MetierException {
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
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur lors du changement de statut : " + e.getMessage());
        }
    }

    // قوائم جاهزة باش نعمرو بها الـ <select> فـ الفورمولير JSP
    public Map<Long, String> listerCandidatsActifs() throws MetierException {
        String sql = "SELECT id, nom, prenom, cin, nb_lecons_forfait FROM candidat WHERE statut = 'ACTIF' ORDER BY nom, prenom";
        Map<Long, String> map = new LinkedHashMap<>();
        try (Connection conn = SourceDonnees.obtenir().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                long id = rs.getLong("id");
                String label = rs.getString("prenom") + " " + rs.getString("nom")
                        + " (" + rs.getString("cin") + " - Forfait: " + rs.getInt("nb_lecons_forfait") + ")";
                map.put(id, label);
            }
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur chargement candidats : " + e.getMessage());
        }
        return map;
    }

    public Map<Long, String> listerMoniteursActifs() throws MetierException {
        String sql = "SELECT id, nom, prenom FROM moniteur WHERE actif = TRUE ORDER BY nom, prenom";
        Map<Long, String> map = new LinkedHashMap<>();
        try (Connection conn = SourceDonnees.obtenir().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getLong("id"), rs.getString("prenom") + " " + rs.getString("nom"));
            }
        } catch (SQLException | NamingException e) {
            throw new MetierException("Erreur chargement moniteurs : " + e.getMessage());
        }
        return map;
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
            throws SQLException, NamingException, MetierException {
        String sql = "SELECT statut, nb_lecons_forfait FROM candidat WHERE id = ?";
        try (Connection conn = SourceDonnees.obtenir().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, candidatId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new MetierException("Candidat introuvable.");
                }
                if (!"ACTIF".equals(rs.getString("statut"))) {
                    throw new MetierException("Ce candidat est inactif et ne peut pas réserver de séance.");
                }
                int forfait = rs.getInt("nb_lecons_forfait");
                int utilisees = seanceDao.compterSeancesActivesCandidat(candidatId, exclureSeanceId);
                if (utilisees >= forfait) {
                    throw new MetierException("Forfait épuisé : ce candidat a déjà atteint son maximum de " + forfait + " leçons.");
                }
            }
        }
    }

    private void verifierEligibiliteMoniteur(Long moniteurId)
            throws SQLException, NamingException, MetierException {
        String sql = "SELECT actif FROM moniteur WHERE id = ?";
        try (Connection conn = SourceDonnees.obtenir().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, moniteurId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new MetierException("Moniteur introuvable.");
                }
                if (!rs.getBoolean("actif")) {
                    throw new MetierException("Ce moniteur est inactif et ne peut pas assurer de séance.");
                }
            }
        }
    }
}