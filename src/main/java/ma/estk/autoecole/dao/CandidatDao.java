package ma.estk.autoecole.dao;

import ma.estk.autoecole.modele.Candidat;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * DAO des candidats — signatures du contrat v2.
 * Le SQL reste exclusivement dans l'implémentation (dao.jdbc.JdbcCandidatDao).
 */
public interface CandidatDao {

    /** Levée par creer/modifier quand le CIN existe déjà (contrainte UNIQUE). */
    class CinDejaUtiliseException extends SQLException {
        private static final long serialVersionUID = 1L;

        public CinDejaUtiliseException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /** Levée par supprimer quand le candidat est lié à des séances (FK RESTRICT). */
    class CandidatLieException extends SQLException {
        private static final long serialVersionUID = 1L;

        public CandidatLieException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Liste les candidats.
     *
     * @param texte  recherche dans nom, prenom et cin ; null ou vide = pas de filtre texte
     * @param statut "ACTIF" ou "INACTIF" ; null ou vide = tous les statuts
     */
    List<Candidat> lister(String texte, String statut) throws SQLException;

    Optional<Candidat> trouverParId(long id) throws SQLException;

    /**
     * Insère le candidat et renseigne son id généré dans l'objet reçu.
     *
     * @throws CinDejaUtiliseException si le CIN existe déjà
     */
    void creer(Candidat candidat) throws SQLException;

    /** @throws CinDejaUtiliseException si le CIN existe déjà pour un autre candidat */
    void modifier(Candidat candidat) throws SQLException;

    /** @throws CandidatLieException si des séances référencent ce candidat */
    void supprimer(long id) throws SQLException;

    /** Nombre total de candidats. */
    int compter() throws SQLException;

    /**
     * Décompte partagé avec M2 (Séances) : nombre de leçons du candidat
     * comptabilisées pour son forfait, c'est-à-dire séances PLANIFIEE ou
     * TERMINEE (les ANNULEE ne comptent pas).
     *
     * @param idExclu id de séance à exclure du décompte (modification d'une
     *                séance) ; null en création ou pour vérifier une baisse
     *                de forfait
     */
    int compterLeconsComptabilisees(long candidatId, Long idExclu) throws SQLException;
}
