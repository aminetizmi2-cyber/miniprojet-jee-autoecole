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

    /**
     * Liste les candidats.
     *
     * @param texte  recherche dans nom, prenom et cin ; null ou vide = pas de filtre texte
     * @param statut "ACTIF" ou "INACTIF" ; null ou vide = tous les statuts
     */
    List<Candidat> lister(String texte, String statut) throws SQLException;

    Optional<Candidat> trouverParId(long id) throws SQLException;

    /** Insère le candidat et renseigne son id généré dans l'objet reçu. */
    void creer(Candidat candidat) throws SQLException;

    void modifier(Candidat candidat) throws SQLException;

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