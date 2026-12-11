package ma.estk.autoecole.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

import ma.estk.autoecole.dao.MoniteurDao;
import ma.estk.autoecole.modele.Moniteur;

public final class JdbcMoniteurDao implements MoniteurDao {
    private final DataSource source;

    public JdbcMoniteurDao(DataSource source) {
        this.source = source;
    }

    @Override
    public List<Moniteur> lister(String texte, String filtreActif) throws SQLException {
        String motif = "%" + (texte == null ? "" : texte.strip()) + "%";
        String filtre = filtreActif == null ? "" : filtreActif.strip();
        int actif = switch (filtre) {
            case "" -> -1;
            case "ACTIF" -> 1;
            case "INACTIF" -> 0;
            default -> throw new IllegalArgumentException("Filtre moniteur invalide.");
        };

        String sql = """
                SELECT id, nom, prenom, email, telephone, actif
                FROM moniteur
                WHERE CONCAT_WS(' ', nom, prenom) LIKE ?
                  AND (? = -1 OR actif = ?)
                ORDER BY nom, prenom, id
                """;

        List<Moniteur> moniteurs = new ArrayList<>();
        try (Connection connexion = source.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, motif);
            requete.setInt(2, actif);
            requete.setInt(3, actif);

            try (ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    moniteurs.add(lireMoniteur(resultat));
                }
            }
        }
        return moniteurs;
    }

    @Override
    public Optional<Moniteur> trouverParId(long id) throws SQLException {
        String sql = """
                SELECT id, nom, prenom, email, telephone, actif
                FROM moniteur
                WHERE id = ?
                """;

        try (Connection connexion = source.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, id);

            try (ResultSet resultat = requete.executeQuery()) {
                return resultat.next()
                        ? Optional.of(lireMoniteur(resultat))
                        : Optional.empty();
            }
        }
    }

    @Override
    public void creer(Moniteur moniteur) throws SQLException {
        String sql = """
                INSERT INTO moniteur (nom, prenom, email, telephone, actif)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connexion = source.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            renseignerChamps(requete, moniteur);
            requete.executeUpdate();
        }
    }

    @Override
    public void modifier(Moniteur moniteur) throws SQLException {
        String sql = """
                UPDATE moniteur
                SET nom = ?, prenom = ?, email = ?, telephone = ?, actif = ?
                WHERE id = ?
                """;

        try (Connection connexion = source.getConnection();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            renseignerChamps(requete, moniteur);
            requete.setLong(6, moniteur.getId());
            requete.executeUpdate();
        }
    }

    @Override
    public void supprimer(long id) throws SQLException {
        try (Connection connexion = source.getConnection();
             PreparedStatement requete =
                     connexion.prepareStatement("DELETE FROM moniteur WHERE id = ?")) {
            requete.setLong(1, id);
            requete.executeUpdate();
        }
    }

    @Override
    public int compter() throws SQLException {
        try (Connection connexion = source.getConnection();
             PreparedStatement requete =
                     connexion.prepareStatement("SELECT COUNT(*) FROM moniteur");
             ResultSet resultat = requete.executeQuery()) {
            resultat.next();
            return resultat.getInt(1);
        }
    }

    private static void renseignerChamps(PreparedStatement requete, Moniteur moniteur)
            throws SQLException {
        requete.setString(1, moniteur.getNom());
        requete.setString(2, moniteur.getPrenom());
        requete.setString(3, moniteur.getEmail());
        requete.setString(4, moniteur.getTelephone());
        requete.setBoolean(5, moniteur.isActif());
    }

    private static Moniteur lireMoniteur(ResultSet resultat) throws SQLException {
        return new Moniteur(
                resultat.getLong("id"),
                resultat.getString("nom"),
                resultat.getString("prenom"),
                resultat.getString("email"),
                resultat.getString("telephone"),
                resultat.getBoolean("actif")
        );
    }
}