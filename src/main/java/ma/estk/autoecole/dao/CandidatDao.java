package ma.estk.autoecole.dao;

import ma.estk.autoecole.modele.Candidat;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CandidatDao {
    class CinDejaUtiliseException extends SQLException {
        private static final long serialVersionUID = 1L;

        public CinDejaUtiliseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    class CandidatLieException extends SQLException {
        private static final long serialVersionUID = 1L;

        public CandidatLieException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    List<Candidat> lister(String texte, String statut) throws SQLException;

    Optional<Candidat> trouverParId(long id) throws SQLException;

    void creer(Candidat candidat) throws SQLException;

    void modifier(Candidat candidat) throws SQLException;

    void supprimer(long id) throws SQLException;

    int compter() throws SQLException;

    int compterLeconsComptabilisees(long candidatId, Long idExclu) throws SQLException;
}
