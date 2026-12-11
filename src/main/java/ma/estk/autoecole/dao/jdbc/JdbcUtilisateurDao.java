package ma.estk.autoecole.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import javax.sql.DataSource;
import ma.estk.autoecole.dao.UtilisateurDao;
import ma.estk.autoecole.modele.Utilisateur;

public final class JdbcUtilisateurDao implements UtilisateurDao {
    private final DataSource source;

    public JdbcUtilisateurDao(DataSource source) {
        this.source = source;
    }

    @Override
    public Optional<Utilisateur> trouverParIdentifiant(String identifiant)
            throws SQLException {
        String sql = """
                SELECT id, identifiant, mot_de_passe_hash, `role`, actif
                FROM utilisateur
                WHERE identifiant = ?
                """;

        try (Connection connexion = source.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, identifiant);

            try (ResultSet resultat = requete.executeQuery()) {
                if (resultat.next()) {
                    return Optional.of(new Utilisateur(
                            resultat.getLong("id"),
                            resultat.getString("identifiant"),
                            resultat.getString("mot_de_passe_hash"),
                            resultat.getString("role"),
                            resultat.getBoolean("actif")));
                }
                return Optional.empty();
            }
        }
    }
}