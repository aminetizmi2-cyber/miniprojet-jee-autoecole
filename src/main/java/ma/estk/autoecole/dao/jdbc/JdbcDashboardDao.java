package ma.estk.autoecole.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.sql.DataSource;

import ma.estk.autoecole.modele.StatistiquesDashboard;

public final class JdbcDashboardDao {
    private static final String REQUETE = """
            SELECT
                (SELECT COUNT(*) FROM candidat) AS candidats,
                (SELECT COUNT(*) FROM moniteur WHERE actif = TRUE) AS moniteurs_actifs,
                (SELECT COUNT(*) FROM seance WHERE statut = 'PLANIFIEE') AS seances_planifiees
            """;

    private final DataSource source;

    public JdbcDashboardDao(DataSource source) {
        this.source = source;
    }

    public StatistiquesDashboard charger() throws SQLException {
        try (Connection connexion = source.getConnection();
             PreparedStatement requete = connexion.prepareStatement(REQUETE);
             ResultSet resultat = requete.executeQuery()) {
            resultat.next();
            return new StatistiquesDashboard(
                    resultat.getLong("candidats"),
                    resultat.getLong("moniteurs_actifs"),
                    resultat.getLong("seances_planifiees"));
        }
    }
}
