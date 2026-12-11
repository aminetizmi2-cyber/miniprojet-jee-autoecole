package ma.estk.autoecole.dao;

import java.sql.SQLException;
import java.util.Optional;
import ma.estk.autoecole.modele.Utilisateur;

public interface UtilisateurDao {
    Optional<Utilisateur> trouverParIdentifiant(String identifiant)
            throws SQLException;
}