package ma.estk.autoecole.dao.jdbc;

import ma.estk.autoecole.dao.CandidatDao;
import ma.estk.autoecole.modele.Candidat;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation JDBC de CandidatDao (MySQL 8).
 * Toutes les requêtes utilisent PreparedStatement et try-with-resources.
 */
public class JdbcCandidatDao implements CandidatDao {

    /** Codes d'erreur MySQL traduits en exceptions du DAO. */
    private static final int MYSQL_DOUBLON = 1062;
    private static final int MYSQL_CLE_ETRANGERE_PARENT = 1451;

    private static final String COLONNES =
            "id, nom, prenom, cin, email, telephone, date_inscription, statut, nb_lecons_forfait";

    private final DataSource dataSource;

    public JdbcCandidatDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Candidat> lister(String texte, String statut) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT " + COLONNES + " FROM candidat WHERE 1=1");
        List<String> parametres = new ArrayList<>();

        if (texte != null && !texte.isBlank()) {
            sql.append(" AND (nom LIKE ? OR prenom LIKE ? OR cin LIKE ?)");
            String motif = "%" + echapperLike(texte.trim()) + "%";
            parametres.add(motif);
            parametres.add(motif);
            parametres.add(motif);
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND statut = ?");
            parametres.add(statut.trim());
        }
        sql.append(" ORDER BY nom, prenom, id");

        List<Candidat> resultat = new ArrayList<>();
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametres.size(); i++) {
                ps.setString(i + 1, parametres.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    @Override
    public Optional<Candidat> trouverParId(long id) throws SQLException {
        String sql = "SELECT " + COLONNES + " FROM candidat WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapper(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public void creer(Candidat c) throws SQLException {
        String sql = "INSERT INTO candidat "
                + "(nom, prenom, cin, email, telephone, date_inscription, statut, nb_lecons_forfait) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getCin());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getTelephone());
            ps.setDate(6, Date.valueOf(c.getDateInscription()));
            ps.setString(7, c.getStatut());
            ps.setInt(8, c.getNbLeconsForfait());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    c.setId(cles.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw traduireCin(e);
        }
    }

    @Override
    public void modifier(Candidat c) throws SQLException {
        String sql = "UPDATE candidat SET nom = ?, prenom = ?, cin = ?, email = ?, telephone = ?, "
                + "date_inscription = ?, statut = ?, nb_lecons_forfait = ? WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNom());
            ps.setString(2, c.getPrenom());
            ps.setString(3, c.getCin());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getTelephone());
            ps.setDate(6, Date.valueOf(c.getDateInscription()));
            ps.setString(7, c.getStatut());
            ps.setInt(8, c.getNbLeconsForfait());
            ps.setLong(9, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw traduireCin(e);
        }
    }

    @Override
    public void supprimer(long id) throws SQLException {
        String sql = "DELETE FROM candidat WHERE id = ?";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_CLE_ETRANGERE_PARENT) {
                throw new CandidatLieException(
                        "Le candidat est lié à des séances et ne peut pas être supprimé.", e);
            }
            throw e;
        }
    }

    @Override
    public int compter() throws SQLException {
        String sql = "SELECT COUNT(*) FROM candidat";
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    /**
     * Décompte partagé avec M2 : séances PLANIFIEE ou TERMINEE du candidat
     * (ANNULEE exclue). idExclu = null : aucune séance exclue.
     */
    @Override
    public int compterLeconsComptabilisees(long candidatId, Long idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM seance "
                + "WHERE candidat_id = ? AND statut IN ('PLANIFIEE', 'TERMINEE')";
        if (idExclu != null) {
            sql += " AND id <> ?";
        }
        try (Connection cn = dataSource.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, candidatId);
            if (idExclu != null) {
                ps.setLong(2, idExclu);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Candidat mapper(ResultSet rs) throws SQLException {
        Candidat c = new Candidat();
        c.setId(rs.getLong("id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setCin(rs.getString("cin"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        Date date = rs.getDate("date_inscription");
        c.setDateInscription(date == null ? null : date.toLocalDate());
        c.setStatut(rs.getString("statut"));
        c.setNbLeconsForfait(rs.getInt("nb_lecons_forfait"));
        return c;
    }

    /** Traduit un doublon MySQL (1062) en CinDejaUtiliseException ; sinon renvoie l'erreur telle quelle. */
    private SQLException traduireCin(SQLException e) {
        if (e.getErrorCode() == MYSQL_DOUBLON) {
            return new CinDejaUtiliseException("Ce CIN est déjà utilisé par un autre candidat.", e);
        }
        return e;
    }

    /** Neutralise \, % et _ pour que la saisie soit cherchée telle quelle dans LIKE. */
    private String echapperLike(String texte) {
        return texte.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
