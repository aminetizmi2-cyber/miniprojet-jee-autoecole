package ma.estk.autoecole.service;

import ma.estk.autoecole.modele.Candidat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CandidatService {

    class ValidationException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private final Map<String, String> erreurs;

        public ValidationException(Map<String, String> erreurs) {
            super("Données invalides");
            this.erreurs = erreurs;
        }

        public ValidationException(String champ, String message) {
            super(message);
            this.erreurs = new LinkedHashMap<>();
            this.erreurs.put(champ, message);
        }

        public Map<String, String> getErreurs() {
            return erreurs;
        }
    }

    class ServiceException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public ServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    List<Candidat> lister(String texte, String statut);

    Optional<Candidat> trouverParId(long id);

    void creer(Candidat candidat);

    void modifier(Candidat candidat);

    void supprimer(long id);

    int compter();
}
