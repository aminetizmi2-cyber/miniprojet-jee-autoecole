package ma.estk.autoecole.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import ma.estk.autoecole.modele.Seance;

public class SeanceDao {
    private final DataSource source;

    public SeanceDao(DataSource source) {
        this.source = source;
    }

    public List<Seance> lister(Long candidatId, String statut) throws SQLException {
        String sql = "SELECT s.*, "
                   + "CONCAT(c.prenom, ' ', c.nom) AS candidat_nom, "
                   + "CONCAT(m.prenom, ' ', m.nom) AS moniteur_nom "
                   + "FROM seance s "
                   + "JOIN candidat c ON s.candidat_id = c.id "
                   + "JOIN moniteur m ON s.moniteur_id = m.id "
                   + "WHERE (? IS NULL OR s.candidat_id = ?) "
                   + "AND (? IS NULL OR s.statut = ?) "
                   + "ORDER BY s.debut DESC, s.id DESC";

        List<Seance> seances = new ArrayList<>();
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, candidatId, Types.BIGINT);
            ps.setObject(2, candidatId, Types.BIGINT);
            ps.setString(3, statut);
            ps.setString(4, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    seances.add(mapper(rs));
                }
            }
        }
        return seances;
    }

    public Seance trouverParId(Long id) throws SQLException {
        String sql = "SELECT s.*, "
                   + "CONCAT(c.prenom, ' ', c.nom) AS candidat_nom, "
                   + "CONCAT(m.prenom, ' ', m.nom) AS moniteur_nom "
                   + "FROM seance s "
                   + "JOIN candidat c ON s.candidat_id = c.id "
                   + "JOIN moniteur m ON s.moniteur_id = m.id "
                   + "WHERE s.id = ?";

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapper(rs);
                }
            }
        }
        return null;
    }

    public void creer(Seance seance) throws SQLException {
        String sql = "INSERT INTO seance (candidat_id, moniteur_id, debut, fin, statut, notes) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, seance.getCandidatId());
            ps.setLong(2, seance.getMoniteurId());
            ps.setTimestamp(3, Timestamp.valueOf(seance.getDebut()));
            ps.setTimestamp(4, Timestamp.valueOf(seance.getFin()));
            ps.setString(5, seance.getStatut() != null ? seance.getStatut() : "PLANIFIEE");
            ps.setString(6, seance.getNotes());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    seance.setId(keys.getLong(1));
                }
            }
        }
    }

    public void modifier(Seance seance) throws SQLException {
        String sql = "UPDATE seance SET candidat_id = ?, moniteur_id = ?, debut = ?, fin = ?, statut = ?, notes = ? "
                   + "WHERE id = ?";

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, seance.getCandidatId());
            ps.setLong(2, seance.getMoniteurId());
            ps.setTimestamp(3, Timestamp.valueOf(seance.getDebut()));
            ps.setTimestamp(4, Timestamp.valueOf(seance.getFin()));
            ps.setString(5, seance.getStatut());
            ps.setString(6, seance.getNotes());
            ps.setLong(7, seance.getId());
            ps.executeUpdate();
        }
    }

    public void changerStatut(Long id, String nouveauStatut) throws SQLException {
        String sql = "UPDATE seance SET statut = ? WHERE id = ?";

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nouveauStatut);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public boolean aConflitHoraire(Long moniteurId, Long candidatId, LocalDateTime debut, LocalDateTime fin, Long exclureSeanceId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM seance "
                   + "WHERE statut <> 'ANNULEE' "
                   + "AND (moniteur_id = ? OR candidat_id = ?) "
                   + "AND (debut < ? AND fin > ?) "
                   + (exclureSeanceId != null ? "AND id <> ?" : "");

        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, moniteurId);
            ps.setLong(2, candidatId);
            ps.setTimestamp(3, Timestamp.valueOf(fin));
            ps.setTimestamp(4, Timestamp.valueOf(debut));
            if (exclureSeanceId != null) {
                ps.setLong(5, exclureSeanceId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean supprimer(long id) throws SQLException {
        String sql = "DELETE FROM seance WHERE id = ?";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    public long compterPlanifiees() throws SQLException {
        String sql = "SELECT COUNT(*) FROM seance WHERE statut = 'PLANIFIEE'";
        try (Connection conn = source.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private Seance mapper(ResultSet rs) throws SQLException {
        Seance s = new Seance();
        s.setId(rs.getLong("id"));
        s.setCandidatId(rs.getLong("candidat_id"));
        s.setMoniteurId(rs.getLong("moniteur_id"));
        Timestamp tsDebut = rs.getTimestamp("debut");
        if (tsDebut != null) {
            s.setDebut(tsDebut.toLocalDateTime());
        }
        Timestamp tsFin = rs.getTimestamp("fin");
        if (tsFin != null) {
            s.setFin(tsFin.toLocalDateTime());
        }
        s.setStatut(rs.getString("statut"));
        s.setNotes(rs.getString("notes"));
        s.setCandidatNomComplet(rs.getString("candidat_nom"));
        s.setMoniteurNomComplet(rs.getString("moniteur_nom"));
        return s;
    }
}